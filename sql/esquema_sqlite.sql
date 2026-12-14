-- Criterio e: estructura de la base de datos (SQLite)
-- Relacion 1:N -> un mecanico hace muchas reparaciones; cada reparacion la hace un unico mecanico.
-- Al volver a ejecutarlo, borra y recrea las tablas (primero la tabla "hija").
-- En SQLite las fechas se guardan como texto con formato AAAA-MM-DD.

DROP TABLE IF EXISTS reparaciones;
DROP TABLE IF EXISTS mecanicos;

CREATE TABLE mecanicos (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre           TEXT    NOT NULL,
    especialidad     TEXT    NOT NULL
                     CHECK (especialidad IN ('MOTOR', 'ELECTRICIDAD', 'SUSPENSION', 'GENERAL')),
    telefono         TEXT    UNIQUE,
    fecha_alta       TEXT    NOT NULL,
    num_reparaciones INTEGER NOT NULL DEFAULT 0 CHECK (num_reparaciones >= 0)
);

CREATE TABLE reparaciones (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    matricula     TEXT    NOT NULL,
    moto          TEXT    NOT NULL,
    fecha_entrada TEXT    NOT NULL,
    kilometros    INTEGER CHECK (kilometros >= 0),
    importe       DECIMAL(8, 2) NOT NULL CHECK (importe >= 0),
    estado        TEXT    NOT NULL DEFAULT 'PENDIENTE'
                  CHECK (estado IN ('PENDIENTE', 'EN_CURSO', 'TERMINADA')),
    id_mecanico   INTEGER NOT NULL,
    FOREIGN KEY (id_mecanico) REFERENCES mecanicos (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);
