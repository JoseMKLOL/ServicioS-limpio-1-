package com.mycompany.servicio;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Conexion {

    private static final String HOST = "aws-2-us-east-1.pooler.supabase.com";
    private static final String USUARIO = "postgres.viaubthpglljzbjeblfr";
    private static final String CONTRASENA = "ErenYeager24*";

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

    private static int idAlumno(Connection con, String numeroControl) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id_alu FROM alumnos WHERE numero_control = ?")) {
            ps.setString(1, numeroControl == null ? "" : numeroControl.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id_alu") : -1;
            }
        }
    }

    private static boolean tieneSesionAbierta(Connection con, int idAlumno) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM asistencias WHERE id_alumno = ? AND hora_salida IS NULL")) {
            ps.setInt(1, idAlumno);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private static String ahora(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT to_char(LOCALTIMESTAMP(0), " + FMT + ")"); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getString(1);
        }
    }

    public String registrarEntrada(String numeroControl) throws SQLException {

        String SQLInsercion = "INSERT INTO asistencias (id_alumno, hora_entrada) VALUES (?,?::timestamp)";

        Connection con = null;

        try {

            con = conectar();

            con.setAutoCommit(false);

            int id = bloquearAlumno(con, numeroControl);
            if (id == -1) {
                throw error("Número de control no registrado.");
            }
            if (tieneSesionAbierta(con, id)) {
                throw error("Ya tienes una entrada abierta. Registra tu salida primero.");
            }
            String hora = ahora(con);

            PreparedStatement psInsercion = con.prepareStatement(SQLInsercion);

            psInsercion.setInt(1, id);
            psInsercion.setString(2, hora);

            int filasInsercion = psInsercion.executeUpdate();

            con.commit();
            con.setAutoCommit(true);

            System.out.println("Filas afectadas insercion: " + filasInsercion);
            System.out.println("Transaccion exitosa");

            return hora;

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

    public RegistroSalida registrarSalida(String numeroControl) throws SQLException {

        String SQLBusqueda = "SELECT id_asistencia FROM asistencias "
                + "WHERE id_alumno=? AND hora_salida IS NULL FOR UPDATE";

        String SQLActualizacion = "UPDATE asistencias SET hora_salida=LOCALTIMESTAMP(0), cierre='NORMAL' "
                + "WHERE id_asistencia=?";

        String SQLConsulta = "SELECT to_char(hora_salida, " + FMT + ") AS salida, "
                + "FLOOR(EXTRACT(EPOCH FROM (hora_salida - hora_entrada)) / 60)::int AS minutos, cierre "
                + "FROM asistencias WHERE id_asistencia=?";

        Connection con = null;

        try {

            con = conectar();

            con.setAutoCommit(false);

            int id = bloquearAlumno(con, numeroControl);
            if (id == -1) {
                throw error("Número de control no registrado.");
            }

            PreparedStatement psBusqueda = con.prepareStatement(SQLBusqueda);
            PreparedStatement psActualizacion = con.prepareStatement(SQLActualizacion);
            PreparedStatement psConsulta = con.prepareStatement(SQLConsulta);

            psBusqueda.setInt(1, id);
            ResultSet rsBusqueda = psBusqueda.executeQuery();
            int idAsistencia = -1;
            if (rsBusqueda.next()) {
                idAsistencia = rsBusqueda.getInt("id_asistencia");
            }
            if (idAsistencia == -1) {
                throw error("No tienes una entrada abierta (si pasaron 5 horas se cerró sola; "
                        + "pide corrección al supervisor).");
            }

            psActualizacion.setInt(1, idAsistencia);
            int filasActualizacion = psActualizacion.executeUpdate();

            psConsulta.setInt(1, idAsistencia);
            ResultSet rsConsulta = psConsulta.executeQuery();
            RegistroSalida salida = null;
            if (rsConsulta.next()) {
                salida = new RegistroSalida(rsConsulta.getString("salida"), rsConsulta.getInt("minutos"),
                        rsConsulta.getString("cierre"));
            }

            con.commit();
            con.setAutoCommit(true);

            System.out.println("Filas afectadas actualizacion: " + filasActualizacion);
            System.out.println("Transaccion exitosa");

            return salida;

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

    public ResumenHoras consultarResumen(String numeroControl) throws SQLException {
        try (Connection con = conectar()) {
            return resumen(con, numeroControl);
        }
    }

    private static ResumenHoras resumen(Connection con, String numeroControl) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_RESUMEN + "WHERE a.numero_control = ?")) {
            ps.setString(1, numeroControl == null ? "" : numeroControl.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerResumen(rs) : null;
            }
        }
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
        r.setMinutosTotales(total);
        r.setMinutosFaltantes(faltan);
        r.setPorcentaje(Math.min(porcentaje, 100));
        return r;
    }

    public List<Object[]> horasPorDia(String numeroControl) throws SQLException {
        List<Object[]> filas = new ArrayList<Object[]>();
        try (Connection con = conectar()) {
            int id = idAlumno(con, numeroControl);
            if (id == -1) {
                throw error("Número de control no registrado.");
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT to_char(hora_entrada, 'YYYY-MM-DD') AS fecha, COUNT(*) AS sesiones, "
                    + "SUM(FLOOR(EXTRACT(EPOCH FROM (hora_salida - hora_entrada)) / 60)::int) AS minutos "
                    + "FROM asistencias WHERE id_alumno = ? AND hora_salida IS NOT NULL "
                    + "GROUP BY to_char(hora_entrada, 'YYYY-MM-DD') ORDER BY fecha")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    long acumulado = 0;
                    while (rs.next()) {
                        long minutos = rs.getLong("minutos");
                        acumulado += minutos;

                        filas.add(0, new Object[]{rs.getString("fecha"), rs.getInt("sesiones"),
                            Util.hhmm(minutos), Util.hhmm(acumulado)});
                    }
                }
            }
        }
        return filas;
    }

}
