package com.mycompany.servicio;

public class Vista_alumno extends javax.swing.JFrame {

    public Vista_alumno() {
        initComponents();
        aplicarEstilo();
        conectarEventos();
        setLocationRelativeTo(null);
        iniciar();
    }

    private void aplicarEstilo() {
        getContentPane().setBackground(Estilo.FONDO);
        Estilo.aplicar(getContentPane());

        Estilo.header(pnlHeader, lblHeaderTitulo, btnCerrar);
        Estilo.margen(pnlCuerpo, 24, 24, 24, 24);

        Estilo.gaps(pnlCuerpo, 24, 0);
        Estilo.gaps(pnlIdentContenido, 0, 18);
        Estilo.gaps(pnlIdentCampo, 0, 6);
        Estilo.gaps(pnlIdentResto, 0, 22);
        Estilo.gaps(pnlIdentBotones, 16, 0);
        Estilo.gaps(pnlAvanceContenido, 0, 16);
        Estilo.gaps(pnlAvanceArriba, 0, 16);
        Estilo.gaps(pnlAvanceCab, 0, 4);
        Estilo.gaps(pnlCajas, 20, 0);

        Estilo.tarjeta(tarjetaIdent, lblTituloIdent);
        Estilo.tarjeta(tarjetaAvance, lblTituloAvance);

        Estilo.caja(cajaAcum, lblAcumEt, lblAcum);
        Estilo.caja(cajaFaltan, lblFaltanEt, lblFaltan);
        Estilo.caja(cajaEstado, lblEstadoEt, lblEstado);

        Estilo.campo(txtControl, 18);
        Estilo.botonGrande(btnEntrada, 18, 70);
        Estilo.botonGrande(btnSalida, 18, 70);
        Estilo.etiqueta(lblMensaje, Estilo.PEQUENA, Estilo.TEXTO_SUAVE);

        Estilo.etiqueta(lblNombre, Estilo.GRANDE, Estilo.TEXTO);
        Estilo.etiqueta(lblDatos, new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14), Estilo.TEXTO_SUAVE);
        Estilo.etiqueta(lblProgreso, Estilo.NORMAL, Estilo.TEXTO);

        Estilo.footer(getContentPane(), "Servicio Social · Control de asistencia");
        Estilo.pantallaCompleta(this);
    }

    private final Conexion db = new Conexion();

    private javax.swing.Timer reinicio;

    private void conectarEventos() {
        btnEntrada.addActionListener(e -> registrarEntrada());
        btnSalida.addActionListener(e -> registrarSalida());
        txtControl.addActionListener(e -> consultar());
        btnCerrar.addActionListener(e -> cerrarAplicacion());

        reinicio = new javax.swing.Timer(15000, e -> reiniciar());
        reinicio.setRepeats(false);
    }

    private void iniciar() {
        reiniciar();
    }

    private void cerrarAplicacion() {
        if (Util.confirmar(this, "Cerrar", "¿Cerrar el registro de asistencia?")) {
            reinicio.stop();
            System.exit(0);
        }
    }

    private void programarReinicio() {
        reinicio.restart();
    }

    private void registrarEntrada() {
        String control = txtControl.getText().trim();
        if (control.isEmpty()) {
            mensaje("Escribe tu número de control.", true);
            return;
        }
        try {
            String hora = db.registrarEntrada(control);
            mostrarAvance(control);
            mensaje("ENTRADA registrada a las " + Util.soloHora(hora) + ". ¡Buen servicio!", false);
            programarReinicio();
        } catch (java.sql.SQLException ex) {
            mensaje(Util.textoError(ex), true);
        }
    }

    private void registrarSalida() {
        String control = txtControl.getText().trim();
        if (control.isEmpty()) {
            mensaje("Escribe tu número de control.", true);
            return;
        }
        try {
            RegistroSalida s = db.registrarSalida(control);
            mostrarAvance(control);
            String texto = "SALIDA registrada a las " + Util.soloHora(s == null ? "" : s.getHoraSalida())
                    + ". Tiempo de esta sesión: " + Util.hhmm(s == null ? 0 : s.getMinutos()) + " h.";
            if (s != null && s.esAutomatico()) {
                texto += " Tu sesión pasó de 5 horas: solo se acreditaron 5:00. "
                        + "Pide al supervisor que la corrija.";
            }
            mensaje(texto, s != null && s.esAutomatico());
            programarReinicio();
        } catch (java.sql.SQLException ex) {
            mensaje(Util.textoError(ex), true);
        }
    }

    private void consultar() {
        String control = txtControl.getText().trim();
        if (control.isEmpty()) {
            mensaje("Escribe tu número de control.", true);
            return;
        }
        try {
            if (mostrarAvance(control)) {
                mensaje("Avance consultado. Presiona ENTRADA o SALIDA para registrar.", false);
                programarReinicio();
            }
        } catch (java.sql.SQLException ex) {
            mensaje(Util.textoError(ex), true);
        }
    }

    private boolean mostrarAvance(String control) throws java.sql.SQLException {
        ResumenHoras r = db.consultarResumen(control);
        if (r == null) {
            limpiarAvance();
            mensaje("Número de control no registrado.", true);
            return false;
        }
        lblNombre.setText(r.getAlumno());
        lblDatos.setText("Número de control: " + r.getNumeroControl());
        lblProgreso.setText(r.textoAvance());
        pgbAvance.setValue((int) Math.round(r.getPorcentaje() * 10));
        lblAcum.setText(Util.hhmm(r.getMinutosTotales()));
        lblFaltan.setText(Util.hhmm(r.getMinutosFaltantes()));
        lblEstado.setText(r.isActivo() ? "En servicio" : "Fuera de servicio");
        Util.llenar(tblDias, db.horasPorDia(control));
        return true;
    }

    private void limpiarAvance() {
        lblNombre.setText("Nombre del alumno");
        lblDatos.setText("Número de control");
        lblProgreso.setText("0 h de 340 h (0%)");
        pgbAvance.setValue(0);
        lblAcum.setText("0:00");
        lblFaltan.setText("340:00");
        lblEstado.setText("Fuera de servicio");
        Util.vaciar(tblDias);
    }

    private void mensaje(String texto, boolean problema) {
        lblMensaje.setForeground(problema ? Estilo.ERROR : Estilo.TEXTO);
        lblMensaje.setText("<html>" + texto.replace("&", "&amp;").replace("<", "&lt;")
                .replace("\n", "<br>") + "</html>");
    }

    private void reiniciar() {
        txtControl.setText("");
        limpiarAvance();
        lblMensaje.setForeground(Estilo.TEXTO_SUAVE);
        lblMensaje.setText("Mensaje:");
        txtControl.requestFocusInWindow();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblHeaderTitulo = new javax.swing.JLabel();
        btnCerrar = new javax.swing.JButton();
        pnlCuerpo = new javax.swing.JPanel();
        tarjetaIdent = new javax.swing.JPanel();
        lblTituloIdent = new javax.swing.JLabel();
        pnlIdentContenido = new javax.swing.JPanel();
        pnlIdentCampo = new javax.swing.JPanel();
        lblEtqControl = new javax.swing.JLabel();
        txtControl = new javax.swing.JTextField();
        pnlIdentResto = new javax.swing.JPanel();
        pnlIdentBotones = new javax.swing.JPanel();
        btnEntrada = new javax.swing.JButton();
        btnSalida = new javax.swing.JButton();
        pnlIdentMsg = new javax.swing.JPanel();
        lblMensaje = new javax.swing.JLabel();
        tarjetaAvance = new javax.swing.JPanel();
        lblTituloAvance = new javax.swing.JLabel();
        pnlAvanceContenido = new javax.swing.JPanel();
        pnlAvanceArriba = new javax.swing.JPanel();
        pnlAvanceCab = new javax.swing.JPanel();
        lblNombre = new javax.swing.JLabel();
        lblDatos = new javax.swing.JLabel();
        lblProgreso = new javax.swing.JLabel();
        pgbAvance = new javax.swing.JProgressBar();
        pnlCajas = new javax.swing.JPanel();
        cajaAcum = new javax.swing.JPanel();
        lblAcumEt = new javax.swing.JLabel();
        lblAcum = new javax.swing.JLabel();
        cajaFaltan = new javax.swing.JPanel();
        lblFaltanEt = new javax.swing.JLabel();
        lblFaltan = new javax.swing.JLabel();
        cajaEstado = new javax.swing.JPanel();
        lblEstadoEt = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        spDias = new javax.swing.JScrollPane();
        tblDias = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Servicio Social - Alumno");
        setUndecorated(true);
        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlHeader.setLayout(new java.awt.BorderLayout());
        lblHeaderTitulo.setText("SERVICIO SOCIAL · Registro de asistencia");
        pnlHeader.add(lblHeaderTitulo, java.awt.BorderLayout.WEST);

        btnCerrar.setText("Cerrar");
        pnlHeader.add(btnCerrar, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCuerpo.setLayout(new java.awt.BorderLayout());
        pnlCuerpo.setPreferredSize(new java.awt.Dimension(1100, 520));
        tarjetaIdent.setLayout(new java.awt.BorderLayout());
        tarjetaIdent.setPreferredSize(new java.awt.Dimension(440, 400));
        lblTituloIdent.setText("1. Registra tu asistencia");
        tarjetaIdent.add(lblTituloIdent, java.awt.BorderLayout.NORTH);

        pnlIdentContenido.setLayout(new java.awt.BorderLayout());
        pnlIdentCampo.setLayout(new java.awt.BorderLayout());
        lblEtqControl.setText("Número de control");
        pnlIdentCampo.add(lblEtqControl, java.awt.BorderLayout.NORTH);

        txtControl.setPreferredSize(new java.awt.Dimension(100, 46));
        pnlIdentCampo.add(txtControl, java.awt.BorderLayout.CENTER);

        pnlIdentContenido.add(pnlIdentCampo, java.awt.BorderLayout.NORTH);

        pnlIdentResto.setLayout(new java.awt.BorderLayout());
        pnlIdentBotones.setLayout(new java.awt.GridLayout(1, 2));
        btnEntrada.setText("ENTRADA");
        btnEntrada.setPreferredSize(new java.awt.Dimension(100, 70));
        pnlIdentBotones.add(btnEntrada);

        btnSalida.setText("SALIDA");
        btnSalida.setPreferredSize(new java.awt.Dimension(100, 70));
        pnlIdentBotones.add(btnSalida);

        pnlIdentResto.add(pnlIdentBotones, java.awt.BorderLayout.NORTH);

        pnlIdentMsg.setLayout(new java.awt.BorderLayout());
        lblMensaje.setText("Mensaje:");
        pnlIdentMsg.add(lblMensaje, java.awt.BorderLayout.NORTH);

        pnlIdentResto.add(pnlIdentMsg, java.awt.BorderLayout.CENTER);

        pnlIdentContenido.add(pnlIdentResto, java.awt.BorderLayout.CENTER);

        tarjetaIdent.add(pnlIdentContenido, java.awt.BorderLayout.CENTER);

        pnlCuerpo.add(tarjetaIdent, java.awt.BorderLayout.WEST);

        tarjetaAvance.setLayout(new java.awt.BorderLayout());
        lblTituloAvance.setText("2. Tu avance");
        tarjetaAvance.add(lblTituloAvance, java.awt.BorderLayout.NORTH);

        pnlAvanceContenido.setLayout(new java.awt.BorderLayout());
        pnlAvanceArriba.setLayout(new java.awt.BorderLayout());
        pnlAvanceCab.setLayout(new java.awt.GridLayout(0, 1));
        lblNombre.setText("Nombre del alumno");
        pnlAvanceCab.add(lblNombre);

        lblDatos.setText("Número de control");
        pnlAvanceCab.add(lblDatos);

        lblProgreso.setText("0 h de 340 h (0%)");
        pnlAvanceCab.add(lblProgreso);

        pgbAvance.setMaximum(1000);
        pnlAvanceCab.add(pgbAvance);

        pnlAvanceArriba.add(pnlAvanceCab, java.awt.BorderLayout.NORTH);

        pnlCajas.setLayout(new java.awt.GridLayout(1, 3));
        cajaAcum.setLayout(new java.awt.GridLayout(2, 1));
        lblAcumEt.setText("Horas acumuladas");
        cajaAcum.add(lblAcumEt);

        lblAcum.setText("0:00");
        cajaAcum.add(lblAcum);

        pnlCajas.add(cajaAcum);

        cajaFaltan.setLayout(new java.awt.GridLayout(2, 1));
        lblFaltanEt.setText("Faltan");
        cajaFaltan.add(lblFaltanEt);

        lblFaltan.setText("340:00");
        cajaFaltan.add(lblFaltan);

        pnlCajas.add(cajaFaltan);

        cajaEstado.setLayout(new java.awt.GridLayout(2, 1));
        lblEstadoEt.setText("Estado");
        cajaEstado.add(lblEstadoEt);

        lblEstado.setText("Fuera de servicio");
        cajaEstado.add(lblEstado);

        pnlCajas.add(cajaEstado);

        pnlAvanceArriba.add(pnlCajas, java.awt.BorderLayout.SOUTH);

        pnlAvanceContenido.add(pnlAvanceArriba, java.awt.BorderLayout.NORTH);

        tblDias.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Fecha",
            "Sesiones",
            "Tiempo del día",
            "Acumulado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spDias.setViewportView(tblDias);

        pnlAvanceContenido.add(spDias, java.awt.BorderLayout.CENTER);

        tarjetaAvance.add(pnlAvanceContenido, java.awt.BorderLayout.CENTER);

        pnlCuerpo.add(tarjetaAvance, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEntrada;
    private javax.swing.JButton btnSalida;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JPanel cajaAcum;
    private javax.swing.JPanel cajaEstado;
    private javax.swing.JPanel cajaFaltan;
    private javax.swing.JLabel lblAcum;
    private javax.swing.JLabel lblAcumEt;
    private javax.swing.JLabel lblDatos;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblEstadoEt;
    private javax.swing.JLabel lblEtqControl;
    private javax.swing.JLabel lblFaltan;
    private javax.swing.JLabel lblFaltanEt;
    private javax.swing.JLabel lblHeaderTitulo;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblProgreso;
    private javax.swing.JLabel lblTituloAvance;
    private javax.swing.JLabel lblTituloIdent;
    private javax.swing.JProgressBar pgbAvance;
    private javax.swing.JPanel pnlAvanceArriba;
    private javax.swing.JPanel pnlAvanceCab;
    private javax.swing.JPanel pnlAvanceContenido;
    private javax.swing.JPanel pnlCajas;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlIdentBotones;
    private javax.swing.JPanel pnlIdentCampo;
    private javax.swing.JPanel pnlIdentContenido;
    private javax.swing.JPanel pnlIdentMsg;
    private javax.swing.JPanel pnlIdentResto;
    private javax.swing.JScrollPane spDias;
    private javax.swing.JPanel tarjetaAvance;
    private javax.swing.JPanel tarjetaIdent;
    private javax.swing.JTable tblDias;
    private javax.swing.JTextField txtControl;
    // End of variables declaration//GEN-END:variables
}
