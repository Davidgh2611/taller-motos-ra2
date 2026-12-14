-- Ejecutar UNA VEZ como administrador (root) en MariaDB: crea la base de datos y un usuario
-- con permisos SOLO sobre ella (la aplicacion nunca usa root).
-- CAMBIA 'CAMBIA_ESTA_CLAVE' por una contrasena tuya y NO la subas a Git.

CREATE DATABASE IF NOT EXISTS taller_motos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'taller_app'@'localhost' IDENTIFIED BY 'CAMBIA_ESTA_CLAVE';
GRANT ALL PRIVILEGES ON taller_motos.* TO 'taller_app'@'localhost';
FLUSH PRIVILEGES;
