package com.mycompany.servicio;

import java.awt.Component;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public final class Util {

    private Util() {
    }

    public static String hhmm(long minutos) {
        long m = Math.abs(minutos);
        return (minutos < 0 ? "-" : "") + (m / 60) + ":" + String.format("%02d", m % 60);
    }

    public static String soloHora(String fechaHora) {
        if (fechaHora == null) {
            return "";
        }
        return fechaHora.length() >= 19 ? fechaHora.substring(11, 19) : fechaHora;
    }

    public static String textoError(Throwable ex) {
        if (ex instanceof SQLException) {
            SQLException s = (SQLException) ex;
            if ("45000".equals(s.getSQLState())) {
                return s.getMessage();
            }
            return "No se pudo completar la operación con la base de datos:\n" + s.getMessage()
                    + "\n\nRevisa tu conexión a internet, que se haya ejecutado supabase_schema.sql en Supabase\n"
                    + "y que el host, el usuario y la contraseña de Conexion.java sean los del Session pooler de Supabase.";
        }
        return String.valueOf(ex.getMessage());
    }

    public static boolean confirmar(Component padre, String titulo, String texto) {
        Object[] opciones = {"Aceptar", "Cancelar"};
        int r = JOptionPane.showOptionDialog(padre, texto, titulo, JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE, null, opciones, opciones[1]);
        return r == 0;
    }

    public static void llenar(JTable tabla, List<Object[]> filas) {
        DefaultTableModel m = (DefaultTableModel) tabla.getModel();
        m.setRowCount(0);
        for (Object[] f : filas) {
            m.addRow(f);
        }
    }

    public static void vaciar(JTable tabla) {
        ((DefaultTableModel) tabla.getModel()).setRowCount(0);
    }
}
