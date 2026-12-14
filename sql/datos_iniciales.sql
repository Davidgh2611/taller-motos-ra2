-- Datos de prueba inventados (valen para SQLite y MariaDB). Ejecutar DESPUES del esquema.
-- num_reparaciones de cada mecanico coincide con las reparaciones que tiene asignadas.

INSERT INTO mecanicos (nombre, especialidad, telefono, fecha_alta, num_reparaciones) VALUES ('Antonio Ruiz', 'MOTOR', '611222333', '2019-03-01', 3);
INSERT INTO mecanicos (nombre, especialidad, telefono, fecha_alta, num_reparaciones) VALUES ('Lucia Mena', 'ELECTRICIDAD', '622333444', '2021-09-15', 2);
INSERT INTO mecanicos (nombre, especialidad, telefono, fecha_alta, num_reparaciones) VALUES ('Javi Ortega', 'SUSPENSION', NULL, '2024-01-10', 2);

INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) VALUES ('1234-KLM', 'Yamaha MT-07', '2026-11-03', 18450, 95.40, 'TERMINADA', 1);
INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) VALUES ('2468-RST', 'Yamaha YZ 125', '2026-11-20', NULL, 780.50, 'EN_CURSO', 1);
INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) VALUES ('1357-MNP', 'Suzuki DR-Z 400', '2026-10-28', 32100, 210.00, 'TERMINADA', 1);
INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) VALUES ('9753-VWX', 'Honda CRF 300L', '2026-11-29', 7600, 30.00, 'PENDIENTE', 2);
INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) VALUES ('8642-YZB', 'Ducati Monster 937', '2026-11-10', 15000, 520.00, 'TERMINADA', 2);
INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) VALUES ('4321-FGH', 'KTM 390 Duke', '2026-11-18', 9870, 142.00, 'EN_CURSO', 3);
INSERT INTO reparaciones (matricula, moto, fecha_entrada, kilometros, importe, estado, id_mecanico) VALUES ('8765-JKL', 'Kawasaki Z900', '2026-11-25', 21300, 365.00, 'PENDIENTE', 3);
