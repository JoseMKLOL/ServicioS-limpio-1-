package com.mycompany.servicio;

public class VentanaCalendario extends javax.swing.JDialog {

    public VentanaCalendario(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        aplicarEstilo();
        conectarEventos();
    }

    private static final java.util.Locale ES = java.util.Locale.forLanguageTag("es-MX");

    private java.time.LocalDate seleccionada;
    private java.time.YearMonth mes;
    private java.util.function.Consumer<String> alElegir;
    private javax.swing.JButton[] celdas;
    private int huecos;

    private void aplicarEstilo() {
        getContentPane().setBackground(java.awt.Color.WHITE);
        ((javax.swing.JComponent) getContentPane()).setBorder(new javax.swing.border.CompoundBorder(
                new javax.swing.border.LineBorder(Estilo.BORDE, 2), new javax.swing.border.EmptyBorder(10, 10, 10, 10)));
        Estilo.aplicar(getContentPane());

        Estilo.gaps(getContentPane(), 0, 8);
        Estilo.gaps(pnlNav, 4, 0);
        Estilo.gaps(pnlNavIzq, 3, 0);
        Estilo.gaps(pnlNavDer, 3, 0);
        Estilo.gaps(pnlDias, 3, 3);
        Estilo.gaps(pnlPie, 6, 0);

        Estilo.etiqueta(lblMes, Estilo.TITULO, Estilo.TEXTO);
        lblMes.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        javax.swing.JLabel[] encabezados = {lblDia1, lblDia2, lblDia3, lblDia4, lblDia5, lblDia6, lblDia7};
        for (javax.swing.JLabel l : encabezados) {
            Estilo.etiqueta(l, Estilo.NEGRITA, Estilo.TEXTO_SUAVE);
            l.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        }
        javax.swing.JButton[] navegacion = {btnAnioAnt, btnMesAnt, btnMesSig, btnAnioSig};
        for (javax.swing.JButton b : navegacion) {
            b.setFont(Estilo.NEGRITA);
            b.setBorder(new javax.swing.border.CompoundBorder(new javax.swing.border.LineBorder(Estilo.BORDE, 2),
                    new javax.swing.border.EmptyBorder(4, 6, 4, 6)));
        }
    }

    private void conectarEventos() {
        celdas = new javax.swing.JButton[]{btnD1, btnD2, btnD3, btnD4, btnD5, btnD6, btnD7, btnD8, btnD9,
            btnD10, btnD11, btnD12, btnD13, btnD14, btnD15, btnD16, btnD17, btnD18, btnD19, btnD20, btnD21,
            btnD22, btnD23, btnD24, btnD25, btnD26, btnD27, btnD28, btnD29, btnD30, btnD31, btnD32, btnD33,
            btnD34, btnD35, btnD36, btnD37, btnD38, btnD39, btnD40, btnD41, btnD42};
        for (int i = 0; i < celdas.length; i++) {
            final int indice = i;
            celdas[i].setFocusPainted(false);
            celdas[i].setMargin(new java.awt.Insets(2, 2, 2, 2));
            celdas[i].addActionListener(e -> elegirCelda(indice));
        }
        btnAnioAnt.addActionListener(e -> cambiarMes(-12));
        btnMesAnt.addActionListener(e -> cambiarMes(-1));
        btnMesSig.addActionListener(e -> cambiarMes(1));
        btnAnioSig.addActionListener(e -> cambiarMes(12));
        btnHoy.addActionListener(e -> terminar(java.time.LocalDate.now().toString()));
        btnQuitar.addActionListener(e -> terminar(""));
        btnCerrar.addActionListener(e -> terminar(null));
        getRootPane().registerKeyboardAction(e -> terminar(null), javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public void abrir(java.awt.Component origen, String actual, java.util.function.Consumer<String> alElegir) {
        cargar(actual, alElegir);
        pack();
        java.awt.Point p = origen.getLocationOnScreen();
        p.y += origen.getHeight() + 2;
        java.awt.Rectangle pantalla = getGraphicsConfiguration().getBounds();
        p.x = Math.max(pantalla.x, Math.min(p.x, pantalla.x + pantalla.width - getWidth()));
        if (p.y + getHeight() > pantalla.y + pantalla.height) {
            p.y = origen.getLocationOnScreen().y - getHeight() - 2;
        }
        setLocation(p);
        setVisible(true);
    }

    private void cargar(String actual, java.util.function.Consumer<String> alElegir) {
        this.alElegir = alElegir;
        try {
            seleccionada = (actual == null || actual.trim().isEmpty()) ? null : java.time.LocalDate.parse(actual.trim());
        } catch (java.time.format.DateTimeParseException ex) {
            seleccionada = null;
        }
        mes = java.time.YearMonth.from(seleccionada != null ? seleccionada : java.time.LocalDate.now());
        dibujar();
    }

    private void cambiarMes(int meses) {
        mes = mes.plusMonths(meses);
        dibujar();
    }

    private void elegirCelda(int indice) {
        terminar(mes.atDay(indice - huecos + 1).toString());
    }

    private void terminar(String fecha) {
        dispose();
        if (fecha != null && alElegir != null) {
            alElegir.accept(fecha);
        }
    }

    private void dibujar() {
        huecos = mes.atDay(1).getDayOfWeek().getValue() - 1;
        int dias = mes.lengthOfMonth();
        java.time.LocalDate hoy = java.time.LocalDate.now();
        for (int i = 0; i < celdas.length; i++) {
            int dia = i - huecos + 1;
            javax.swing.JButton b = celdas[i];
            if (dia < 1 || dia > dias) {
                b.setText("");
                b.setVisible(false);
                continue;
            }
            java.time.LocalDate fecha = mes.atDay(dia);
            boolean marcada = fecha.equals(seleccionada);
            boolean esHoy = fecha.equals(hoy);
            b.setVisible(true);
            b.setText(String.valueOf(dia));
            b.setFont(marcada || esHoy ? Estilo.NEGRITA : Estilo.NORMAL);
            b.setBackground(marcada ? Estilo.GRIS_PESTANA : java.awt.Color.WHITE);
            b.setBorder(new javax.swing.border.LineBorder(esHoy ? Estilo.BORDE : Estilo.BORDE_SUAVE, esHoy ? 2 : 1));
        }
        String nombre = mes.getMonth().getDisplayName(java.time.format.TextStyle.FULL, ES);
        lblMes.setText(nombre.substring(0, 1).toUpperCase(ES) + nombre.substring(1) + " " + mes.getYear());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlNav = new javax.swing.JPanel();
        pnlNavIzq = new javax.swing.JPanel();
        btnAnioAnt = new javax.swing.JButton();
        btnMesAnt = new javax.swing.JButton();
        lblMes = new javax.swing.JLabel();
        pnlNavDer = new javax.swing.JPanel();
        btnMesSig = new javax.swing.JButton();
        btnAnioSig = new javax.swing.JButton();
        pnlDias = new javax.swing.JPanel();
        lblDia1 = new javax.swing.JLabel();
        lblDia2 = new javax.swing.JLabel();
        lblDia3 = new javax.swing.JLabel();
        lblDia4 = new javax.swing.JLabel();
        lblDia5 = new javax.swing.JLabel();
        lblDia6 = new javax.swing.JLabel();
        lblDia7 = new javax.swing.JLabel();
        btnD1 = new javax.swing.JButton();
        btnD2 = new javax.swing.JButton();
        btnD3 = new javax.swing.JButton();
        btnD4 = new javax.swing.JButton();
        btnD5 = new javax.swing.JButton();
        btnD6 = new javax.swing.JButton();
        btnD7 = new javax.swing.JButton();
        btnD8 = new javax.swing.JButton();
        btnD9 = new javax.swing.JButton();
        btnD10 = new javax.swing.JButton();
        btnD11 = new javax.swing.JButton();
        btnD12 = new javax.swing.JButton();
        btnD13 = new javax.swing.JButton();
        btnD14 = new javax.swing.JButton();
        btnD15 = new javax.swing.JButton();
        btnD16 = new javax.swing.JButton();
        btnD17 = new javax.swing.JButton();
        btnD18 = new javax.swing.JButton();
        btnD19 = new javax.swing.JButton();
        btnD20 = new javax.swing.JButton();
        btnD21 = new javax.swing.JButton();
        btnD22 = new javax.swing.JButton();
        btnD23 = new javax.swing.JButton();
        btnD24 = new javax.swing.JButton();
        btnD25 = new javax.swing.JButton();
        btnD26 = new javax.swing.JButton();
        btnD27 = new javax.swing.JButton();
        btnD28 = new javax.swing.JButton();
        btnD29 = new javax.swing.JButton();
        btnD30 = new javax.swing.JButton();
        btnD31 = new javax.swing.JButton();
        btnD32 = new javax.swing.JButton();
        btnD33 = new javax.swing.JButton();
        btnD34 = new javax.swing.JButton();
        btnD35 = new javax.swing.JButton();
        btnD36 = new javax.swing.JButton();
        btnD37 = new javax.swing.JButton();
        btnD38 = new javax.swing.JButton();
        btnD39 = new javax.swing.JButton();
        btnD40 = new javax.swing.JButton();
        btnD41 = new javax.swing.JButton();
        btnD42 = new javax.swing.JButton();
        pnlPie = new javax.swing.JPanel();
        btnHoy = new javax.swing.JButton();
        btnQuitar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setTitle("Calendario");
        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlNav.setLayout(new java.awt.BorderLayout());
        pnlNavIzq.setLayout(new java.awt.GridLayout(1, 2));
        btnAnioAnt.setText("«");
        pnlNavIzq.add(btnAnioAnt);

        btnMesAnt.setText("‹");
        pnlNavIzq.add(btnMesAnt);

        pnlNav.add(pnlNavIzq, java.awt.BorderLayout.WEST);

        lblMes.setText("Noviembre 2026");
        pnlNav.add(lblMes, java.awt.BorderLayout.CENTER);

        pnlNavDer.setLayout(new java.awt.GridLayout(1, 2));
        btnMesSig.setText("›");
        pnlNavDer.add(btnMesSig);

        btnAnioSig.setText("»");
        pnlNavDer.add(btnAnioSig);

        pnlNav.add(pnlNavDer, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlNav, java.awt.BorderLayout.NORTH);

        pnlDias.setLayout(new java.awt.GridLayout(0, 7));
        pnlDias.setPreferredSize(new java.awt.Dimension(290, 230));
        lblDia1.setText("L");
        pnlDias.add(lblDia1);

        lblDia2.setText("M");
        pnlDias.add(lblDia2);

        lblDia3.setText("M");
        pnlDias.add(lblDia3);

        lblDia4.setText("J");
        pnlDias.add(lblDia4);

        lblDia5.setText("V");
        pnlDias.add(lblDia5);

        lblDia6.setText("S");
        pnlDias.add(lblDia6);

        lblDia7.setText("D");
        pnlDias.add(lblDia7);

        btnD1.setText("1");
        pnlDias.add(btnD1);

        btnD2.setText("2");
        pnlDias.add(btnD2);

        btnD3.setText("3");
        pnlDias.add(btnD3);

        btnD4.setText("4");
        pnlDias.add(btnD4);

        btnD5.setText("5");
        pnlDias.add(btnD5);

        btnD6.setText("6");
        pnlDias.add(btnD6);

        btnD7.setText("7");
        pnlDias.add(btnD7);

        btnD8.setText("8");
        pnlDias.add(btnD8);

        btnD9.setText("9");
        pnlDias.add(btnD9);

        btnD10.setText("10");
        pnlDias.add(btnD10);

        btnD11.setText("11");
        pnlDias.add(btnD11);

        btnD12.setText("12");
        pnlDias.add(btnD12);

        btnD13.setText("13");
        pnlDias.add(btnD13);

        btnD14.setText("14");
        pnlDias.add(btnD14);

        btnD15.setText("15");
        pnlDias.add(btnD15);

        btnD16.setText("16");
        pnlDias.add(btnD16);

        btnD17.setText("17");
        pnlDias.add(btnD17);

        btnD18.setText("18");
        pnlDias.add(btnD18);

        btnD19.setText("19");
        pnlDias.add(btnD19);

        btnD20.setText("20");
        pnlDias.add(btnD20);

        btnD21.setText("21");
        pnlDias.add(btnD21);

        btnD22.setText("22");
        pnlDias.add(btnD22);

        btnD23.setText("23");
        pnlDias.add(btnD23);

        btnD24.setText("24");
        pnlDias.add(btnD24);

        btnD25.setText("25");
        pnlDias.add(btnD25);

        btnD26.setText("26");
        pnlDias.add(btnD26);

        btnD27.setText("27");
        pnlDias.add(btnD27);

        btnD28.setText("28");
        pnlDias.add(btnD28);

        btnD29.setText("29");
        pnlDias.add(btnD29);

        btnD30.setText("30");
        pnlDias.add(btnD30);

        btnD31.setText("31");
        pnlDias.add(btnD31);

        btnD32.setText("32");
        pnlDias.add(btnD32);

        btnD33.setText("33");
        pnlDias.add(btnD33);

        btnD34.setText("34");
        pnlDias.add(btnD34);

        btnD35.setText("35");
        pnlDias.add(btnD35);

        btnD36.setText("36");
        pnlDias.add(btnD36);

        btnD37.setText("37");
        pnlDias.add(btnD37);

        btnD38.setText("38");
        pnlDias.add(btnD38);

        btnD39.setText("39");
        pnlDias.add(btnD39);

        btnD40.setText("40");
        pnlDias.add(btnD40);

        btnD41.setText("41");
        pnlDias.add(btnD41);

        btnD42.setText("42");
        pnlDias.add(btnD42);

        getContentPane().add(pnlDias, java.awt.BorderLayout.CENTER);

        pnlPie.setLayout(new java.awt.GridLayout(1, 3));
        btnHoy.setText("Hoy");
        pnlPie.add(btnHoy);

        btnQuitar.setText("Quitar fecha");
        pnlPie.add(btnQuitar);

        btnCerrar.setText("Cerrar");
        pnlPie.add(btnCerrar);

        getContentPane().add(pnlPie, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnioAnt;
    private javax.swing.JButton btnAnioSig;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnD1;
    private javax.swing.JButton btnD10;
    private javax.swing.JButton btnD11;
    private javax.swing.JButton btnD12;
    private javax.swing.JButton btnD13;
    private javax.swing.JButton btnD14;
    private javax.swing.JButton btnD15;
    private javax.swing.JButton btnD16;
    private javax.swing.JButton btnD17;
    private javax.swing.JButton btnD18;
    private javax.swing.JButton btnD19;
    private javax.swing.JButton btnD2;
    private javax.swing.JButton btnD20;
    private javax.swing.JButton btnD21;
    private javax.swing.JButton btnD22;
    private javax.swing.JButton btnD23;
    private javax.swing.JButton btnD24;
    private javax.swing.JButton btnD25;
    private javax.swing.JButton btnD26;
    private javax.swing.JButton btnD27;
    private javax.swing.JButton btnD28;
    private javax.swing.JButton btnD29;
    private javax.swing.JButton btnD3;
    private javax.swing.JButton btnD30;
    private javax.swing.JButton btnD31;
    private javax.swing.JButton btnD32;
    private javax.swing.JButton btnD33;
    private javax.swing.JButton btnD34;
    private javax.swing.JButton btnD35;
    private javax.swing.JButton btnD36;
    private javax.swing.JButton btnD37;
    private javax.swing.JButton btnD38;
    private javax.swing.JButton btnD39;
    private javax.swing.JButton btnD4;
    private javax.swing.JButton btnD40;
    private javax.swing.JButton btnD41;
    private javax.swing.JButton btnD42;
    private javax.swing.JButton btnD5;
    private javax.swing.JButton btnD6;
    private javax.swing.JButton btnD7;
    private javax.swing.JButton btnD8;
    private javax.swing.JButton btnD9;
    private javax.swing.JButton btnHoy;
    private javax.swing.JButton btnMesAnt;
    private javax.swing.JButton btnMesSig;
    private javax.swing.JButton btnQuitar;
    private javax.swing.JLabel lblDia1;
    private javax.swing.JLabel lblDia2;
    private javax.swing.JLabel lblDia3;
    private javax.swing.JLabel lblDia4;
    private javax.swing.JLabel lblDia5;
    private javax.swing.JLabel lblDia6;
    private javax.swing.JLabel lblDia7;
    private javax.swing.JLabel lblMes;
    private javax.swing.JPanel pnlDias;
    private javax.swing.JPanel pnlNav;
    private javax.swing.JPanel pnlNavDer;
    private javax.swing.JPanel pnlNavIzq;
    private javax.swing.JPanel pnlPie;
    // End of variables declaration//GEN-END:variables
}
