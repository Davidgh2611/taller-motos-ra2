package dao;

import conexion.ConexionBD;
import modelo.Reparacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Criterio j: dos operaciones dependientes en una transacción.
 *
 * Registrar una reparación son DOS cambios que tienen que ir juntos:
 *   1. INSERT de la reparación.
 *   2. UPDATE del contador num_reparaciones de su mecánico.
 * Si el segundo falla, el primero se deshace: el contador nunca queda descuadrado.
 */
public class TallerTransacciones {

    public int registrarReparacion(Reparacion r, boolean forzarError) throws SQLException {
        String sqlReparacion = "INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) "
                             + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlContador = "UPDATE mecanicos SET num_reparaciones = num_reparaciones + 1 WHERE id = ?";

        try (Connection con = ConexionBD.conectar()) {
            boolean autoCommitOriginal = con.getAutoCommit();
            con.setAutoCommit(false);                       // 1. empieza la transacción
            try {
                // Operación 1: la reparación. Usamos el id que genera la BD.
                int idReparacion;
                try (PreparedStatement ps1 = con.prepareStatement(sqlReparacion, Statement.RETURN_GENERATED_KEYS)) {
                    ReparacionDAO.rellenarParametros(ps1, r);
                    ps1.executeUpdate();
                    try (ResultSet claves = ps1.getGeneratedKeys()) {
                        claves.next();
                        idReparacion = claves.getInt(1);
                    }
                }

                if (forzarError) {                          // simula una caída entre las dos operaciones
                    throw new SQLException("Fallo forzado para probar el rollback.");
                }

                // Operación 2: sumar 1 al contador del mecánico.
                try (PreparedStatement ps2 = con.prepareStatement(sqlContador)) {
                    ps2.setInt(1, r.getIdMecanico());
                    if (ps2.executeUpdate() != 1) {          // si no existe el mecánico, no se ha sumado nada
                        throw new SQLException("No existe el mecánico " + r.getIdMecanico() + ".");
                    }
                }

                con.commit();                               // 2a. todo bien: se confirman las DOS
                r.setId(idReparacion);
                return idReparacion;

            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();                         // 2b. algo falló: se deshacen las DOS
                } catch (SQLException exRollback) {
                    e.addSuppressed(exRollback);            // no perdemos el error original
                }
                throw e;
            } finally {
                con.setAutoCommit(autoCommitOriginal);      // dejamos la conexión como estaba
            }
        }                                                   // aquí se cierra la conexión
    }
}
