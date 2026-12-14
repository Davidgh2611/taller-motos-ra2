package dao;

import conexion.ConexionBD;
import modelo.Mecanico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a la tabla mecanicos (criterios f, g, h, i). Todo el JDBC vive aquí, no en el Main. */
public class MecanicoDAO {

    /** INSERT con PreparedStatement. Devuelve el id generado por la BD. */
    public int insertar(Mecanico m) throws SQLException {
        String sql = "INSERT INTO mecanicos (nombre, especialidad, telefono, fecha_alta, num_reparaciones) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, m.getNombre());
            ps.setString(2, m.getEspecialidad());
            if (m.getTelefono() == null) {
                ps.setNull(3, Types.VARCHAR);       // así se inserta un NULL
            } else {
                ps.setString(3, m.getTelefono());
            }
            ps.setString(4, m.getFechaAlta().toString()); // AAAA-MM-DD: vale para SQLite y MariaDB
            ps.setInt(5, m.getNumReparaciones());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    m.setId(claves.getInt(1));
                }
            }
            return m.getId();
        }
    }

    /** Consulta general: todos los mecánicos. */
    public List<Mecanico> listarTodos() throws SQLException {
        List<Mecanico> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, especialidad, telefono, fecha_alta, num_reparaciones FROM mecanicos ORDER BY id";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Búsqueda por clave primaria. Optional evita devolver null cuando no existe. */
    public Optional<Mecanico> buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, especialidad, telefono, fecha_alta, num_reparaciones FROM mecanicos WHERE id = ?";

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

    /** Consulta agregada: número de mecánicos. */
    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM mecanicos";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Convierte la fila actual del ResultSet en un objeto Mecanico (criterio g). */
    static Mecanico mapear(ResultSet rs) throws SQLException {
        Mecanico m = new Mecanico();
        m.setId(rs.getInt("id"));
        m.setNombre(rs.getString("nombre"));
        m.setEspecialidad(rs.getString("especialidad"));
        m.setTelefono(rs.getString("telefono"));                       // null si la columna es NULL
        m.setFechaAlta(LocalDate.parse(rs.getString("fecha_alta")));   // en SQLite la fecha es texto
        m.setNumReparaciones(rs.getInt("num_reparaciones"));
        return m;
    }
}
