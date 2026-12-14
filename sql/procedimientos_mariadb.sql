-- AMPLIACION (solo MariaDB). Procedimientos almacenados para probar CallableStatement.
-- Ejecutar con el cliente de linea de comandos (admite DELIMITER):
--   mariadb -u taller_app -p taller_motos < sql/procedimientos_mariadb.sql

DROP PROCEDURE IF EXISTS sp_reparaciones_por_estado;
DROP PROCEDURE IF EXISTS sp_facturado_por_mecanico;

DELIMITER //

CREATE PROCEDURE sp_reparaciones_por_estado(IN p_estado VARCHAR(10))
BEGIN
    SELECT id, matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico
    FROM reparaciones
    WHERE estado = p_estado
    ORDER BY fecha_entrada;
END //

CREATE PROCEDURE sp_facturado_por_mecanico(IN p_id_mecanico INT, OUT p_total DECIMAL(10, 2))
BEGIN
    SELECT COALESCE(SUM(importe), 0) INTO p_total FROM reparaciones WHERE id_mecanico = p_id_mecanico;
END //

DELIMITER ;
