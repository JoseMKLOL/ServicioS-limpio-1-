package com.mycompany.servicio;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public final class Calendario {

    private Calendario() {
    }

    public static void vincular(final JTextField campo, final JButton boton, final Runnable alCambiar) {
        campo.setEditable(false);
        campo.setBackground(Color.WHITE);
        campo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        campo.setToolTipText("Haz clic para elegir una fecha");

        boton.setText("");
        boton.setIcon(new IconoCalendario());
        boton.setToolTipText("Elegir fecha");
        boton.setBorder(new CompoundBorder(new LineBorder(Estilo.BORDE, 2), new EmptyBorder(5, 7, 5, 7)));

        final Runnable abrir = () -> elegir(campo, campo.getText(), fecha -> {
            campo.setText(fecha);
            if (alCambiar != null) {
                alCambiar.run();
            }
        });
        boton.addActionListener(e -> abrir.run());
        campo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                abrir.run();
            }
        });
    }

    public static void elegir(Component origen, String actual, Consumer<String> alElegir) {
        Window dueno = SwingUtilities.getWindowAncestor(origen);
        Frame marco = (dueno instanceof Frame) ? (Frame) dueno : null;
        new VentanaCalendario(marco, true).abrir(origen, actual, alElegir);
    }

    private static final class IconoCalendario implements Icon {

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(Estilo.BORDE);
            g.drawRect(x, y + 2, 15, 13);            // cuerpo
            g.fillRect(x, y + 2, 16, 4);             // franja superior
            g.fillRect(x + 3, y, 2, 4);              // argollas
            g.fillRect(x + 11, y, 2, 4);
            for (int fila = 0; fila < 2; fila++) {   // cuadritos de los días
                for (int col = 0; col < 3; col++) {
                    g.fillRect(x + 3 + col * 4, y + 8 + fila * 3, 2, 2);
                }
            }
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }
}
