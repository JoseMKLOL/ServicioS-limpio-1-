package com.mycompany.servicio;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.JTableHeader;

public final class Estilo {

    private Estilo() {
    }

    public static final Color PRIMARIO = new Color(0x960322);       // guinda: encabezado, pie, pestaña activa (texto)
    public static final Color NAV = new Color(0x7C7A79);            // gris de la barra de pestañas
    public static final Color FONDO = new Color(0xE1E0E0);          // fondo general
    public static final Color TARJETA = new Color(0xFFFFFF);        // tarjetas y pestaña activa
    public static final Color BORDE_TARJETA = new Color(0xCCCACA);  // borde de tarjetas
    public static final Color BOTON_FONDO = new Color(0xF2EEEE);    // fondo de botones secundarios
    public static final Color ENLACE = new Color(0x337AB7);         // texto de botones y enlaces
    public static final Color TEXTO = new Color(0x333333);          // texto principal
    public static final Color TEXTO_CLARO = new Color(0xFFFFFF);    // texto sobre guinda o gris
    public static final Color SELECCION = new Color(0xF3D6DC);      // guinda muy claro: fila / día seleccionado

    // ---- Nombres anteriores (los usan las vistas y el calendario) ----
    public static final Color GRIS_HEADER = BOTON_FONDO;            // encabezado de tablas
    public static final Color GRIS_PESTANA = SELECCION;             // día marcado del calendario
    public static final Color BORDE = NAV;                          // borde de campos de texto
    public static final Color BORDE_SUAVE = BORDE_TARJETA;
    public static final Color TEXTO_SUAVE = new Color(0x5A5A5A);    // 5.2:1 sobre el fondo, 6.9:1 sobre blanco
    public static final Color ERROR = new Color(180, 0, 0);

    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 16);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("SansSerif", Font.BOLD, 13);
    public static final Font PEQUENA = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font GRANDE = new Font("SansSerif", Font.BOLD, 24);

    // ------------------------------------------------------------------
    // Aplicación automática por tipo de componente
    // ------------------------------------------------------------------
    /**
     * Recorre el árbol y da el estilo base a cada componente según su tipo:
     * paneles transparentes; botones, campos, áreas, combos, tablas, barras y
     * etiquetas con el estilo del diseño. Después se afina con tarjeta(),
     * caja(), header(), etc.
     */
    public static void aplicar(Container raiz) {
        for (Component c : raiz.getComponents()) {
            estilizar(c);
        }
    }

    private static void estilizar(Component c) {
        if (c instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) c;
            sp.setBorder(new LineBorder(BORDE_SUAVE, 1));
            sp.getViewport().setBackground(Color.WHITE);
            sp.setOpaque(false);
            Component vista = sp.getViewport().getView();
            if (vista != null) {
                estilizar(vista);
            }
            return;
        }
        if (c instanceof JTable) {
            tabla((JTable) c);
            return;
        }
        if (c instanceof JComboBox) {
            combo((JComboBox<?>) c);
            return;
        }
        if (c instanceof JButton) {
            boton((JButton) c);
            return;
        }
        if (c instanceof JCheckBox) {
            c.setFont(NORMAL);
            ((JCheckBox) c).setOpaque(false);
            ((JCheckBox) c).setFocusPainted(false);
            return;
        }
        if (c instanceof JToggleButton) {
            return;   // las pestañas se configuran con pestanas()
        }
        if (c instanceof JTextArea) {
            area((JTextArea) c);
            return;
        }
        if (c instanceof JTextField) {
            campo((JTextField) c, 14);
            return;
        }
        if (c instanceof JProgressBar) {
            barra((JProgressBar) c);
            return;
        }
        if (c instanceof JLabel) {
            etiqueta((JLabel) c, NORMAL, TEXTO);
            return;
        }
        if (c instanceof JPanel) {
            ((JPanel) c).setOpaque(false);
        }
        if (c instanceof JTabbedPane) {
            ((JTabbedPane) c).setOpaque(false);
        }
        if (c instanceof Container) {
            for (Component k : ((Container) c).getComponents()) {
                estilizar(k);
            }
        }
    }

    // ------------------------------------------------------------------
    // Componentes sueltos
    // ------------------------------------------------------------------
    public static void etiqueta(JLabel l, Font f, Color color) {
        l.setFont(f);
        l.setForeground(color);
    }

    /**
     * Botón secundario: fondo #F2EEEE, texto azul enlace, sin borde (en
     * negritas para mejor lectura).
     */
    public static void boton(JButton b) {
        b.setFont(NEGRITA);
        b.setBackground(BOTON_FONDO);
        b.setForeground(ENLACE);
        b.setFocusPainted(false);
        b.setBorderPainted(true);
        b.setBorder(new EmptyBorder(6, 12, 6, 12));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    /**
     * Botón principal grande (Entrar, ENTRADA / SALIDA del kiosco): guinda con
     * texto blanco.
     */
    public static void botonGrande(JButton b, int tamanoFuente, int alto) {
        boton(b);
        b.setFont(new Font("SansSerif", Font.BOLD, tamanoFuente));
        b.setBackground(PRIMARIO);
        b.setForeground(TEXTO_CLARO);
        b.setPreferredSize(new Dimension(100, alto));
    }

    public static void campo(JTextField tf, int tamanoFuente) {
        tf.setFont(new Font("SansSerif", Font.PLAIN, tamanoFuente));
        tf.setForeground(TEXTO);
        tf.setBorder(new CompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(8, 10, 8, 10)));
    }

    public static void area(JTextArea a) {
        a.setFont(new Font("SansSerif", Font.PLAIN, 14));
        a.setForeground(TEXTO);
        a.setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    public static void combo(JComboBox<?> c) {
        c.setFont(NORMAL);
        c.setBackground(Color.WHITE);
        c.setForeground(TEXTO);
    }

    public static void barra(JProgressBar pb) {
        pb.setForeground(PRIMARIO);
        pb.setBackground(Color.WHITE);
        pb.setBorder(new LineBorder(BORDE_TARJETA, 1, true));
        pb.setBorderPainted(true);
        pb.setStringPainted(false);
        pb.setPreferredSize(new Dimension(100, 22));
    }

    public static void tabla(JTable t) {
        t.setFont(NORMAL);
        t.setForeground(TEXTO);
        t.setRowHeight(30);
        t.setGridColor(BORDE_TARJETA);
        t.setShowGrid(true);
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(SELECCION);
        t.setSelectionForeground(TEXTO);
        JTableHeader h = t.getTableHeader();
        h.setFont(NEGRITA);
        h.setBackground(GRIS_HEADER);
        h.setForeground(TEXTO);
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 32));
    }

    // ------------------------------------------------------------------
    // Contenedores
    // ------------------------------------------------------------------
    /**
     * Encabezado guinda con texto blanco (padding 20). El componente derecho
     * puede ser etiqueta o botón.
     */
    public static void header(JPanel p, JLabel izquierda, JComponent derecha) {
        p.setOpaque(true);
        p.setBackground(PRIMARIO);
        p.setBorder(new EmptyBorder(20, 24, 20, 24));
        izquierda.setFont(new Font("SansSerif", Font.BOLD, 18));
        izquierda.setForeground(TEXTO_CLARO);
        if (derecha instanceof JLabel) {
            etiqueta((JLabel) derecha, NORMAL, TEXTO_CLARO);
        } else if (derecha instanceof JButton) {
            boton((JButton) derecha);   // botón secundario claro sobre el guinda
        }
    }

    /**
     * Pie guinda con texto blanco, centrado y pequeño, pegado al final de la
     * ventana.
     */
    public static void footer(Container contenido, String texto) {
        JLabel pie = new JLabel(texto, SwingConstants.CENTER);
        pie.setOpaque(true);
        pie.setBackground(PRIMARIO);
        pie.setForeground(TEXTO_CLARO);
        pie.setFont(PEQUENA);
        pie.setBorder(new EmptyBorder(8, 12, 8, 12));
        contenido.add(pie, BorderLayout.SOUTH);
        // La ventana ya se empaquetó en initComponents() con los tamaños de antes del estilo:
        // se vuelve a empaquetar para que quepan el pie, los nuevos márgenes y los botones grandes.
        java.awt.Window w = SwingUtilities.getWindowAncestor(contenido);
        if (w != null) {
            w.pack();
        }
    }

    public static void pantallaCompleta(javax.swing.JFrame f) {
        java.awt.GraphicsConfiguration gc = f.getGraphicsConfiguration();
        java.awt.Rectangle pantalla = (gc != null) ? gc.getBounds()
                : new java.awt.Rectangle(java.awt.Toolkit.getDefaultToolkit().getScreenSize());
        f.setResizable(false);
        f.setBounds(pantalla);
    }

    /**
     * Tarjeta blanca con borde #CCCACA redondeado, padding 20 y título en
     * guinda.
     */
    public static void tarjeta(JPanel p, JLabel titulo) {
        p.setOpaque(true);
        p.setBackground(TARJETA);
        p.setBorder(new CompoundBorder(new LineBorder(BORDE_TARJETA, 1, true), new EmptyBorder(20, 20, 20, 20)));
        titulo.setFont(TITULO);
        titulo.setForeground(PRIMARIO);
        gaps(p, 0, 12);
    }

    /**
     * Cajita con etiqueta arriba y valor en negritas (Horas válidas,
     * Faltan...).
     */
    public static void caja(JPanel p, JLabel etiqueta, JLabel valor) {
        p.setOpaque(true);
        p.setBackground(BOTON_FONDO);
        p.setBorder(new CompoundBorder(new LineBorder(BORDE_TARJETA, 1, true), new EmptyBorder(8, 12, 8, 12)));
        etiqueta(etiqueta, NORMAL, TEXTO);
        etiqueta(valor, NEGRITA, TEXTO);
    }

    /**
     * Relleno interior (arriba, izquierda, abajo, derecha).
     */
    public static void margen(JComponent c, int arriba, int izquierda, int abajo, int derecha) {
        c.setBorder(new EmptyBorder(arriba, izquierda, abajo, derecha));
    }

    /**
     * Separación entre los hijos (funciona con Border, Grid y Flow).
     */
    public static void gaps(Container p, int horizontal, int vertical) {
        java.awt.LayoutManager lm = p.getLayout();
        if (lm instanceof BorderLayout) {
            ((BorderLayout) lm).setHgap(horizontal);
            ((BorderLayout) lm).setVgap(vertical);
        } else if (lm instanceof GridLayout) {
            ((GridLayout) lm).setHgap(horizontal);
            ((GridLayout) lm).setVgap(vertical);
        } else if (lm instanceof FlowLayout) {
            ((FlowLayout) lm).setHgap(horizontal);
            ((FlowLayout) lm).setVgap(vertical);
        }
    }

    // ------------------------------------------------------------------
    // Pestañas tipo botón sobre una barra gris (la activa en blanco con texto guinda)
    // ------------------------------------------------------------------
    public static void pestanas(final JTabbedPane contenido, final JToggleButton... botones) {
        // La barra de navegación es el panel que contiene los botones.
        Container barra = botones[0].getParent();
        if (barra instanceof JPanel) {
            JPanel nav = (JPanel) barra;
            nav.setOpaque(true);
            nav.setBackground(NAV);
            nav.setBorder(new EmptyBorder(6, 10, 6, 10));
            if (nav.getLayout() instanceof FlowLayout) {
                ((FlowLayout) nav.getLayout()).setAlignment(FlowLayout.RIGHT);
            }
        }
        ButtonGroup grupo = new ButtonGroup();
        for (int i = 0; i < botones.length; i++) {
            final int indice = i;
            final JToggleButton b = botones[i];
            // Metal pinta el botón seleccionado con su propio color; lo forzamos a blanco.
            b.setUI(new javax.swing.plaf.metal.MetalToggleButtonUI() {
                @Override
                protected Color getSelectColor() {
                    return TARJETA;
                }
            });
            b.setFocusPainted(false);
            b.setBorder(new EmptyBorder(8, 18, 8, 18));
            b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            b.addActionListener(e -> {
                contenido.setSelectedIndex(indice);
                marcar(botones, indice);
            });
            grupo.add(b);
        }
        int activa = Math.max(0, contenido.getSelectedIndex());
        botones[activa].setSelected(true);
        marcar(botones, activa);
        ocultarLenguetas(contenido);
    }

    private static void marcar(JToggleButton[] botones, int activa) {
        for (int i = 0; i < botones.length; i++) {
            boolean on = (i == activa);
            botones[i].setFont(new Font("SansSerif", Font.BOLD, 14));   // negritas: legible sobre el gris
            botones[i].setBackground(on ? TARJETA : NAV);
            botones[i].setForeground(on ? PRIMARIO : TEXTO_CLARO);
        }
    }

    /**
     * Oculta la tira de lengüetas del JTabbedPane (la reemplazan los botones).
     */
    private static void ocultarLenguetas(JTabbedPane tabs) {
        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected int calculateTabAreaHeight(int tabPlacement, int horizRunCount, int maxTabHeight) {
                return 0;
            }

            @Override
            protected Insets getContentBorderInsets(int tabPlacement) {
                return new Insets(0, 0, 0, 0);
            }

            @Override
            protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            }
        });
        tabs.setBorder(null);
        tabs.setOpaque(false);
    }
}
