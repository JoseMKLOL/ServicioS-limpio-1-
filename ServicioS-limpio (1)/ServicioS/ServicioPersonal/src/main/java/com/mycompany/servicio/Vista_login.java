package com.mycompany.servicio;

public class Vista_login extends javax.swing.JFrame {

    public Vista_login() {
        initComponents();
        aplicarEstilo();
        conectarEventos();
        setLocationRelativeTo(null);
        iniciar();
    }

    private void aplicarEstilo() {
        getContentPane().setBackground(Estilo.FONDO);
        Estilo.aplicar(getContentPane());

        Estilo.header(pnlHeader, lblHeaderTitulo, btnCerrarApp);
        Estilo.margen(pnlCuerpo, 24, 24, 24, 24);

        Estilo.gaps(pnlLoginContenido, 0, 14);
        Estilo.gaps(pnlLoginCampos, 0, 10);
        Estilo.gaps(grpUsuario, 0, 6);
        Estilo.gaps(grpContrasenia, 0, 6);
        Estilo.gaps(pnlLoginMsg, 0, 12);

        Estilo.tarjeta(tarjetaLogin, lblTituloLogin);

        Estilo.campo(txtUsuario, 16);
        Estilo.campo(txtContrasenia, 16);
        Estilo.botonGrande(btnEntrar, 16, 44);
        Estilo.etiqueta(lblMensaje, Estilo.PEQUENA, Estilo.TEXTO_SUAVE);
        Estilo.etiqueta(lblAyuda, Estilo.PEQUENA, Estilo.TEXTO_SUAVE);

        Estilo.footer(getContentPane(), "Servicio Social · Control de asistencia");
    }

    private final Conexion db = new Conexion();

    private void conectarEventos() {
        btnEntrar.addActionListener(e -> entrar());
        btnCerrarApp.addActionListener(e -> cerrarAplicacion());
        txtUsuario.addActionListener(e -> txtContrasenia.requestFocusInWindow());
        txtContrasenia.addActionListener(e -> entrar());
        getRootPane().setDefaultButton(btnEntrar);
    }

    private void iniciar() {
        mensaje(" ", false);
        txtUsuario.requestFocusInWindow();
    }

    private void cerrarAplicacion() {
        System.exit(0);
    }

    private void entrar() {
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasenia.getPassword());
        if (usuario.isEmpty() || contrasena.isEmpty()) {
            mensaje("Escribe tu usuario y tu contraseña.", true);
            return;
        }
        Usuario u;
        try {
            u = db.iniciarSesion(usuario, contrasena);
        } catch (java.sql.SQLException ex) {
            mensaje(Util.textoError(ex), true);
            return;
        }
        if (u == null || u.getRol() == null) {
            mensaje(u == null ? "Usuario o contraseña incorrectos."
                    : "Tu rol (" + u.getNombreRol() + ") no tiene una ventana asignada.", true);
            txtContrasenia.setText("");
            txtContrasenia.requestFocusInWindow();
            return;
        }
        Acceso.iniciar(u);
        abrir(u.getRol());
    }

    private void abrir(Rol rol) {
        dispose();
        if (rol == Rol.ADMIN) {
            new Vista_administrador().setVisible(true);
        } else {
            new Vista_supervisor().setVisible(true);
        }
    }

    private void mensaje(String texto, boolean problema) {
        lblMensaje.setForeground(problema ? Estilo.ERROR : Estilo.TEXTO_SUAVE);
        lblMensaje.setText("<html>" + texto.replace("&", "&amp;").replace("<", "&lt;")
                .replace("\n", "<br>") + "</html>");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblHeaderTitulo = new javax.swing.JLabel();
        btnCerrarApp = new javax.swing.JButton();
        pnlCuerpo = new javax.swing.JPanel();
        tarjetaLogin = new javax.swing.JPanel();
        lblTituloLogin = new javax.swing.JLabel();
        pnlLoginContenido = new javax.swing.JPanel();
        pnlLoginCampos = new javax.swing.JPanel();
        grpUsuario = new javax.swing.JPanel();
        lblEtqUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        grpContrasenia = new javax.swing.JPanel();
        lblEtqContrasenia = new javax.swing.JLabel();
        txtContrasenia = new javax.swing.JPasswordField();
        pnlLoginMsg = new javax.swing.JPanel();
        btnEntrar = new javax.swing.JButton();
        lblMensaje = new javax.swing.JLabel();
        lblAyuda = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Servicio Social - Inicio de sesión");
        setUndecorated(true);

        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblHeaderTitulo.setText("SERVICIO SOCIAL");
        pnlHeader.add(lblHeaderTitulo, java.awt.BorderLayout.WEST);

        btnCerrarApp.setText("Cerrar");
        pnlHeader.add(btnCerrarApp, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCuerpo.setPreferredSize(new java.awt.Dimension(460, 360));
        pnlCuerpo.setLayout(new java.awt.BorderLayout());

        tarjetaLogin.setLayout(new java.awt.BorderLayout());

        lblTituloLogin.setText("Administrador / Supervisor");
        tarjetaLogin.add(lblTituloLogin, java.awt.BorderLayout.NORTH);

        pnlLoginContenido.setLayout(new java.awt.BorderLayout());

        pnlLoginCampos.setLayout(new java.awt.GridLayout(0, 1));

        grpUsuario.setLayout(new java.awt.BorderLayout());

        lblEtqUsuario.setText("Usuario");
        grpUsuario.add(lblEtqUsuario, java.awt.BorderLayout.NORTH);
        grpUsuario.add(txtUsuario, java.awt.BorderLayout.CENTER);

        pnlLoginCampos.add(grpUsuario);

        grpContrasenia.setLayout(new java.awt.BorderLayout());

        lblEtqContrasenia.setText("Contraseña");
        grpContrasenia.add(lblEtqContrasenia, java.awt.BorderLayout.NORTH);
        grpContrasenia.add(txtContrasenia, java.awt.BorderLayout.CENTER);

        pnlLoginCampos.add(grpContrasenia);

        pnlLoginContenido.add(pnlLoginCampos, java.awt.BorderLayout.NORTH);

        pnlLoginMsg.setLayout(new java.awt.BorderLayout());

        btnEntrar.setText("Entrar");
        btnEntrar.setPreferredSize(new java.awt.Dimension(100, 44));
        pnlLoginMsg.add(btnEntrar, java.awt.BorderLayout.PAGE_END);

        lblMensaje.setText("rjkehf");
        lblMensaje.setAlignmentY(5.0F);
        lblMensaje.setMaximumSize(new java.awt.Dimension(6, 64));
        lblMensaje.setMinimumSize(new java.awt.Dimension(6, 32));
        pnlLoginMsg.add(lblMensaje, java.awt.BorderLayout.PAGE_START);

        pnlLoginContenido.add(pnlLoginMsg, java.awt.BorderLayout.CENTER);

        lblAyuda.setText("Acceso exclusivo para administrador y supervisor.");
        pnlLoginContenido.add(lblAyuda, java.awt.BorderLayout.SOUTH);

        tarjetaLogin.add(pnlLoginContenido, java.awt.BorderLayout.CENTER);

        pnlCuerpo.add(tarjetaLogin, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrarApp;
    private javax.swing.JButton btnEntrar;
    private javax.swing.JPanel grpContrasenia;
    private javax.swing.JPanel grpUsuario;
    private javax.swing.JLabel lblAyuda;
    private javax.swing.JLabel lblEtqContrasenia;
    private javax.swing.JLabel lblEtqUsuario;
    private javax.swing.JLabel lblHeaderTitulo;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblTituloLogin;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlLoginCampos;
    private javax.swing.JPanel pnlLoginContenido;
    private javax.swing.JPanel pnlLoginMsg;
    private javax.swing.JPanel tarjetaLogin;
    private javax.swing.JPasswordField txtContrasenia;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
