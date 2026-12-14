-- ADMINISTRAR USUARIOS DEL PERSONAL (PostgreSQL / Supabase)
-- Ejecuta solo la(s) línea(s) que necesites. Roles: 1 = Administrador, 2 = Supervisor

-- Ver usuarios
SELECT u.id_usuario, u.usuario, u.nombre, r.nombre AS rol, u.activo
FROM usuarios u JOIN roles r ON r.id_rol = u.id_rol;

-- Agregar un supervisor nuevo
-- INSERT INTO usuarios (usuario, contrasena, nombre, id_rol)
-- VALUES ('jperez', encode(sha256(convert_to('ContraseñaNueva', 'UTF8')), 'hex'), 'Juan Pérez', 2);

-- Cambiar la contraseña de un usuario
-- UPDATE usuarios SET contrasena = encode(sha256(convert_to('OtraContraseña', 'UTF8')), 'hex') WHERE usuario = 'superv';

-- Desactivar (ya no puede entrar, pero se conserva en la bitácora)
-- UPDATE usuarios SET activo = 0 WHERE usuario = 'jperez';
