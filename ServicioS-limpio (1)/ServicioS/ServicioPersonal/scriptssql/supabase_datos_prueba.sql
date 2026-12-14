-- DATOS DE PRUEBA (opcional). Ejecutar DESPUÉS de supabase_schema.sql
INSERT INTO alumnos (id_alu, numero_control, nombre, apellidos, horas_requeridas) VALUES
(1, '20230001', 'Ana',   'Pérez López', 340),
(2, '20230002', 'Luis',  'Gómez Ruiz',  340),
(3, '20230003', 'María', 'Torres Díaz', 340);

-- Como se insertaron ids a mano, se ajusta el contador para los próximos
SELECT setval(pg_get_serial_sequence('alumnos', 'id_alu'), (SELECT MAX(id_alu) FROM alumnos));

INSERT INTO asistencias (id_alumno, hora_entrada, hora_salida, cierre) VALUES
(1, '2026-11-16 08:00:00', '2026-11-16 12:00:00', 'NORMAL'),
(1, '2026-11-16 13:00:00', '2026-11-16 15:30:00', 'NORMAL'),
(1, '2026-11-17 08:05:00', '2026-11-17 13:05:00', 'AUTOMATICO'),
(2, '2026-11-16 09:00:00', '2026-11-16 13:00:00', 'NORMAL'),
(2, '2026-11-18 09:10:00', '2026-11-18 12:40:00', 'NORMAL');

INSERT INTO ajustes_horas (id_alumno, tipo, minutos, comentario, autor, id_usuario, fecha_hora) VALUES
(1, 'AUMENTO',   120, 'Evento de difusión fuera de horario', 'Supervisor (superv)', 2, '2026-11-20 10:00:00'),
(2, 'DESCUENTO',  30, 'Salida anticipada no registrada',     'Supervisor (superv)', 2, '2026-11-20 10:05:00');

SELECT * FROM alumnos;
SELECT * FROM asistencias;
SELECT * FROM ajustes_horas;
