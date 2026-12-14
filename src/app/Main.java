package app;

import conexion.ConexionBD;
import conexion.EjecutorScript;
import dao.MecanicoDAO;
import dao.ProcedimientosDAO;
import dao.ReparacionDAO;
import dao.TallerTransacciones;
import modelo.Mecanico;
import modelo.Reparacion;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final MecanicoDAO mecanicoDAO = new MecanicoDAO();
    private static final ReparacionDAO reparacionDAO = new ReparacionDAO();
    private static final TallerTransacciones transacciones = new TallerTransacciones();
    private static final ProcedimientosDAO procedimientos = new ProcedimientosDAO();
    private static final Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) {
        boolean salir = false;

        while (!salir) {
            mostrarMenu();
            String opcion = teclado.nextLine().trim();
            try {
                switch (opcion) {
                    case "1" -> probarConexion();
                    case "2" -> crearEsquemaYDatos();
                    case "3" -> probarIntegridad();
                    case "4" -> insertarReparacion();
                    case "5" -> cambiarEstado();
                    case "6" -> borrarReparacion();
                    case "7" -> demoConsultas();
                    case "8" -> DemoRecursos.demostrar();
                    case "9" -> demoTransaccion(false);
                    case "10" -> demoTransaccion(true);
                    case "11" -> demoProcedimientos();
                    case "0" -> salir = true;
                    default -> System.out.println("Opción no válida.");
                }
            } catch (SQLException e) {
                // El Main decide qué hacer con el error: mostrarlo SIN datos sensibles.
                System.out.println("[ERROR SQL] " + e.getMessage()
                        + " (SQLState=" + e.getSQLState() + ", código=" + e.getErrorCode() + ")");
            } catch (IOException e) {
                System.out.println("[ERROR de fichero] No se pudo leer un script de la carpeta sql/.");
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Tenías que escribir un número.");
            }
        }
        System.out.println("Fin.");
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== TALLER DE MOTOS · RA2 Acceso a Datos =====");
        System.out.println(" 1. Probar la conexión                          (criterio d)");
        System.out.println(" 2. Crear tablas y datos de prueba              (criterio e)");
        System.out.println(" 3. Probar la integridad referencial            (criterio e)");
        System.out.println(" 4. Insertar una reparación                     (criterio f)");
        System.out.println(" 5. Cambiar el estado de una reparación         (criterio f)");
        System.out.println(" 6. Borrar una reparación                       (criterio f)");
        System.out.println(" 7. Consultas                                   (criterios g, h)");
        System.out.println(" 8. Comprobar el cierre de recursos             (criterio i)");
        System.out.println(" 9. Transacción correcta (commit)               (criterio j)");
        System.out.println("10. Transacción con fallo (rollback)            (criterio j)");
        System.out.println("11. Procedimientos almacenados [solo MariaDB]   (ampliación)");
        System.out.println(" 0. Salir");
        System.out.print("Elige: ");
    }

    // --- d
    private static void probarConexion() throws SQLException {
        try (Connection con = ConexionBD.conectar()) {
            System.out.println("[OK] Conexión abierta satisfactoriamente");
            DatabaseMetaData meta = con.getMetaData();
            System.out.println("  Gestor: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("  Driver: " + meta.getDriverName() + " " + meta.getDriverVersion());
        }
    }

    // --- e
    private static void crearEsquemaYDatos() throws SQLException, IOException {
        String tipo = ConexionBD.tipoGestor();   // "sqlite" o "mariadb"
        Path esquema = Path.of("sql", "esquema_" + tipo + ".sql");
        Path datos = Path.of("sql", "datos_iniciales.sql");

        try (Connection con = ConexionBD.conectar()) {
            int n1 = EjecutorScript.ejecutar(con, esquema);
            System.out.println("[OK] " + esquema + ": " + n1 + " sentencias ejecutadas.");
            int n2 = EjecutorScript.ejecutar(con, datos);
            System.out.println("[OK] " + datos + ": " + n2 + " sentencias ejecutadas.");
        }
        System.out.println("Mecánicos: " + mecanicoDAO.contar() + " | Reparaciones: " + reparacionDAO.contar());
    }

    private static void probarIntegridad() {
        System.out.println("-- Reparación asignada a un mecánico que NO existe (id 999) --");
        Reparacion huerfana = new Reparacion(0, "0000-BBB", "Moto fantasma", LocalDate.now(), null,
                new BigDecimal("50.00"), "PENDIENTE", 999);
        try {
            reparacionDAO.insertar(huerfana);
            System.out.println("¡Se ha insertado! Falta activar las claves foráneas.");
        } catch (SQLException e) {
            System.out.println("[RECHAZADA] La base de datos no lo permite (es lo esperado).");
            System.out.println("  Motivo: " + e.getMessage());
            System.out.println("  SQLState=" + e.getSQLState() + ", código=" + e.getErrorCode());
        }
    }

    // --- f
    private static void insertarReparacion() throws SQLException {
        Reparacion nueva = new Reparacion(0, "5555-DFG", "Honda CB650R", LocalDate.now(), 4200,
                new BigDecimal("189.90"), "PENDIENTE", 2);
        int id = reparacionDAO.insertar(nueva);
        System.out.println("[INSERT] Reparación creada con id=" + id + " (generado por la BD)");
        System.out.println("  " + nueva);
    }

    private static void cambiarEstado() throws SQLException {
        int id = pedirNumero("Id de la reparación: ");
        System.out.print("Nuevo estado (PENDIENTE / EN_CURSO / TERMINADA): ");
        String estado = teclado.nextLine().trim().toUpperCase();
        int filas = reparacionDAO.actualizarEstado(id, estado);
        System.out.println("[UPDATE] Filas afectadas: " + filas);
        if (filas == 0) {
            System.out.println("  No existe ninguna reparación con id " + id + ".");
        } else {
            reparacionDAO.buscarPorId(id).ifPresent(r -> System.out.println("  Ahora: " + r));
        }
    }

    private static void borrarReparacion() throws SQLException {
        int id = pedirNumero("Id de la reparación a borrar: ");
        int filas = reparacionDAO.eliminar(id);
        System.out.println("[DELETE] Filas borradas: " + filas);
        System.out.println("  ¿Sigue existiendo? " + reparacionDAO.buscarPorId(id).isPresent());
    }

    // --- g, h
    private static void demoConsultas() throws SQLException {
        System.out.println("-- Todos los mecánicos (cada fila ya es un objeto Mecanico) --");
        for (Mecanico m : mecanicoDAO.listarTodos()) {
            System.out.println(m);
        }

        System.out.println("-- Todas las reparaciones --");
        for (Reparacion r : reparacionDAO.listarTodas()) {
            System.out.println(r);
        }

        System.out.print("Estado a filtrar (PENDIENTE / EN_CURSO / TERMINADA): ");
        String estado = teclado.nextLine().trim().toUpperCase();
        System.out.println("-- Reparaciones en estado '" + estado + "' (consulta con ?) --");
        List<Reparacion> filtradas = reparacionDAO.listarPorEstado(estado);
        if (filtradas.isEmpty()) {
            System.out.println("(ninguna)");
        }
        filtradas.forEach(System.out::println);

        System.out.println("-- Búsqueda por id = 1 y por id = 999 (Optional) --");
        Optional<Reparacion> encontrada = reparacionDAO.buscarPorId(1);
        System.out.println("id 1:   " + encontrada.map(Reparacion::toString).orElse("No existe"));
        System.out.println("id 999: " + reparacionDAO.buscarPorId(999).map(Reparacion::toString).orElse("No existe"));

        System.out.println("-- Total facturado por mecánico (JOIN + SUM + GROUP BY) --");
        for (Map.Entry<String, BigDecimal> e : reparacionDAO.facturadoPorMecanico().entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue() + " €");
        }

        System.out.println("-- Reparaciones con su mecánico (JOIN) --");
        reparacionDAO.listarConMecanico().forEach(System.out::println);
    }

    // --- j
    private static void demoTransaccion(boolean forzarError) throws SQLException {
        int idMecanico = 1;
        int reparacionesAntes = reparacionDAO.contar();
        int contadorAntes = contadorDe(idMecanico);
        System.out.println("Antes   -> reparaciones: " + reparacionesAntes
                + " | contador del mecánico " + idMecanico + ": " + contadorAntes);

        Reparacion r = new Reparacion(0, "7777-HJK", "BMW R 1250 GS", LocalDate.now(), 41250,
                new BigDecimal("315.00"), "PENDIENTE", idMecanico);
        try {
            int id = transacciones.registrarReparacion(r, forzarError);
            System.out.println("[TRANSACCIÓN COMPLETADA] commit() realizado. Reparación creada con id=" + id);
        } catch (SQLException e) {
            System.out.println("[TRANSACCIÓN FALLIDA] " + e.getMessage() + " -> rollback() realizado.");
        }

        System.out.println("Después -> reparaciones: " + reparacionDAO.contar()
                + " | contador del mecánico " + idMecanico + ": " + contadorDe(idMecanico));
        System.out.println(forzarError
                ? "  (debe ser igual que antes: el INSERT de la reparación se deshizo)"
                : "  (una reparación más y el contador +1: las dos operaciones se confirmaron)");
    }

    private static int contadorDe(int idMecanico) throws SQLException {
        return mecanicoDAO.buscarPorId(idMecanico).map(Mecanico::getNumReparaciones).orElse(0);
    }

    // --- ampliación
    private static void demoProcedimientos() throws SQLException {
        if (!"mariadb".equals(ConexionBD.tipoGestor())) {
            System.out.println("SQLite no tiene procedimientos almacenados. Configura MariaDB en config.properties.");
            return;
        }
        System.out.print("Estado para sp_reparaciones_por_estado: ");
        String estado = teclado.nextLine().trim().toUpperCase();
        procedimientos.listarPorEstado(estado).forEach(System.out::println);

        int id = pedirNumero("Id de mecánico para sp_facturado_por_mecanico: ");
        System.out.println("Total facturado: " + procedimientos.facturadoPorMecanico(id) + " €");
    }

    private static int pedirNumero(String texto) {
        System.out.print(texto);
        return Integer.parseInt(teclado.nextLine().trim());
    }
}
