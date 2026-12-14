# Acceso a Datos · RA2 · David González Hernández

**Centro:** IES Antonio Gala
**Temática:** Taller de motos (mecánicos y reparaciones)
**Entorno:** JDK 25 · IntelliJ IDEA 2026.2 · SQLite 3.53.4 (gestor del proyecto) y MariaDB 12.3.4 (Docker, puerto 3310; pruebas en DBeaver) · driver sqlite-jdbc 3.53.4.0

## Cómo ejecutarlo

1. Abre la carpeta del proyecto en IntelliJ (JDK 25). El driver ya está en `lib/` y vinculado al módulo.
2. (Opcional) Copia `config.properties.example` como `config.properties`. Sin él se usa SQLite con el fichero `taller.db`.
3. Ejecuta `app.Main` con el *Working directory* en la raíz del proyecto (configuración «Main» incluida).
4. Elige la **opción 2** para crear las tablas y los datos de prueba. Después, el resto de opciones.

| Opción | Qué hace | Criterio |
|---|---|---|
| 1 | Abre la conexión y muestra gestor y driver | d |
| 2 | Crea las tablas (`sql/esquema_sqlite.sql`) y los datos (`sql/datos_iniciales.sql`) | e |
| 3 | Intenta insertar una reparación con un mecánico que no existe | e |
| 4, 5, 6 | Insertar, cambiar el estado y borrar una reparación | f |
| 7 | Todas las consultas | g, h |
| 8 | Comprueba que los recursos se cierran | i |
| 9, 10 | Transacción con commit y con rollback | j |
| 11 | Procedimientos almacenados (solo MariaDB) | ampliación |

### Estructura

```
lib/        sqlite-jdbc-3.53.4.0.jar
sql/        esquema_sqlite.sql, esquema_mariadb.sql, datos_iniciales.sql,
            crear_bd_mariadb.sql, procedimientos_mariadb.sql
src/
  conexion/ ConexionBD, EjecutorScript
  modelo/   Mecanico, Reparacion
  dao/      MecanicoDAO, ReparacionDAO, TallerTransacciones, ProcedimientosDAO
  app/      Main, DemoRecursos
evidencias/ capturas
```

## a) Ventajas e inconvenientes de utilizar conectores

**Qué es un conector:** un conector (como un driver JDBC) es una librería que hace de puente entre nuestro programa en Java y el sistema de base de datos. Traduce las llamadas estándar de Java a las instrucciones específicas que entiende cada motor para poder conectarnos y ejecutar consultas SQL.

| Aspecto | sqlite-jdbc | mariadb-java-client |
|---|---|---|
| Tipo de base de datos | Base de datos embebida en un archivo local | Servidor de base de datos cliente-servidor |
| Instalación / servidor | No requiere instalar ni arrancar un servidor | Requiere un servidor MariaDB instalado y en marcha |
| Conexión / URL | Ruta a un fichero (`jdbc:sqlite:...`) | Dirección de red, puerto, usuario y contraseña |
| Concurrencia | Más limitada en escrituras simultáneas | Pensada para múltiples conexiones concurrentes |
| Uso habitual en clase / pruebas | Rápido de montar sin configuración previa | Más cercano a un entorno real con servidor |
| Dependencia en Java | Se añade como librería al proyecto | Se añade como librería al proyecto |

**Ventajas aplicadas al taller:**
1. **Montaje rápido:** al guardar los datos del taller en un archivo local, puedo probar la aplicación enseguida sin levantar un servidor.
2. **Portabilidad:** puedo mover el proyecto y la base de datos del taller fácilmente entre los ordenadores de clase y de casa.
3. **Poca configuración:** ideal para empezar y centrarme en la lógica Java y el SQL básico del taller.

**Inconvenientes aplicados al taller:**
1. **Menos multiusuario:** si varios puestos del taller escriben a la vez, se nota más la limitación frente a un servidor.
2. **Escalabilidad:** si el taller crece mucho, con más datos y usuarios, un servidor externo encaja mejor.
3. **Menos funciones de servidor:** no tiene la gestión centralizada de usuarios y red de un gestor en servidor.

## b) Gestores embebido e independiente

![SQLite](evidencias/AD-2.b_sqlite.png)
![MariaDB](evidencias/AD-2.b_mariadb.png)

**Diferencias que he notado:** la diferencia principal que he notado es que SQLite funciona con un archivo local sin servidor, mientras que MariaDB trabaja como un servicio al que te conectas. Además, en SQLite los tipos de datos son más flexibles y todo queda más autocontenido, mientras que MariaDB está más orientado a entornos multiusuario y de red. En la práctica, con SQLite solo tuve que elegir el fichero `taller.db` en DBeaver. Para MariaDB tuve que arrancar un contenedor de Docker, buscar un puerto libre (el 3306 y el 3307 ya estaban ocupados, así que usé el 3310), poner usuario y contraseña, y DBeaver me dio el error «No database selected» hasta que añadí `USE taller_motos;` al script.

## c) Conector idóneo

- Driver: **sqlite-jdbc 3.53.4.0** (`org.xerial:sqlite-jdbc`), descargado de la página oficial del proyecto: github.com/xerial/sqlite-jdbc (releases).
- Está en `lib/` y vinculado en *Project Structure → Modules → Dependencies*.

**Por qué este conector:** elegí el conector de SQLite porque para esta práctica del taller me resultaba más rápido y cómodo empezar sin tener que configurar un servidor ni credenciales de red. Así podía centrarme en probar las tablas, las consultas y el código Java desde el primer momento.

![Driver vinculado](evidencias/AD-2.c_ide_jar.png)

## d) Conexión

Clase: [`ConexionBD.java`](src/conexion/ConexionBD.java).

- La URL, el usuario y la contraseña se leen de `config.properties` (o la contraseña de la variable `AD_DB_PASSWORD`). No hay credenciales en el código.
- `config.properties` está en `.gitignore`; en el repositorio solo está `config.properties.example`.
- Si falla, el mensaje solo muestra el código de error y el SQLState: nunca la URL, el usuario ni la contraseña.
- En SQLite activa las claves foráneas (`PRAGMA foreign_keys = ON`) en cada conexión.

![Conexión correcta](evidencias/AD-2.d_conexion.png)
![Error controlado](evidencias/AD-2.d_error.png)

## e) Estructura de la base de datos

Relación **1:N**: un mecánico hace muchas reparaciones; cada reparación la hace un único mecánico.

**mecanicos**

| Columna | Tipo (SQLite / MariaDB) | Restricciones |
|---|---|---|
| id | INTEGER / INT | PK autoincremental |
| nombre | TEXT / VARCHAR(80) | NOT NULL |
| especialidad | TEXT / VARCHAR(20) | NOT NULL, CHECK (MOTOR, ELECTRICIDAD, SUSPENSION, GENERAL) |
| telefono | TEXT / VARCHAR(20) | UNIQUE, opcional (NULL) |
| fecha_alta | TEXT / DATE | NOT NULL |
| num_reparaciones | INTEGER / INT | NOT NULL, DEFAULT 0, CHECK ≥ 0 |

**reparaciones**

| Columna | Tipo (SQLite / MariaDB) | Restricciones |
|---|---|---|
| id | INTEGER / INT | PK autoincremental |
| matricula | TEXT / VARCHAR(8) | NOT NULL |
| moto | TEXT / VARCHAR(40) | NOT NULL |
| fecha_entrada | TEXT / DATE | NOT NULL |
| kilometros | INTEGER / INT | opcional (NULL), CHECK ≥ 0 |
| importe | DECIMAL(8,2) | NOT NULL, CHECK ≥ 0 |
| estado | TEXT / VARCHAR(10) | NOT NULL, DEFAULT 'PENDIENTE', CHECK (PENDIENTE, EN_CURSO, TERMINADA) |
| id_mecanico | INTEGER / INT | NOT NULL, FK → mecanicos.id (ON DELETE RESTRICT) |

Las tablas se crean desde Java con [`EjecutorScript`](src/conexion/EjecutorScript.java) (opción 2). La opción 3 intenta asignar una reparación al mecánico 999 y la base de datos la rechaza.

**Explicación del modelo:** en el taller, la tabla `mecanicos` representa la entidad principal y la tabla `reparaciones` los registros asociados. La relación es 1:N porque un mismo mecánico puede hacer muchas reparaciones a lo largo del tiempo, pero cada reparación concreta la hace uno solo.

![Estructura](evidencias/AD-2.e_estructura.png)
![Integridad](evidencias/AD-2.e_integridad.png)

## f) Modificación de datos

Clase: [`ReparacionDAO.java`](src/dao/ReparacionDAO.java). Todo con `PreparedStatement`; el Main no tiene SQL.

```java
// INSERT: recupera la clave generada
String sql = "INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) "
           + "VALUES (?, ?, ?, ?, ?, ?, ?)";
try (Connection con = ConexionBD.conectar();
     PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
    rellenarParametros(ps, r);        // setString, setInt, setBigDecimal, setNull...
    ps.executeUpdate();
    try (ResultSet claves = ps.getGeneratedKeys()) { ... }
}

// UPDATE: devuelve el nº de filas afectadas
String sql = "UPDATE reparaciones SET estado = ? WHERE id = ?";
ps.setString(1, nuevoEstado);
ps.setInt(2, id);
return ps.executeUpdate();

// DELETE por clave primaria
String sql = "DELETE FROM reparaciones WHERE id = ?";
ps.setInt(1, id);
return ps.executeUpdate();
```

| Operación | Antes | Después |
|---|---|---|
| INSERT | ![](evidencias/AD-2.f_insert_antes.png) | ![](evidencias/AD-2.f_insert_despues.png) |
| UPDATE | ![](evidencias/AD-2.f_update_antes.png) | ![](evidencias/AD-2.f_update_despues.png) |
| DELETE | ![](evidencias/AD-2.f_delete_antes.png) | ![](evidencias/AD-2.f_delete_despues.png) |

## g) Objetos para los resultados

Clases: [`Mecanico`](src/modelo/Mecanico.java) y [`Reparacion`](src/modelo/Reparacion.java), con constructor vacío, constructor completo, getters, setters y `toString()`. Cada DAO tiene un único método `mapear(ResultSet)` que convierte una fila en un objeto.

| Tabla.columna | Clase.atributo | Tipo Java | Cómo se lee |
|---|---|---|---|
| mecanicos.id | Mecanico.id | int | getInt |
| mecanicos.nombre | Mecanico.nombre | String | getString |
| mecanicos.especialidad | Mecanico.especialidad | String | getString |
| mecanicos.telefono | Mecanico.telefono | String (puede ser null) | getString → null si es NULL |
| mecanicos.fecha_alta | Mecanico.fechaAlta | LocalDate | getString + LocalDate.parse |
| mecanicos.num_reparaciones | Mecanico.numReparaciones | int | getInt |
| reparaciones.id | Reparacion.id | int | getInt |
| reparaciones.matricula | Reparacion.matricula | String | getString |
| reparaciones.moto | Reparacion.moto | String | getString |
| reparaciones.fecha_entrada | Reparacion.fechaEntrada | LocalDate | getString + LocalDate.parse |
| reparaciones.kilometros | Reparacion.kilometros | Integer (puede ser null) | getInt + wasNull() |
| reparaciones.importe | Reparacion.importe | BigDecimal | getBigDecimal |
| reparaciones.estado | Reparacion.estado | String | getString |
| reparaciones.id_mecanico | Reparacion.idMecanico | int | getInt |

## h) Consultas

En [`ReparacionDAO`](src/dao/ReparacionDAO.java) y [`MecanicoDAO`](src/dao/MecanicoDAO.java) (opción 7):

| Tipo | Método | Devuelve |
|---|---|---|
| General | `listarTodas()`, `MecanicoDAO.listarTodos()` | `List<Reparacion>`, `List<Mecanico>` |
| Filtrada con `?` | `listarPorEstado(estado)` | `List<Reparacion>` (vacía si no hay ninguna) |
| Por clave primaria | `buscarPorId(id)` | `Optional<Reparacion>` («No existe» si no la encuentra) |
| Agregada + JOIN | `facturadoPorMecanico()` | `Map<String, BigDecimal>` (SUM + GROUP BY) |
| JOIN | `listarConMecanico()` | `List<String>`: mezcla columnas de las dos tablas |

![Consultas](evidencias/AD-2.h_consultas.png)

## i) Liberación de recursos

Todos los accesos de los DAO usan try-with-resources. Ejemplo de `listarTodas()`:

```java
try (Connection con = ConexionBD.conectar();
     PreparedStatement ps = con.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
    while (rs.next()) {
        lista.add(mapear(rs));
    }
}   // aquí se cierran solos: primero rs, luego ps, luego con
```

**Explicación técnica:** try-with-resources declara la conexión, el Statement o el ResultSet dentro del paréntesis del `try` para que Java los cierre automáticamente al terminar el bloque, incluso si ocurre una excepción. Si no se cierran, pueden quedar conexiones abiertas, fugas de memoria o bloqueos en la base de datos que hagan fallar el programa al cabo de un rato. Lo comprobé con la opción 8: dentro del `try` los tres objetos están abiertos (`isClosed()` devuelve `false`) y fuera están cerrados (`true`). Se cierran en orden inverso al que se abrieron: primero el ResultSet, luego el PreparedStatement y al final la Connection.

![Cierre](evidencias/AD-2.i_cierre.png)

## j) Transacciones

Clase: [`TallerTransacciones.java`](src/dao/TallerTransacciones.java). Registrar una reparación son dos operaciones dependientes:

1. `INSERT` de la reparación (se recupera su id generado).
2. `UPDATE mecanicos SET num_reparaciones = num_reparaciones + 1` de su mecánico.

Se hace con `setAutoCommit(false)`, `commit()` si todo va bien, `rollback()` si algo falla, y en el `finally` se restaura el autocommit. El parámetro `forzarError` lanza un fallo entre las dos operaciones.

![Commit](evidencias/AD-2.j_commit.png)
![Rollback](evidencias/AD-2.j_rollback.png)

**Reflexión sobre el rollback:** si hacemos varias inserciones o actualizaciones seguidas sin transacción y falla la segunda operación a mitad, la primera se quedaría guardada y la base de datos quedaría a medias e inconsistente. Con una transacción, o se confirman todos los cambios juntos (commit) o se deshacen todos (rollback) si algo falla. En mi taller, si se guardara la reparación pero fallara la suma del contador, Antonio Ruiz tendría una reparación más en la tabla `reparaciones` pero su `num_reparaciones` no cambiaría, y los datos ya no cuadrarían. En la captura del rollback se ve que no pasa: antes y después hay 8 reparaciones y el contador sigue en 4.

## Ampliación: procedimientos almacenados

`sql/procedimientos_mariadb.sql` crea `sp_reparaciones_por_estado` (parámetro IN) y `sp_facturado_por_mecanico` (IN y OUT). Se llaman desde [`ProcedimientosDAO`](src/dao/ProcedimientosDAO.java) con `CallableStatement` (opción 11). No lo he probado desde Java porque el proyecto usa SQLite, y SQLite no tiene procedimientos almacenados.
