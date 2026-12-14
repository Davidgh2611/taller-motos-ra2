package dao;

import conexion.ConexionBD;
import modelo.Reparacion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Acceso a la tabla reparaciones.
 *  - Criterio f: insertar, actualizarEstado, eliminar.
 *  - Criterio g: mapear (fila -> objeto Reparacion).
 *  - Criterio h: listarTodas, listarPorEstado, buscarPorId, facturadoPorMecanico, listarConMecanico.
 *  - Criterio i: todos los recursos se declaran dentro del try(...) y se cierran solos.
 *
 * Los métodos declaran "throws SQLException": el DAO no decide qué hacer con el error,
 * lo decide quien lo llama (el Main).
 */
public class ReparacionDAO {

    private static final String COLUMNAS =
            "id, matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico";

    // --- criterio f

    /** INSERT. Devuelve el id que ha generado la BD y lo guarda también en el objeto. */
    public int insertar(Reparacion r) throws SQLException {
        String sql = "INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            rellenarParametros(ps, r);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    r.setId(claves.getInt(1));
                }
            }
            return r.getId();
        }
    }

    /** UPDATE del estado. Devuelve el número de filas afectadas (0 si no existe ese id). */
    public int actualizarEstado(int id, String nuevoEstado) throws SQLException {
        String sql = "UPDATE reparaciones SET estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            return ps.executeUpdate();   // nº de filas afectadas
        }
    }

    /** DELETE por clave primaria. Devuelve el número de filas borradas (0 si no existía). */
    public int eliminar(int id) throws SQLException {
        String sql = "DELETE FROM reparaciones WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    /**
     * Pone los 7 valores de una reparación en un INSERT. Se usa aquí y en la transacción
     * (TallerTransacciones), así los dos insertan igual.
     */
    static void rellenarParametros(PreparedStatement ps, Reparacion r) throws SQLException {
        ps.setString(1, r.getMatricula());
        ps.setString(2, r.getMoto());
        ps.setString(3, r.getFechaEntrada().toString());   // AAAA-MM-DD
        if (r.getKilometros() == null) {
            ps.setNull(4, Types.INTEGER);                  // kilómetros sin anotar -> NULL
        } else {
            ps.setInt(4, r.getKilometros());
        }
        ps.setBigDecimal(5, r.getImporte());
        ps.setString(6, r.getEstado());
        ps.setInt(7, r.getIdMecanico());
    }

    // --- criterio h

    /** Consulta general (sin parámetros). */
    public List<Reparacion> listarTodas() throws SQLException {
        List<Reparacion> lista = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS + " FROM reparaciones ORDER BY id";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {          // next() avanza el cursor; false cuando no quedan filas
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Consulta filtrada: el estado viaja como parámetro (?), nunca concatenado. */
    public List<Reparacion> listarPorEstado(String estado) throws SQLException {
        List<Reparacion> lista = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS + " FROM reparaciones WHERE estado = ? ORDER BY fecha_entrada";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {  // el ResultSet se abre DESPUÉS de poner el parámetro
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Búsqueda por clave primaria. Optional para el caso «no existe». */
    public Optional<Reparacion> buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM reparaciones WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    /** Consulta agregada con JOIN: total facturado por cada mecánico (SUM + GROUP BY). */
    public Map<String, BigDecimal> facturadoPorMecanico() throws SQLException {
        Map<String, BigDecimal> resultado = new LinkedHashMap<>();
        String sql = "SELECT m.nombre, SUM(r.importe) AS total "
                   + "FROM reparaciones r JOIN mecanicos m ON r.id_mecanico = m.id "
                   + "GROUP BY m.id, m.nombre ORDER BY total DESC";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultado.put(rs.getString("nombre"), rs.getBigDecimal("total").setScale(2, RoundingMode.HALF_UP));
            }
        }
        return resultado;
    }

    /**
     * Consulta con JOIN: cada reparación con el nombre de su mecánico.
     * Devuelve texto ya formateado porque mezcla columnas de las dos tablas.
     */
    public List<String> listarConMecanico() throws SQLException {
        List<String> lineas = new ArrayList<>();
        String sql = "SELECT r.matricula, r.moto, r.estado, m.nombre AS mecanico, m.especialidad "
                   + "FROM reparaciones r JOIN mecanicos m ON r.id_mecanico = m.id "
                   + "ORDER BY m.nombre, r.fecha_entrada";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lineas.add(rs.getString("matricula") + " " + rs.getString("moto") + " [" + rs.getString("estado")
                        + "] -> " + rs.getString("mecanico") + " (" + rs.getString("especialidad") + ")");
            }
        }
        return lineas;
    }

    /** Consulta agregada: número de reparaciones. */
    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reparaciones";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // --- criterio g

    /**
     * Convierte la fila actual del ResultSet en un objeto Reparacion.
     * Está en un único sitio para no repetir el mapeo en cada consulta.
     * Sin "public" para que ProcedimientosDAO, del mismo paquete, lo pueda reutilizar.
     */
    static Reparacion mapear(ResultSet rs) throws SQLException {
        Reparacion r = new Reparacion();
        r.setId(rs.getInt("id"));
        r.setMatricula(rs.getString("matricula"));
        r.setMoto(rs.getString("moto"));
        r.setFechaEntrada(LocalDate.parse(rs.getString("fecha_entrada")));

        int km = rs.getInt("kilometros");
        if (rs.wasNull()) {              // getInt devuelve 0 si es NULL: wasNull() dice si era NULL
            r.setKilometros(null);
        } else {
            r.setKilometros(km);
        }

        r.setImporte(rs.getBigDecimal("importe").setScale(2, RoundingMode.HALF_UP));
        r.setEstado(rs.getString("estado"));
        r.setIdMecanico(rs.getInt("id_mecanico"));
        return r;
    }
}
