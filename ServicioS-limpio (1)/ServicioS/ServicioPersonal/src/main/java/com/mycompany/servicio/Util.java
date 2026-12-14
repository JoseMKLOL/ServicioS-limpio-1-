package com.mycompany.servicio;

import java.awt.Component;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

    public static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static int minutos(String horas, String minutos) {
        int h = entero(horas, "Las horas");
        int m = entero(minutos, "Los minutos");
        if (m > 59) {
            throw new IllegalArgumentException("Los minutos deben estar entre 0 y 59.");
        }
        if (h > 10000) {
            throw new IllegalArgumentException("Las horas capturadas son demasiadas.");
        }
        int total = h * 60 + m;
        if (total <= 0) {
            throw new IllegalArgumentException("Captura un tiempo mayor a cero.");
        }
        return total;
    }

    private static int entero(String texto, String nombre) {
        if (vacio(texto)) {
            return 0;
        }
        try {
            int v = Integer.parseInt(texto.trim());
            if (v < 0) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " deben ser un número entero positivo.");
        }
    }

    public static String fecha(String texto) {
        if (vacio(texto)) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim()).toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida: \"" + texto.trim() + "\". Usa AAAA-MM-DD.");
        }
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

    public static void error(Component padre, Throwable ex) {
        JOptionPane.showMessageDialog(padre, textoError(ex), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void aviso(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Listo", JOptionPane.INFORMATION_MESSAGE);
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

    public static void seleccionarPorId(JTable tabla, long id) {
        for (int i = 0; i < tabla.getRowCount(); i++) {
            Object v = tabla.getValueAt(i, 0);
            if (v instanceof Number && ((Number) v).longValue() == id) {
                tabla.setRowSelectionInterval(i, i);
                tabla.scrollRectToVisible(tabla.getCellRect(i, 0, true));
                return;
            }
        }
    }
}
