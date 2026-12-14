-- Criterio e: estructura de la base de datos (MariaDB)
-- La base de datos y el usuario se crean ANTES con crear_bd_mariadb.sql (como administrador).
-- Este script solo crea las tablas dentro de la base de datos a la que te conectes.

DROP TABLE IF EXISTS reparaciones;
DROP TABLE IF EXISTS mecanicos;

CREATE TABLE mecanicos (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    nombre           VARCHAR(80) NOT NULL,
    especialidad     VARCHAR(20) NOT NULL,
    telefono         VARCHAR(20) UNIQUE,
    fecha_alta       DATE        NOT NULL,
    num_reparaciones INT         NOT NULL DEFAULT 0,
    CONSTRAINT ck_mecanicos_especialidad CHECK (especialidad IN ('MOTOR', 'ELECTRICIDAD', 'SUSPENSION', 'GENERAL')),
    CONSTRAINT ck_mecanicos_num CHECK (num_reparaciones >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE reparaciones (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    matricula     VARCHAR(8)    NOT NULL,
    moto          VARCHAR(40)   NOT NULL,
    fecha_entrada DATE          NOT NULL,
    kilometros    INT,
    importe       DECIMAL(8, 2) NOT NULL,
    estado        VARCHAR(10)   NOT NULL DEFAULT 'PENDIENTE',
    id_mecanico   INT           NOT NULL,
    CONSTRAINT ck_reparaciones_km CHECK (kilometros >= 0),
    CONSTRAINT ck_reparaciones_importe CHECK (importe >= 0),
    CONSTRAINT ck_reparaciones_estado CHECK (estado IN ('PENDIENTE', 'EN_CURSO', 'TERMINADA')),
    CONSTRAINT fk_reparaciones_mecanico FOREIGN KEY (id_mecanico) REFERENCES mecanicos (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
