package com.mycompany.servicio;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class Conexion {

    private static final String HOST = "aws-1-us-west-2.pooler.supabase.com";
    private static final String USUARIO = "https://ezepmzvfnfilxonypxzh.supabase.co";
    private static final String CONTRASENA = "Blazhelcaballo24*";

    private static final String URL = "jdbc:postgresql://" + HOST + ":5432/postgres"
            + "?sslmode=require&connectTimeout=10";

    private static final String ZONA_HORARIA = "America/Mexico_City";

    private static final String FMT = "'YYYY-MM-DD HH24:MI:SS'";
    private static final int HORAS_MAXIMAS = 5;

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException cnfe) {
            System.out.println("No se encontró el driver de PostgreSQL (org.postgresql:postgresql): " + cnfe.getMessage());
        }
    }

    public Conexion() {
    }

    public Connection conectar() throws SQLException {
        Connection con = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
        try (java.sql.Statement tz = con.createStatement()) {
            tz.execute("SET TIME ZONE '" + ZONA_HORARIA + "'");
        } catch (SQLException ex) {
            con.close();
            throw ex;
        }
        
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE asistencias SET hora_salida = hora_entrada + INTERVAL '" + HORAS_MAXIMAS + " hours', "
                + "cierre = 'AUTOMATICO' "
                + "WHERE hora_salida IS NULL AND hora_entrada <= LOCALTIMESTAMP(0) - INTERVAL '" + HORAS_MAXIMAS + " hours'")) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            con.close();
            throw ex;
        }
        return con;
    }

    private static SQLException error(String mensaje) {
        return new SQLException(mensaje, "45000");
    }

    private static int bloquearAlumno(Connection con, String numeroControl) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id_alu FROM alumnos WHERE numero_control = ? FOR UPDATE")) {
            ps.setString(1, numeroControl == null ? "" : numeroControl.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id_alu") : -1;
            }
        }
    }

    private static String patron(String texto) {
        return "%" + (texto == null ? "" : texto.trim()) + "%";
    }

    private static int idAlumno(Connection con, String numeroControl) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id_alu FROM alumnos WHERE numero_control = ?")) {
            ps.setString(1, numeroControl == null ? "" : numeroControl.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id_alu") : -1;
            }
        }
    }

    private static void validarAlumno(Alumno obj) throws SQLException {
        if (Util.vacio(obj.getNumeroControl()) || Util.vacio(obj.getNombre()) || Util.vacio(obj.getApellidos())) {
            throw error("Todos los datos del alumno son obligatorios.");
        }
    }

    public Usuario iniciarSesion(String usuario, String contrasena) throws SQLException {
        String sql = "SELECT u.id_usuario, u.usuario, u.id_rol, r.nombre AS rol "
                + "FROM usuarios u JOIN roles r ON r.id_rol = u.id_rol "
                + "WHERE u.usuario = ? AND u.contrasena = encode(sha256(convert_to(?::text, 'UTF8')), 'hex') AND u.activo = 1";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario == null ? "" : usuario.trim());
            ps.setString(2, contrasena == null ? "" : contrasena);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Usuario(rs.getInt("id_usuario"), rs.getString("usuario"),
                        rs.getInt("id_rol"), rs.getString("rol"));
            }
        }
    }

    public void altaAlumno(Alumno obj) throws SQLException {
        validarAlumno(obj);

        String SQLInsercion = "INSERT INTO alumnos (numero_control, nombre, apellidos, horas_requeridas) "
                + "VALUES (?,?,?,?)";

        Connection con = null;

        try {

            con = conectar();

            con.setAutoCommit(false);

            if (idAlumno(con, obj.getNumeroControl()) != -1) {
                throw error("Ya existe un alumno con ese número de control.");
            }

            PreparedStatement psInsercion = con.prepareStatement(SQLInsercion);

            psInsercion.setString(1, obj.getNumeroControl().trim());
            psInsercion.setString(2, obj.getNombre().trim());
            psInsercion.setString(3, obj.getApellidos().trim());
            psInsercion.setInt(4, obj.getHorasRequeridas() > 0 ? obj.getHorasRequeridas() : 340);

            int filasInsercion = psInsercion.executeUpdate();

            con.commit();
            con.setAutoCommit(true);

            System.out.println("Filas afectadas insercion: " + filasInsercion);
            System.out.println("Transaccion exitosa");
        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                }
            }

            System.out.println("Se cancelo la operacion");
            System.out.println("Error: " + ex.getMessage());
            throw ex;   // para que la ventana muestre el error
        } finally {

            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void modificarAlumno(String controlActual, Alumno obj) throws SQLException {
        validarAlumno(obj);

        String SQLActualizacion = "UPDATE alumnos SET numero_control=?, nombre=?, apellidos=?, "
                + "horas_requeridas=? WHERE id_alu=?";

        Connection con = null;

        try {

            con = conectar();

            con.setAutoCommit(false);

            int id = bloquearAlumno(con, controlActual);
            if (id == -1) {
                throw error("El alumno no existe.");
            }
            int otro = idAlumno(con, obj.getNumeroControl());
            if (otro != -1 && otro != id) {
                throw error("Ya existe otro alumno con ese número de control.");
            }

            PreparedStatement psActualizacion = con.prepareStatement(SQLActualizacion);

            psActualizacion.setString(1, obj.getNumeroControl().trim());
            psActualizacion.setString(2, obj.getNombre().trim());
            psActualizacion.setString(3, obj.getApellidos().trim());
            psActualizacion.setInt(4, obj.getHorasRequeridas());
            psActualizacion.setInt(5, id);

            int filasActualizacion = psActualizacion.executeUpdate();

            con.commit();
            con.setAutoCommit(true);

            System.out.println("Filas afectadas actualizacion: " + filasActualizacion);
            System.out.println("Transaccion exitosa");
        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                }
            }

            System.out.println("Se cancelo la operacion");
            System.out.println("Error: " + ex.getMessage());
            throw ex;
        } finally {

            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void eliminarAlumno(String numeroControl) throws SQLException {

        String SQLEliminacionAjustes = "DELETE FROM ajustes_horas WHERE id_alumno=?";
        String SQLEliminacionAsistencias = "DELETE FROM asistencias WHERE id_alumno=?";
        String SQLEliminacion = "DELETE FROM alumnos WHERE id_alu=?";

        Connection con = null;

        try {

            con = conectar();

            con.setAutoCommit(false);

            int id = bloquearAlumno(con, numeroControl);
            if (id == -1) {
                throw error("El alumno no existe.");
            }

            PreparedStatement psEliminacionAjustes = con.prepareStatement(SQLEliminacionAjustes);
            PreparedStatement psEliminacionAsistencias = con.prepareStatement(SQLEliminacionAsistencias);
            PreparedStatement psEliminacion = con.prepareStatement(SQLEliminacion);

            psEliminacionAjustes.setInt(1, id);
            int filasAjustes = psEliminacionAjustes.executeUpdate();

            psEliminacionAsistencias.setInt(1, id);
            int filasAsistencias = psEliminacionAsistencias.executeUpdate();

            psEliminacion.setInt(1, id);
            int filasEliminacion = psEliminacion.executeUpdate();

            con.commit();
            con.setAutoCommit(true);

            System.out.println("Filas afectadas eliminacion ajustes: " + filasAjustes);
            System.out.println("Filas afectadas eliminacion asistencias: " + filasAsistencias);
            System.out.println("Filas afectadas eliminacion alumno: " + filasEliminacion);
            System.out.println("Transaccion exitosa");
        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                }
            }

            System.out.println("Se cancelo la operacion");
            System.out.println("Error: " + ex.getMessage());
            throw ex;
        } finally {

            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public List<Alumno> consultarAlumnos(String texto) throws SQLException {
        String sql = "SELECT a.numero_control, a.nombre, a.apellidos, a.horas_requeridas, "
                + "(SELECT COUNT(*) FROM asistencias s WHERE s.id_alumno = a.id_alu AND s.hora_salida IS NULL) AS abiertas "
                + "FROM alumnos a "
                + "WHERE a.numero_control ILIKE ? OR CONCAT(a.nombre, ' ', a.apellidos) ILIKE ? "
                + "ORDER BY a.apellidos, a.nombre";
        List<Alumno> lista = new ArrayList<Alumno>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron(texto));
            ps.setString(2, patron(texto));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Alumno(rs.getString("numero_control"), rs.getString("nombre"),
                            rs.getString("apellidos"), rs.getInt("horas_requeridas"),
                            rs.getInt("abiertas") > 0));
                }
            }
        }
        return lista;
    }

    //consulta en la pestana asistencias
    public List<Object[]> consultarAsistencias(String control, String desde, String hasta,
            boolean soloAbiertas) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT s.id_asistencia, a.numero_control, CONCAT(a.nombre, ' ', a.apellidos) AS alumno, "
                + "to_char(s.hora_entrada, 'YYYY-MM-DD') AS fecha, "
                + "to_char(s.hora_entrada, 'HH24:MI:SS') AS entrada, "
                + "to_char(s.hora_salida, 'HH24:MI:SS') AS salida, "
                + "FLOOR(EXTRACT(EPOCH FROM (s.hora_salida - s.hora_entrada)) / 60)::int AS minutos, s.cierre "
                + "FROM asistencias s, alumnos a WHERE a.id_alu = s.id_alumno");
        List<String> params = new ArrayList<String>();
        if (control != null) {
            sql.append(" AND a.numero_control = ?");
            params.add(control);
        }
        if (desde != null) {
            sql.append(" AND DATE(s.hora_entrada) >= ?::date");
            params.add(desde);
        }
        if (hasta != null) {
            sql.append(" AND DATE(s.hora_entrada) <= ?::date");
            params.add(hasta);
        }
        if (soloAbiertas) {
            sql.append(" AND s.hora_salida IS NULL");
        }
        sql.append(" ORDER BY s.hora_entrada DESC LIMIT 500");

        List<Object[]> filas = new ArrayList<Object[]>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int minutos = rs.getInt("minutos");
                    boolean sinSalida = rs.wasNull();
                    String salida = rs.getString("salida");
                    String cierre = rs.getString("cierre");
                    filas.add(new Object[]{rs.getLong("id_asistencia"), rs.getString("numero_control"),
                        rs.getString("alumno"), rs.getString("fecha"), rs.getString("entrada"),
                        salida == null ? "" : salida, sinSalida ? "—" : Util.hhmm(minutos),
                        cierre == null ? "Abierta" : cierre});
                }
            }
        }
        return filas;
    }

    //Alumnos con sesión abierta
    public List<Object[]> presentesAhora() throws SQLException {
        String sql = "SELECT CONCAT(a.nombre, ' ', a.apellidos) AS alumno, "
                + "to_char(s.hora_entrada, 'HH24:MI:SS') AS entrada, "
                + "FLOOR(EXTRACT(EPOCH FROM (LOCALTIMESTAMP(0) - s.hora_entrada)) / 60)::int AS minutos "
                + "FROM asistencias s, alumnos a "
                + "WHERE a.id_alu = s.id_alumno AND s.hora_salida IS NULL ORDER BY s.hora_entrada";
        List<Object[]> filas = new ArrayList<Object[]>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{rs.getString("alumno"), rs.getString("entrada"),
                    Util.hhmm(rs.getLong("minutos"))});
            }
        }
        return filas;
    }

    // consulta de alumnos sale primero los que estan en servicio
    public List<Object[]> consultarHoy(String texto) throws SQLException {

        String sqlHoy = "SELECT a.numero_control, "
                + "to_char(MIN(s.hora_entrada), 'HH24:MI:SS') AS entrada, "
                + "to_char(MAX(s.hora_salida), 'HH24:MI:SS') AS salida, "
                + "SUM((s.hora_salida IS NULL)::int) AS abiertas, "
                + "SUM(FLOOR(EXTRACT(EPOCH FROM (COALESCE(s.hora_salida, LOCALTIMESTAMP(0)) - s.hora_entrada)) / 60)::int) AS minutos "
                + "FROM asistencias s, alumnos a "
                + "WHERE a.id_alu = s.id_alumno AND DATE(s.hora_entrada) = CURRENT_DATE "
                + "GROUP BY a.numero_control";
        Map<String, Object[]> hoy = new HashMap<String, Object[]>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sqlHoy); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String salida = rs.getInt("abiertas") > 0 ? null : rs.getString("salida");
                hoy.put(rs.getString("numero_control"),
                        new Object[]{rs.getString("entrada"), salida, rs.getLong("minutos")});
            }
        }

        List<Object[]> enServicio = new ArrayList<Object[]>();
        List<Object[]> fuera = new ArrayList<Object[]>();
        for (ResumenHoras r : consultarResumenes(texto)) {
            Object[] h = hoy.get(r.getNumeroControl());
            String entrada = (h == null || h[0] == null) ? "" : (String) h[0];
            String salida = (h == null || h[1] == null) ? "" : (String) h[1];
            long minutosHoy = (h == null) ? 0 : (Long) h[2];
            Object[] fila = {r.getNumeroControl(), r.getAlumno(), entrada, salida,
                Util.hhmm(minutosHoy), Util.hhmm(r.getMinutosTotales()), Util.hhmm(r.getMinutosFaltantes()),
                r.getPorcentaje() + "%", r.isActivo() ? "Sí" : "No"};
            if (r.isActivo()) {
                enServicio.add(fila);
            } else {
                fuera.add(fila);
            }
        }
        enServicio.addAll(fuera);
        return enServicio;
    }

    public List<Object[]> alertas() throws SQLException {
        String sql = "SELECT s.id_asistencia, a.numero_control, CONCAT(a.nombre, ' ', a.apellidos) AS alumno, "
                + "to_char(s.hora_entrada, " + FMT + ") AS entrada, s.hora_salida IS NULL AS abierta, "
                + "FLOOR(EXTRACT(EPOCH FROM (COALESCE(s.hora_salida, LOCALTIMESTAMP(0)) - s.hora_entrada)) / 60)::int AS minutos "
                + "FROM asistencias s, alumnos a "
                + "WHERE a.id_alu = s.id_alumno AND ("
                + "(s.cierre = 'AUTOMATICO' AND s.hora_entrada >= (CURRENT_DATE - INTERVAL '60 days')) "
                + "OR (s.hora_salida IS NULL AND FLOOR(EXTRACT(EPOCH FROM (LOCALTIMESTAMP(0) - s.hora_entrada)) / 60)::int > 240)) "
                + "ORDER BY s.hora_entrada DESC";
        List<Object[]> filas = new ArrayList<Object[]>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                boolean abierta = rs.getBoolean("abierta");
                String tiempo = Util.hhmm(rs.getLong("minutos"));
                filas.add(new Object[]{rs.getLong("id_asistencia"),
                    abierta ? "Sesión abierta" : "Cierre automático",
                    rs.getString("numero_control"), rs.getString("alumno"), rs.getString("entrada"),
                    abierta ? "Lleva " + tiempo + " h sin registrar salida"
                    : "Sin salida registrada: se acreditaron " + tiempo + " h"});
            }
        }
        return filas;
    }

    //consulta del avance de alumno 
    private static final String SQL_RESUMEN = "SELECT a.numero_control, "
            + "CONCAT(a.nombre, ' ', a.apellidos) AS alumno, a.horas_requeridas, "
            + "(SELECT COUNT(*) FROM asistencias s WHERE s.id_alumno = a.id_alu AND s.hora_salida IS NULL) AS abiertas, "
            + "(SELECT COALESCE(SUM(FLOOR(EXTRACT(EPOCH FROM (s.hora_salida - s.hora_entrada)) / 60)::int), 0) FROM asistencias s "
            + "  WHERE s.id_alumno = a.id_alu AND s.hora_salida IS NOT NULL) AS minutos_asistencias, "
            + "(SELECT COALESCE(SUM(j.minutos), 0) FROM ajustes_horas j "
            + "  WHERE j.id_alumno = a.id_alu AND j.tipo = 'AUMENTO') AS aumentos, "
            + "(SELECT COALESCE(SUM(j.minutos), 0) FROM ajustes_horas j "
            + "  WHERE j.id_alumno = a.id_alu AND j.tipo = 'DESCUENTO') AS descuentos "
            + "FROM alumnos a ";

    //horas de un alumno o null si no existe
    public ResumenHoras consultarResumen(String numeroControl) throws SQLException {
        try (Connection con = conectar()) {
            return resumen(con, numeroControl);
        }
    }

    //pedir explicacion
    private static ResumenHoras resumen(Connection con, String numeroControl) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_RESUMEN + "WHERE a.numero_control = ?")) {
            ps.setString(1, numeroControl == null ? "" : numeroControl.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerResumen(rs) : null;
            }
        }
    }

    //pedir
    public List<ResumenHoras> consultarResumenes(String texto) throws SQLException {
        List<ResumenHoras> lista = new ArrayList<ResumenHoras>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(SQL_RESUMEN
                + "WHERE a.numero_control ILIKE ? OR CONCAT(a.nombre, ' ', a.apellidos) ILIKE ? "
                + "ORDER BY alumno")) {
            ps.setString(1, patron(texto));
            ps.setString(2, patron(texto));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerResumen(rs));
                }
            }
        }
        return lista;
    }

    private static ResumenHoras leerResumen(ResultSet rs) throws SQLException {
        int horasRequeridas = rs.getInt("horas_requeridas");
        long asistencias = rs.getLong("minutos_asistencias");
        long aumentos = rs.getLong("aumentos");
        long descuentos = rs.getLong("descuentos");
        long total = asistencias + aumentos - descuentos;
        long requeridos = horasRequeridas * 60L;
        long faltan = Math.max(requeridos - total, 0);
        double porcentaje = requeridos > 0 ? Math.round(total * 1000.0 / requeridos) / 10.0 : 0;

        ResumenHoras r = new ResumenHoras();
        r.setNumeroControl(rs.getString("numero_control"));
        r.setAlumno(rs.getString("alumno"));
        r.setActivo(rs.getInt("abiertas") > 0);
        r.setHorasRequeridas(horasRequeridas);
        r.setMinutosAsistencias(asistencias);
        r.setMinutosAumentos(aumentos);
        r.setMinutosDescuentos(descuentos);
        r.setMinutosTotales(total);
        r.setMinutosFaltantes(faltan);
        r.setPorcentaje(Math.min(porcentaje, 100));
        return r;
    }

    public long ajustarHoras(String numeroControl, String tipo, int minutos, String comentario,
            Usuario autor) throws SQLException {
        if (!"AUMENTO".equals(tipo) && !"DESCUENTO".equals(tipo)) {
            throw error("El tipo debe ser AUMENTO o DESCUENTO.");
        }
        if (minutos <= 0) {
            throw error("Los minutos deben ser mayores a cero.");
        }
        if (Util.vacio(comentario)) {
            throw error("El comentario es obligatorio.");
        }
        if (autor == null || autor.getRol() == null) {
            throw error("Solo el administrador o el supervisor pueden ajustar horas.");
        }
        String SQLInsercion = "INSERT INTO ajustes_horas (id_alumno, tipo, minutos, comentario, autor, id_usuario, fecha_hora) "
                + "VALUES (?,?,?,?,?,?,LOCALTIMESTAMP(0))";

        Connection con = null;

        try {

            con = conectar();

            con.setAutoCommit(false);

            int id = bloquearAlumno(con, numeroControl);
            if (id == -1) {
                throw error("El alumno no existe.");
            }
            long total = resumen(con, numeroControl).getMinutosTotales();
            if ("DESCUENTO".equals(tipo) && minutos > total) {
                throw error("El descuento excede las horas acumuladas del alumno.");
            }

            PreparedStatement psInsercion = con.prepareStatement(SQLInsercion);

            psInsercion.setInt(1, id);
            psInsercion.setString(2, tipo);
            psInsercion.setInt(3, minutos);
            psInsercion.setString(4, comentario.trim());
            psInsercion.setString(5, autor.getAutor());
            psInsercion.setInt(6, autor.getId());

            int filasInsercion = psInsercion.executeUpdate();

            con.commit();
            con.setAutoCommit(true);

            System.out.println("Filas afectadas insercion: " + filasInsercion);
            System.out.println("Transaccion exitosa");

            return "AUMENTO".equals(tipo) ? total + minutos : total - minutos;
        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                }
            }

            System.out.println("Se cancelo la operacion");
            System.out.println("Error: " + ex.getMessage());
            throw ex;
        } finally {

            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public List<Object[]> consultarBitacora(String numeroControl, String movimiento) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT to_char(j.fecha_hora, " + FMT + ") AS fecha, j.tipo, a.numero_control, "
                + "CONCAT(a.nombre, ' ', a.apellidos) AS alumno, j.minutos, j.comentario, j.autor "
                + "FROM ajustes_horas j, alumnos a WHERE a.id_alu = j.id_alumno");
        List<String> params = new ArrayList<String>();
        if (numeroControl != null) {
            sql.append(" AND a.numero_control = ?");
            params.add(numeroControl);
        }
        if (movimiento != null) {
            sql.append(" AND j.tipo = ?");
            params.add(movimiento);
        }
        sql.append(" ORDER BY j.fecha_hora DESC LIMIT 500");
        List<Object[]> filas = new ArrayList<Object[]>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tipo = rs.getString("tipo");
                    String detalle = ("AUMENTO".equals(tipo) ? "+" : "-") + Util.hhmm(rs.getLong("minutos"));
                    filas.add(new Object[]{rs.getString("fecha"), tipo, rs.getString("numero_control"),
                        rs.getString("alumno"), detalle, rs.getString("comentario"), rs.getString("autor")});
                }
            }
        }
        return filas;
    }

    public List<Object[]> horasPorMes() throws SQLException {
        String sqlAsistencias = "SELECT to_char(hora_entrada, 'YYYY-MM') AS mes, id_alumno, "
                + "FLOOR(EXTRACT(EPOCH FROM (hora_salida - hora_entrada)) / 60)::int AS minutos "
                + "FROM asistencias WHERE hora_salida IS NOT NULL";
        String sqlAjustes = "SELECT to_char(fecha_hora, 'YYYY-MM') AS mes, id_alumno, "
                + "CASE WHEN tipo = 'AUMENTO' THEN minutos ELSE -minutos END AS minutos FROM ajustes_horas";

        Map<String, Long> minutosPorMes = new TreeMap<String, Long>(java.util.Collections.reverseOrder());
        Map<String, Set<Integer>> alumnosPorMes = new HashMap<String, Set<Integer>>();
        try (Connection con = conectar()) {
            for (String sql : new String[]{sqlAsistencias, sqlAjustes}) {
                try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String mes = rs.getString("mes");
                        minutosPorMes.put(mes, minutosPorMes.getOrDefault(mes, 0L) + rs.getLong("minutos"));
                        alumnosPorMes.computeIfAbsent(mes, k -> new HashSet<Integer>()).add(rs.getInt("id_alumno"));
                    }
                }
            }
        }
        List<Object[]> filas = new ArrayList<Object[]>();
        for (Map.Entry<String, Long> e : minutosPorMes.entrySet()) {
            filas.add(new Object[]{e.getKey(), alumnosPorMes.get(e.getKey()).size(), Util.hhmm(e.getValue())});
        }
        return filas;
    }
}
