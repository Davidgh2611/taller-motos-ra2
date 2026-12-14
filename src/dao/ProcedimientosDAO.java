package dao;

import conexion.ConexionBD;
import modelo.Reparacion;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * AMPLIACIÓN (no es un criterio del RA2): procedimientos almacenados con CallableStatement.
 * Solo funciona con MariaDB: SQLite no tiene procedimientos almacenados.
 * Antes hay que crearlos con sql/procedimientos_mariadb.sql.
 */
public class ProcedimientosDAO {

    /** Procedimiento con un parámetro de entrada (IN) que devuelve filas. */
    public List<Reparacion> listarPorEstado(String estado) throws SQLException {
        List<Reparacion> lista = new ArrayList<>();
        String llamada = "{call sp_reparaciones_por_estado(?)}";

        try (Connection con = ConexionBD.conectar();
             CallableStatement cs = con.prepareCall(llamada)) {

            cs.setString(1, estado);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(ReparacionDAO.mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Procedimiento con un parámetro de entrada (IN) y uno de salida (OUT). */
    public BigDecimal facturadoPorMecanico(int idMecanico) throws SQLException {
        String llamada = "{call sp_facturado_por_mecanico(?, ?)}";

        try (Connection con = ConexionBD.conectar();
             CallableStatement cs = con.prepareCall(llamada)) {

            cs.setInt(1, idMecanico);
            cs.registerOutParameter(2, Types.DECIMAL);   // hay que declarar el tipo del parámetro OUT
            cs.execute();
            return cs.getBigDecimal(2);
        }
    }
}
