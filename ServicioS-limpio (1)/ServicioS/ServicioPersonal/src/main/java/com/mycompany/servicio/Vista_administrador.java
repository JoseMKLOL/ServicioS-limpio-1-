package com.mycompany.servicio;

public class Vista_administrador extends javax.swing.JFrame {

    public Vista_administrador() {
        initComponents();
        aplicarEstilo();
        conectarEventos();
        setLocationRelativeTo(null);
        iniciar();
    }

    private void aplicarEstilo() {
        getContentPane().setBackground(Estilo.FONDO);
        Estilo.aplicar(getContentPane());

        Estilo.header(pnlHeader, lblHeaderTitulo, btnSalir);
        Estilo.margen(pnlCuerpo, 16, 24, 24, 24);
        Estilo.pestanas(tabs, tglAlumnos, tglHoras, tglAsistencias, tglReportes, tglBitacora);

        Estilo.gaps(pnlCuerpo, 0, 16);
        Estilo.gaps(pnlPestanas, 10, 0);
        Estilo.gaps(tabAlumnos, 20, 0);
        Estilo.gaps(pnlAlumnoContenido, 0, 16);
        Estilo.gaps(pnlAlumnoCampos, 0, 8);
        Estilo.gaps(grpControl, 0, 6);
        Estilo.gaps(grpNombre, 0, 6);
        Estilo.gaps(grpApellidos, 0, 6);
        Estilo.gaps(pnlAlumnoBotones, 12, 12);
        Estilo.gaps(pnlAlumnosContenido, 0, 10);
        Estilo.gaps(pnlAlumnosBuscar, 10, 4);
        Estilo.gaps(tabHoras, 20, 0);
        Estilo.gaps(pnlHorasContenido, 0, 14);
        Estilo.gaps(pnlHorasCampos, 0, 8);
        Estilo.gaps(grpHControl, 0, 6);
        Estilo.gaps(grpHTipo, 0, 6);
        Estilo.gaps(grpHTiempo, 0, 6);
        Estilo.gaps(pnlHTiempoCampos, 8, 0);
        Estilo.gaps(grpHComentario, 0, 6);
        Estilo.gaps(pnlHAvanceContenido, 0, 16);
        Estilo.gaps(pnlHAvanceArriba, 0, 16);
        Estilo.gaps(pnlHAvanceCab, 0, 4);
        Estilo.gaps(pnlHCajas, 20, 0);
        Estilo.gaps(tabAsistencias, 0, 20);
        Estilo.gaps(pnlAsisContenido, 0, 10);
        Estilo.gaps(pnlAsisFiltro, 10, 4);
        Estilo.gaps(pnlAjContenido, 0, 6);
        Estilo.gaps(pnlAjFila, 12, 0);
        Estilo.gaps(grpAjControl, 0, 6);
        Estilo.gaps(grpAjTipo, 0, 6);
        Estilo.gaps(grpAjTiempo, 0, 6);
        Estilo.gaps(pnlAjTiempoCampos, 6, 0);
        Estilo.gaps(grpAjComentario, 0, 6);
        Estilo.gaps(pnlAjBotones, 10, 4);
        Estilo.gaps(tabReportes, 0, 20);
        Estilo.gaps(pnlResumenContenido, 0, 10);
        Estilo.gaps(pnlResBuscar, 10, 4);
        Estilo.gaps(pnlBitContenido, 0, 10);
        Estilo.gaps(pnlBitFiltro, 10, 4);

        Estilo.tarjeta(tarjetaAlumnoForm, lblTituloAlumnoForm);
        Estilo.tarjeta(tarjetaAlumnosLista, lblTituloAlumnosLista);
        Estilo.tarjeta(tarjetaHorasForm, lblTituloHorasForm);
        Estilo.tarjeta(tarjetaHorasAvance, lblTituloHorasAvance);
        Estilo.tarjeta(tarjetaAsisLista, lblTituloAsisLista);
        Estilo.tarjeta(tarjetaAjuste, lblTituloAjuste);
        Estilo.tarjeta(tarjetaResumen, lblTituloResumen);
        Estilo.tarjeta(tarjetaMes, lblTituloMes);
        Estilo.tarjeta(tarjetaBitacora, lblTituloBitacora);

        Estilo.caja(cajaHAcum, lblHAcumEt, lblHAcum);
        Estilo.caja(cajaHFaltan, lblHFaltanEt, lblHFaltan);
        Estilo.caja(cajaHEstado, lblHEstadoEt, lblHEstado);

        Estilo.etiqueta(lblAlumnosEstado, Estilo.PEQUENA, Estilo.TEXTO_SUAVE);
        Estilo.etiqueta(lblHNombre, Estilo.GRANDE, Estilo.TEXTO);
        Estilo.etiqueta(lblHDatos, new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14), Estilo.TEXTO_SUAVE);
        Estilo.etiqueta(lblHProgreso, Estilo.NORMAL, Estilo.TEXTO);

        Estilo.footer(getContentPane(), "Servicio Social · Control de asistencia");
        Estilo.pantallaCompleta(this);   // ocupa toda la pantalla (sin controles de ventana)
    }

    private final Conexion db = new Conexion();

    private java.util.List<Alumno> alumnos = new java.util.ArrayList<Alumno>();
    private String controlOriginal;
    private int horasOriginal = 340;
    private boolean cargando;

    private void conectarEventos() {

        btnAlta.addActionListener(e -> altaAlumno());
        btnModificar.addActionListener(e -> modificarAlumno());
        btnEliminar.addActionListener(e -> eliminarAlumno());
        btnLimpiar.addActionListener(e -> limpiarAlumno());
        btnBuscar.addActionListener(e -> cargarAlumnos());
        txtBuscar.addActionListener(e -> cargarAlumnos());
        btnVerTodos.addActionListener(e -> {
            txtBuscar.setText("");
            cargarAlumnos();
        });
        tblAlumnos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarAlumno();
            }
        });
        tblAlumnos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    irAHoras();
                }
            }
        });

        txtHControl.addActionListener(e -> cargarAvanceHoras());
        btnAplicar.addActionListener(e -> aplicarAjuste());

        btnAFiltrar.addActionListener(e -> cargarAsistencias());
        btnAVerTodos.addActionListener(e -> verTodasAsistencias());
        tblAsis.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarAsistencia();
            }
        });
        btnAjAplicar.addActionListener(e -> aplicarAjusteAsistencias());
        btnAjLimpiar.addActionListener(e -> limpiarAjusteAsistencias());

        Calendario.vincular(txtADesde, btnADesde, null);
        Calendario.vincular(txtAHasta, btnAHasta, null);

        btnRBuscar.addActionListener(e -> cargarResumen());
        txtRBuscar.addActionListener(e -> cargarResumen());
        btnRTodos.addActionListener(e -> {
            txtRBuscar.setText("");
            cargarResumen();
        });

        btnBBuscar.addActionListener(e -> cargarBitacora());
        txtBControl.addActionListener(e -> cargarBitacora());

        tglAlumnos.addActionListener(e -> cargarAlumnos());
        tglHoras.addActionListener(e -> {
            if (!Util.vacio(txtHControl.getText())) {
                cargarAvanceHoras();
            }
        });
        tglAsistencias.addActionListener(e -> cargarAsistencias());
        tglReportes.addActionListener(e -> {
            cargarResumen();
            cargarMeses();
        });
        tglBitacora.addActionListener(e -> cargarBitacora());

        btnSalir.addActionListener(e -> volverAlLogin());
    }

    private void iniciar() {
        cargarAlumnos();
    }

    private void volverAlLogin() {
        dispose();
        Acceso.cerrar();
        new Vista_login().setVisible(true);
    }

    private void cargarAlumnos() {
        try {
            alumnos = db.consultarAlumnos(txtBuscar.getText());
            cargando = true;
            javax.swing.table.DefaultTableModel m = (javax.swing.table.DefaultTableModel) tblAlumnos.getModel();
            m.setRowCount(0);
            for (Alumno a : alumnos) {
                m.addRow(new Object[]{a.getNumeroControl(), a.getNombre(), a.getApellidos(),
                    a.getHorasRequeridas(), a.isActivo() ? "Sí" : "No"});
            }
            lblAlumnosEstado.setText(alumnos.size() + (alumnos.size() == 1 ? " alumno" : " alumnos"));
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        } finally {
            cargando = false;
        }
    }

    private void seleccionarAlumno() {
        if (cargando) {
            return;
        }
        int fila = tblAlumnos.getSelectedRow();
        if (fila < 0) {
            vaciarFormulario();
            return;
        }
        if (fila >= alumnos.size()) {
            return;
        }
        Alumno a = alumnos.get(fila);
        controlOriginal = a.getNumeroControl();
        horasOriginal = a.getHorasRequeridas();
        txtControl.setText(a.getNumeroControl());
        txtNombre.setText(a.getNombre());
        txtApellidos.setText(a.getApellidos());
    }

    private Alumno leerAlumno() {
        String control = txtControl.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        if (control.isEmpty() || nombre.isEmpty() || apellidos.isEmpty()) {
            Util.aviso(this, "Captura el número de control, el nombre y los apellidos.");
            return null;
        }
        if (!control.matches("[A-Za-z0-9]{1,15}")) {
            Util.aviso(this, "El número de control solo puede tener letras y números (máximo 15).");
            return null;
        }
        if (nombre.length() > 60 || apellidos.length() > 80) {
            Util.aviso(this, "El nombre admite hasta 60 caracteres y los apellidos hasta 80.");
            return null;
        }
        return new Alumno(control, nombre, apellidos, 340, false);
    }

    private void altaAlumno() {
        Alumno a = leerAlumno();
        if (a == null) {
            return;
        }
        try {
            db.altaAlumno(a);
            Util.info(this, "Alumno registrado: " + a.getNombreCompleto());
            limpiarAlumno();
            cargarAlumnos();
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void modificarAlumno() {
        if (controlOriginal == null) {
            Util.aviso(this, "Selecciona primero un alumno de la tabla.");
            return;
        }
        Alumno a = leerAlumno();
        if (a == null) {
            return;
        }
        a.setHorasRequeridas(horasOriginal);
        try {
            db.modificarAlumno(controlOriginal, a);
            Util.info(this, "Alumno actualizado: " + a.getNombreCompleto());
            limpiarAlumno();
            cargarAlumnos();
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void eliminarAlumno() {
        if (controlOriginal == null) {
            Util.aviso(this, "Selecciona primero un alumno de la tabla.");
            return;
        }
        if (!Util.confirmar(this, "Eliminar alumno", "¿Eliminar definitivamente al alumno " + controlOriginal
                + "?\n\nSe borrarán también sus asistencias, ajustes de horas y bitácora.\n"
                + "Esta acción no se puede deshacer.")) {
            return;
        }
        try {
            db.eliminarAlumno(controlOriginal);
            Util.info(this, "Alumno eliminado.");
            limpiarAlumno();
            cargarAlumnos();
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void vaciarFormulario() {
        controlOriginal = null;
        horasOriginal = 340;
        txtControl.setText("");
        txtNombre.setText("");
        txtApellidos.setText("");
    }

    private void limpiarAlumno() {
        vaciarFormulario();
        tblAlumnos.clearSelection();
        txtControl.requestFocusInWindow();
    }

    private void irAHoras() {
        int fila = tblAlumnos.getSelectedRow();
        if (fila < 0 || fila >= alumnos.size()) {
            return;
        }
        txtHControl.setText(alumnos.get(fila).getNumeroControl());
        tglHoras.doClick();
    }

    private void cargarAvanceHoras() {
        String control = txtHControl.getText().trim();
        if (control.isEmpty()) {
            Util.aviso(this, "Escribe el número de control del alumno.");
            return;
        }
        try {
            ResumenHoras r = db.consultarResumen(control);
            if (r == null) {
                limpiarAvanceHoras();
                Util.aviso(this, "No existe un alumno con el número de control " + control + ".");
                return;
            }
            lblHNombre.setText(r.getAlumno());
            lblHDatos.setText("Número de control: " + r.getNumeroControl());
            lblHProgreso.setText(r.textoAvance());
            pgbHAvance.setValue((int) Math.round(r.getPorcentaje() * 10));
            lblHAcum.setText(Util.hhmm(r.getMinutosTotales()));
            lblHFaltan.setText(Util.hhmm(r.getMinutosFaltantes()));
            lblHEstado.setText(r.isActivo() ? "En servicio" : "Fuera de servicio");
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void limpiarAvanceHoras() {
        lblHNombre.setText("Nombre del alumno");
        lblHDatos.setText("Número de control");
        lblHProgreso.setText("0 h de 340 h (0%)");
        pgbHAvance.setValue(0);
        lblHAcum.setText("0:00");
        lblHFaltan.setText("340:00");
        lblHEstado.setText("Fuera de servicio");
    }

    private void aplicarAjuste() {
        String control = txtHControl.getText().trim();
        if (control.isEmpty()) {
            Util.aviso(this, "Escribe el número de control del alumno.");
            return;
        }
        String tipo = (String) cmbHTipo.getSelectedItem();
        int minutos;
        try {
            minutos = Util.minutos(txtHHoras.getText(), txtHMinutos.getText());
        } catch (IllegalArgumentException ex) {
            Util.aviso(this, ex.getMessage());
            return;
        }
        String comentario = txtHComentario.getText().trim();
        if (comentario.isEmpty()) {
            Util.aviso(this, "El comentario es obligatorio.");
            return;
        }
        if (!Util.confirmar(this, "Aplicar ajuste", tipo + " de " + Util.hhmm(minutos) + " h al alumno "
                + control + ".\n\n¿Aplicar el ajuste?")) {
            return;
        }
        try {
            long total = db.ajustarHoras(control, tipo, minutos, comentario, Acceso.actual());
            Util.info(this, "Ajuste aplicado. Total acumulado: " + Util.hhmm(total) + " h");
            limpiarAjuste();
            cargarAvanceHoras();
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void limpiarAjuste() {
        txtHHoras.setText("");
        txtHMinutos.setText("");
        txtHComentario.setText("");
        cmbHTipo.setSelectedIndex(0);
    }

    private void cargarAsistencias() {
        String control = null;
        try {
            String desde = Util.fecha(txtADesde.getText());
            String hasta = Util.fecha(txtAHasta.getText());
            long idSeleccionado = idAsistenciaSeleccionada();
            cargando = true;
            Util.llenar(tblAsis, db.consultarAsistencias(control, desde, hasta, chkAAbiertas.isSelected()));
            cargando = false;
            if (idSeleccionado > 0) {
                Util.seleccionarPorId(tblAsis, idSeleccionado);
            }
        } catch (IllegalArgumentException ex) {
            Util.aviso(this, ex.getMessage());
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        } finally {
            cargando = false;
        }
    }

    private void verTodasAsistencias() {
        txtADesde.setText("");
        txtAHasta.setText("");
        chkAAbiertas.setSelected(false);
        tblAsis.clearSelection();
        cargarAsistencias();
    }

    private long idAsistenciaSeleccionada() {
        int fila = tblAsis.getSelectedRow();
        return fila < 0 ? 0 : ((Number) tblAsis.getValueAt(fila, 0)).longValue();
    }

    private void seleccionarAsistencia() {
        if (cargando) {
            return;
        }
        int fila = tblAsis.getSelectedRow();
        if (fila < 0) {
            return;
        }
        txtAjControl.setText(String.valueOf(tblAsis.getValueAt(fila, 1)));
    }

    private void aplicarAjusteAsistencias() {
        String control = txtAjControl.getText().trim();
        if (control.isEmpty()) {
            Util.aviso(this, "Escribe o selecciona el número de control del alumno.");
            return;
        }
        String tipo = (String) cmbAjTipo.getSelectedItem();
        int minutos;
        try {
            minutos = Util.minutos(txtAjHoras.getText(), null);
        } catch (IllegalArgumentException ex) {
            Util.aviso(this, ex.getMessage());
            return;
        }
        String comentario = txtAjComentario.getText().trim();
        if (comentario.isEmpty()) {
            Util.aviso(this, "El comentario es obligatorio.");
            return;
        }
        if (!Util.confirmar(this, "Aplicar ajuste", tipo + " de " + Util.hhmm(minutos) + " h al alumno "
                + control + ".\n\n¿Aplicar el ajuste?")) {
            return;
        }
        try {
            long total = db.ajustarHoras(control, tipo, minutos, comentario, Acceso.actual());
            Util.info(this, "Ajuste aplicado. Total acumulado: " + Util.hhmm(total) + " h");
            limpiarAjusteAsistencias();
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void limpiarAjusteAsistencias() {
        txtAjHoras.setText("");
        txtAjComentario.setText("");
        cmbAjTipo.setSelectedIndex(0);
    }

    private void cargarResumen() {
        try {
            java.util.List<Object[]> filas = new java.util.ArrayList<Object[]>();
            for (ResumenHoras r : db.consultarResumenes(txtRBuscar.getText())) {
                filas.add(new Object[]{r.getNumeroControl(), r.getAlumno(),
                    Util.hhmm(r.getMinutosAsistencias()), "+" + Util.hhmm(r.getMinutosAumentos()),
                    "-" + Util.hhmm(r.getMinutosDescuentos()), Util.hhmm(r.getMinutosTotales()),
                    Util.hhmm(r.getMinutosFaltantes()), r.getPorcentaje() + "%",
                    r.isActivo() ? "Sí" : "No"});
            }
            Util.llenar(tblResumen, filas);
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void cargarMeses() {
        try {
            Util.llenar(tblMes, db.horasPorMes());
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void cargarBitacora() {
        String control = Util.vacio(txtBControl.getText()) ? null : txtBControl.getText().trim();
        String movimiento = (String) cmbBMov.getSelectedItem();
        if ("TODOS".equals(movimiento)) {
            movimiento = null;
        }
        try {
            Util.llenar(tblBit, db.consultarBitacora(control, movimiento));
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblHeaderTitulo = new javax.swing.JLabel();
        btnSalir = new javax.swing.JButton();
        pnlCuerpo = new javax.swing.JPanel();
        pnlPestanas = new javax.swing.JPanel();
        tglAlumnos = new javax.swing.JToggleButton();
        tglHoras = new javax.swing.JToggleButton();
        tglAsistencias = new javax.swing.JToggleButton();
        tglReportes = new javax.swing.JToggleButton();
        tglBitacora = new javax.swing.JToggleButton();
        tabs = new javax.swing.JTabbedPane();
        tabAlumnos = new javax.swing.JPanel();
        tarjetaAlumnoForm = new javax.swing.JPanel();
        lblTituloAlumnoForm = new javax.swing.JLabel();
        pnlAlumnoContenido = new javax.swing.JPanel();
        pnlAlumnoCampos = new javax.swing.JPanel();
        grpControl = new javax.swing.JPanel();
        lblEtqControl = new javax.swing.JLabel();
        txtControl = new javax.swing.JTextField();
        grpNombre = new javax.swing.JPanel();
        lblEtqNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        grpApellidos = new javax.swing.JPanel();
        lblEtqApellidos = new javax.swing.JLabel();
        txtApellidos = new javax.swing.JTextField();
        pnlAlumnoBotones = new javax.swing.JPanel();
        btnAlta = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        tarjetaAlumnosLista = new javax.swing.JPanel();
        lblTituloAlumnosLista = new javax.swing.JLabel();
        pnlAlumnosContenido = new javax.swing.JPanel();
        pnlAlumnosBuscar = new javax.swing.JPanel();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnVerTodos = new javax.swing.JButton();
        spAlumnos = new javax.swing.JScrollPane();
        tblAlumnos = new javax.swing.JTable();
        lblAlumnosEstado = new javax.swing.JLabel();
        tabHoras = new javax.swing.JPanel();
        tarjetaHorasForm = new javax.swing.JPanel();
        lblTituloHorasForm = new javax.swing.JLabel();
        pnlHorasContenido = new javax.swing.JPanel();
        pnlHorasCampos = new javax.swing.JPanel();
        grpHControl = new javax.swing.JPanel();
        lblEtqHControl = new javax.swing.JLabel();
        txtHControl = new javax.swing.JTextField();
        grpHTipo = new javax.swing.JPanel();
        lblEtqHTipo = new javax.swing.JLabel();
        cmbHTipo = new javax.swing.JComboBox<>();
        grpHTiempo = new javax.swing.JPanel();
        lblEtqHTiempo = new javax.swing.JLabel();
        pnlHTiempoCampos = new javax.swing.JPanel();
        txtHHoras = new javax.swing.JTextField();
        lblHH = new javax.swing.JLabel();
        txtHMinutos = new javax.swing.JTextField();
        lblHM = new javax.swing.JLabel();
        grpHComentario = new javax.swing.JPanel();
        lblEtqHComentario = new javax.swing.JLabel();
        spHComentario = new javax.swing.JScrollPane();
        txtHComentario = new javax.swing.JTextArea();
        pnlHorasBotones = new javax.swing.JPanel();
        btnAplicar = new javax.swing.JButton();
        tarjetaHorasAvance = new javax.swing.JPanel();
        lblTituloHorasAvance = new javax.swing.JLabel();
        pnlHAvanceContenido = new javax.swing.JPanel();
        pnlHAvanceArriba = new javax.swing.JPanel();
        pnlHAvanceCab = new javax.swing.JPanel();
        lblHNombre = new javax.swing.JLabel();
        lblHDatos = new javax.swing.JLabel();
        lblHProgreso = new javax.swing.JLabel();
        pgbHAvance = new javax.swing.JProgressBar();
        pnlHCajas = new javax.swing.JPanel();
        cajaHAcum = new javax.swing.JPanel();
        lblHAcumEt = new javax.swing.JLabel();
        lblHAcum = new javax.swing.JLabel();
        cajaHFaltan = new javax.swing.JPanel();
        lblHFaltanEt = new javax.swing.JLabel();
        lblHFaltan = new javax.swing.JLabel();
        cajaHEstado = new javax.swing.JPanel();
        lblHEstadoEt = new javax.swing.JLabel();
        lblHEstado = new javax.swing.JLabel();
        tabAsistencias = new javax.swing.JPanel();
        tarjetaAsisLista = new javax.swing.JPanel();
        lblTituloAsisLista = new javax.swing.JLabel();
        pnlAsisContenido = new javax.swing.JPanel();
        pnlAsisFiltro = new javax.swing.JPanel();
        lblADesde = new javax.swing.JLabel();
        txtADesde = new javax.swing.JTextField();
        btnADesde = new javax.swing.JButton();
        lblAHasta = new javax.swing.JLabel();
        txtAHasta = new javax.swing.JTextField();
        btnAHasta = new javax.swing.JButton();
        chkAAbiertas = new javax.swing.JCheckBox();
        btnAFiltrar = new javax.swing.JButton();
        btnAVerTodos = new javax.swing.JButton();
        spAsis = new javax.swing.JScrollPane();
        tblAsis = new javax.swing.JTable();
        tarjetaAjuste = new javax.swing.JPanel();
        lblTituloAjuste = new javax.swing.JLabel();
        pnlAjContenido = new javax.swing.JPanel();
        pnlAjFila = new javax.swing.JPanel();
        grpAjControl = new javax.swing.JPanel();
        lblEtqAjControl = new javax.swing.JLabel();
        txtAjControl = new javax.swing.JTextField();
        grpAjTipo = new javax.swing.JPanel();
        lblEtqAjTipo = new javax.swing.JLabel();
        cmbAjTipo = new javax.swing.JComboBox<>();
        grpAjTiempo = new javax.swing.JPanel();
        lblEtqAjTiempo = new javax.swing.JLabel();
        pnlAjTiempoCampos = new javax.swing.JPanel();
        txtAjHoras = new javax.swing.JTextField();
        lblAjH = new javax.swing.JLabel();
        grpAjComentario = new javax.swing.JPanel();
        lblEtqAjComentario = new javax.swing.JLabel();
        txtAjComentario = new javax.swing.JTextField();
        pnlAjBotones = new javax.swing.JPanel();
        btnAjAplicar = new javax.swing.JButton();
        btnAjLimpiar = new javax.swing.JButton();
        tabReportes = new javax.swing.JPanel();
        tarjetaResumen = new javax.swing.JPanel();
        lblTituloResumen = new javax.swing.JLabel();
        pnlResumenContenido = new javax.swing.JPanel();
        pnlResBuscar = new javax.swing.JPanel();
        txtRBuscar = new javax.swing.JTextField();
        btnRBuscar = new javax.swing.JButton();
        btnRTodos = new javax.swing.JButton();
        spResumen = new javax.swing.JScrollPane();
        tblResumen = new javax.swing.JTable();
        tarjetaMes = new javax.swing.JPanel();
        lblTituloMes = new javax.swing.JLabel();
        spMes = new javax.swing.JScrollPane();
        tblMes = new javax.swing.JTable();
        tabBitacora = new javax.swing.JPanel();
        tarjetaBitacora = new javax.swing.JPanel();
        lblTituloBitacora = new javax.swing.JLabel();
        pnlBitContenido = new javax.swing.JPanel();
        pnlBitFiltro = new javax.swing.JPanel();
        lblBControl = new javax.swing.JLabel();
        txtBControl = new javax.swing.JTextField();
        lblBMov = new javax.swing.JLabel();
        cmbBMov = new javax.swing.JComboBox<>();
        btnBBuscar = new javax.swing.JButton();
        spBit = new javax.swing.JScrollPane();
        tblBit = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Servicio Social - Administración");
        setUndecorated(true);
        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlHeader.setLayout(new java.awt.BorderLayout());
        lblHeaderTitulo.setText("Administración");
        pnlHeader.add(lblHeaderTitulo, java.awt.BorderLayout.WEST);

        btnSalir.setText("Cerrar sesión");
        pnlHeader.add(btnSalir, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCuerpo.setLayout(new java.awt.BorderLayout());
        pnlCuerpo.setPreferredSize(new java.awt.Dimension(1180, 640));
        pnlPestanas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        tglAlumnos.setText("Alumnos");
        pnlPestanas.add(tglAlumnos);

        tglHoras.setText("Horas");
        pnlPestanas.add(tglHoras);

        tglAsistencias.setText("Asistencias");
        pnlPestanas.add(tglAsistencias);

        tglReportes.setText("Reportes");
        pnlPestanas.add(tglReportes);

        tglBitacora.setText("Bitácora");
        pnlPestanas.add(tglBitacora);

        pnlCuerpo.add(pnlPestanas, java.awt.BorderLayout.NORTH);

        tabAlumnos.setLayout(new java.awt.BorderLayout());
        tarjetaAlumnoForm.setLayout(new java.awt.BorderLayout());
        tarjetaAlumnoForm.setPreferredSize(new java.awt.Dimension(360, 400));
        lblTituloAlumnoForm.setText("Datos del alumno");
        tarjetaAlumnoForm.add(lblTituloAlumnoForm, java.awt.BorderLayout.NORTH);

        pnlAlumnoContenido.setLayout(new java.awt.BorderLayout());
        pnlAlumnoCampos.setLayout(new java.awt.GridLayout(0, 1));
        grpControl.setLayout(new java.awt.BorderLayout());
        lblEtqControl.setText("Número de control");
        grpControl.add(lblEtqControl, java.awt.BorderLayout.NORTH);

        grpControl.add(txtControl, java.awt.BorderLayout.CENTER);

        pnlAlumnoCampos.add(grpControl);

        grpNombre.setLayout(new java.awt.BorderLayout());
        lblEtqNombre.setText("Nombre(s)");
        grpNombre.add(lblEtqNombre, java.awt.BorderLayout.NORTH);

        grpNombre.add(txtNombre, java.awt.BorderLayout.CENTER);

        pnlAlumnoCampos.add(grpNombre);

        grpApellidos.setLayout(new java.awt.BorderLayout());
        lblEtqApellidos.setText("Apellidos");
        grpApellidos.add(lblEtqApellidos, java.awt.BorderLayout.NORTH);

        grpApellidos.add(txtApellidos, java.awt.BorderLayout.CENTER);

        pnlAlumnoCampos.add(grpApellidos);

        pnlAlumnoContenido.add(pnlAlumnoCampos, java.awt.BorderLayout.NORTH);

        pnlAlumnoBotones.setLayout(new java.awt.GridLayout(1, 4));
        btnAlta.setText("Añadir");
        pnlAlumnoBotones.add(btnAlta);

        btnModificar.setText("Modificar");
        pnlAlumnoBotones.add(btnModificar);

        btnEliminar.setText("Eliminar");
        pnlAlumnoBotones.add(btnEliminar);

        btnLimpiar.setText("Limpiar");
        pnlAlumnoBotones.add(btnLimpiar);

        pnlAlumnoContenido.add(pnlAlumnoBotones, java.awt.BorderLayout.SOUTH);

        tarjetaAlumnoForm.add(pnlAlumnoContenido, java.awt.BorderLayout.CENTER);

        tabAlumnos.add(tarjetaAlumnoForm, java.awt.BorderLayout.WEST);

        tarjetaAlumnosLista.setLayout(new java.awt.BorderLayout());
        lblTituloAlumnosLista.setText("Alumnos");
        tarjetaAlumnosLista.add(lblTituloAlumnosLista, java.awt.BorderLayout.NORTH);

        pnlAlumnosContenido.setLayout(new java.awt.BorderLayout());
        pnlAlumnosBuscar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        txtBuscar.setColumns(18);
        pnlAlumnosBuscar.add(txtBuscar);

        btnBuscar.setText("Consultar");
        pnlAlumnosBuscar.add(btnBuscar);

        btnVerTodos.setText("Ver todos");
        pnlAlumnosBuscar.add(btnVerTodos);

        pnlAlumnosContenido.add(pnlAlumnosBuscar, java.awt.BorderLayout.NORTH);

        tblAlumnos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Número de control",
            "Nombre",
            "Apellidos",
            "Horas requeridas",
            "En servicio"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spAlumnos.setViewportView(tblAlumnos);

        pnlAlumnosContenido.add(spAlumnos, java.awt.BorderLayout.CENTER);

        lblAlumnosEstado.setText("0 alumnos");
        pnlAlumnosContenido.add(lblAlumnosEstado, java.awt.BorderLayout.SOUTH);

        tarjetaAlumnosLista.add(pnlAlumnosContenido, java.awt.BorderLayout.CENTER);

        tabAlumnos.add(tarjetaAlumnosLista, java.awt.BorderLayout.CENTER);

        tabs.addTab("Alumnos", tabAlumnos);

        tabHoras.setLayout(new java.awt.BorderLayout());
        tarjetaHorasForm.setLayout(new java.awt.BorderLayout());
        tarjetaHorasForm.setPreferredSize(new java.awt.Dimension(380, 400));
        lblTituloHorasForm.setText("Ajustar horas");
        tarjetaHorasForm.add(lblTituloHorasForm, java.awt.BorderLayout.NORTH);

        pnlHorasContenido.setLayout(new java.awt.BorderLayout());
        pnlHorasCampos.setLayout(new java.awt.GridLayout(0, 1));
        grpHControl.setLayout(new java.awt.BorderLayout());
        lblEtqHControl.setText("Número de control");
        grpHControl.add(lblEtqHControl, java.awt.BorderLayout.NORTH);

        grpHControl.add(txtHControl, java.awt.BorderLayout.CENTER);

        pnlHorasCampos.add(grpHControl);

        grpHTipo.setLayout(new java.awt.BorderLayout());
        lblEtqHTipo.setText("Tipo de ajuste");
        grpHTipo.add(lblEtqHTipo, java.awt.BorderLayout.NORTH);

        cmbHTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "AUMENTO", "DESCUENTO" }));
        grpHTipo.add(cmbHTipo, java.awt.BorderLayout.CENTER);

        pnlHorasCampos.add(grpHTipo);

        grpHTiempo.setLayout(new java.awt.BorderLayout());
        lblEtqHTiempo.setText("Tiempo (horas y minutos)");
        grpHTiempo.add(lblEtqHTiempo, java.awt.BorderLayout.NORTH);

        pnlHTiempoCampos.setLayout(new java.awt.GridLayout(1, 4));
        pnlHTiempoCampos.add(txtHHoras);

        lblHH.setText("h");
        pnlHTiempoCampos.add(lblHH);

        pnlHTiempoCampos.add(txtHMinutos);

        lblHM.setText("min");
        pnlHTiempoCampos.add(lblHM);

        grpHTiempo.add(pnlHTiempoCampos, java.awt.BorderLayout.CENTER);

        pnlHorasCampos.add(grpHTiempo);

        pnlHorasContenido.add(pnlHorasCampos, java.awt.BorderLayout.NORTH);

        grpHComentario.setLayout(new java.awt.BorderLayout());
        lblEtqHComentario.setText("Comentario (obligatorio)");
        grpHComentario.add(lblEtqHComentario, java.awt.BorderLayout.NORTH);

        txtHComentario.setColumns(20);
        txtHComentario.setRows(5);
        txtHComentario.setLineWrap(true);
        txtHComentario.setWrapStyleWord(true);
        spHComentario.setViewportView(txtHComentario);

        grpHComentario.add(spHComentario, java.awt.BorderLayout.CENTER);

        pnlHorasContenido.add(grpHComentario, java.awt.BorderLayout.CENTER);

        pnlHorasBotones.setLayout(new java.awt.GridLayout(1, 1));
        btnAplicar.setText("Aplicar ajuste");
        pnlHorasBotones.add(btnAplicar);

        pnlHorasContenido.add(pnlHorasBotones, java.awt.BorderLayout.SOUTH);

        tarjetaHorasForm.add(pnlHorasContenido, java.awt.BorderLayout.CENTER);

        tabHoras.add(tarjetaHorasForm, java.awt.BorderLayout.WEST);

        tarjetaHorasAvance.setLayout(new java.awt.BorderLayout());
        lblTituloHorasAvance.setText("Avance del alumno");
        tarjetaHorasAvance.add(lblTituloHorasAvance, java.awt.BorderLayout.NORTH);

        pnlHAvanceContenido.setLayout(new java.awt.BorderLayout());
        pnlHAvanceArriba.setLayout(new java.awt.BorderLayout());
        pnlHAvanceCab.setLayout(new java.awt.GridLayout(0, 1));
        lblHNombre.setText("Nombre del alumno");
        pnlHAvanceCab.add(lblHNombre);

        lblHDatos.setText("Número de control");
        pnlHAvanceCab.add(lblHDatos);

        lblHProgreso.setText("0 h de 340 h (0%)");
        pnlHAvanceCab.add(lblHProgreso);

        pgbHAvance.setMaximum(1000);
        pnlHAvanceCab.add(pgbHAvance);

        pnlHAvanceArriba.add(pnlHAvanceCab, java.awt.BorderLayout.NORTH);

        pnlHCajas.setLayout(new java.awt.GridLayout(1, 3));
        cajaHAcum.setLayout(new java.awt.GridLayout(2, 1));
        lblHAcumEt.setText("Horas acumuladas");
        cajaHAcum.add(lblHAcumEt);

        lblHAcum.setText("0:00");
        cajaHAcum.add(lblHAcum);

        pnlHCajas.add(cajaHAcum);

        cajaHFaltan.setLayout(new java.awt.GridLayout(2, 1));
        lblHFaltanEt.setText("Faltan");
        cajaHFaltan.add(lblHFaltanEt);

        lblHFaltan.setText("340:00");
        cajaHFaltan.add(lblHFaltan);

        pnlHCajas.add(cajaHFaltan);

        cajaHEstado.setLayout(new java.awt.GridLayout(2, 1));
        lblHEstadoEt.setText("Estado");
        cajaHEstado.add(lblHEstadoEt);

        lblHEstado.setText("Fuera de servicio");
        cajaHEstado.add(lblHEstado);

        pnlHCajas.add(cajaHEstado);

        pnlHAvanceArriba.add(pnlHCajas, java.awt.BorderLayout.SOUTH);

        pnlHAvanceContenido.add(pnlHAvanceArriba, java.awt.BorderLayout.NORTH);

        tarjetaHorasAvance.add(pnlHAvanceContenido, java.awt.BorderLayout.CENTER);

        tabHoras.add(tarjetaHorasAvance, java.awt.BorderLayout.CENTER);

        tabs.addTab("Horas", tabHoras);

        tabAsistencias.setLayout(new java.awt.BorderLayout());
        tarjetaAsisLista.setLayout(new java.awt.BorderLayout());
        lblTituloAsisLista.setText("Asistencias");
        tarjetaAsisLista.add(lblTituloAsisLista, java.awt.BorderLayout.NORTH);

        pnlAsisContenido.setLayout(new java.awt.BorderLayout());
        pnlAsisFiltro.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        lblADesde.setText("Desde");
        pnlAsisFiltro.add(lblADesde);

        txtADesde.setColumns(8);
        pnlAsisFiltro.add(txtADesde);

        btnADesde.setText("...");
        pnlAsisFiltro.add(btnADesde);

        lblAHasta.setText("Hasta");
        pnlAsisFiltro.add(lblAHasta);

        txtAHasta.setColumns(8);
        pnlAsisFiltro.add(txtAHasta);

        btnAHasta.setText("...");
        pnlAsisFiltro.add(btnAHasta);

        chkAAbiertas.setText("Solo sesiones abiertas");
        pnlAsisFiltro.add(chkAAbiertas);

        btnAFiltrar.setText("Filtrar");
        pnlAsisFiltro.add(btnAFiltrar);

        btnAVerTodos.setText("Ver todos");
        pnlAsisFiltro.add(btnAVerTodos);

        pnlAsisContenido.add(pnlAsisFiltro, java.awt.BorderLayout.NORTH);

        tblAsis.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "ID",
            "No. control",
            "Alumno",
            "Fecha",
            "Entrada",
            "Salida",
            "Tiempo",
            "Cierre"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spAsis.setViewportView(tblAsis);

        pnlAsisContenido.add(spAsis, java.awt.BorderLayout.CENTER);

        tarjetaAsisLista.add(pnlAsisContenido, java.awt.BorderLayout.CENTER);

        tabAsistencias.add(tarjetaAsisLista, java.awt.BorderLayout.CENTER);

        tarjetaAjuste.setLayout(new java.awt.BorderLayout());
        lblTituloAjuste.setText("Ajustar horas");
        tarjetaAjuste.add(lblTituloAjuste, java.awt.BorderLayout.NORTH);

        pnlAjContenido.setLayout(new java.awt.GridLayout(0, 1));
        pnlAjFila.setLayout(new java.awt.GridLayout(1, 4));
        grpAjControl.setLayout(new java.awt.BorderLayout());
        lblEtqAjControl.setText("Número de control");
        grpAjControl.add(lblEtqAjControl, java.awt.BorderLayout.NORTH);

        grpAjControl.add(txtAjControl, java.awt.BorderLayout.CENTER);

        pnlAjFila.add(grpAjControl);

        grpAjTipo.setLayout(new java.awt.BorderLayout());
        lblEtqAjTipo.setText("Tipo de ajuste");
        grpAjTipo.add(lblEtqAjTipo, java.awt.BorderLayout.NORTH);

        cmbAjTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "AUMENTO", "DESCUENTO" }));
        grpAjTipo.add(cmbAjTipo, java.awt.BorderLayout.CENTER);

        pnlAjFila.add(grpAjTipo);

        grpAjTiempo.setLayout(new java.awt.BorderLayout());
        lblEtqAjTiempo.setText("Tiempo (horas)");
        grpAjTiempo.add(lblEtqAjTiempo, java.awt.BorderLayout.NORTH);

        pnlAjTiempoCampos.setLayout(new java.awt.GridLayout(1, 2));
        pnlAjTiempoCampos.add(txtAjHoras);

        lblAjH.setText("h");
        pnlAjTiempoCampos.add(lblAjH);

        grpAjTiempo.add(pnlAjTiempoCampos, java.awt.BorderLayout.CENTER);

        pnlAjFila.add(grpAjTiempo);

        grpAjComentario.setLayout(new java.awt.BorderLayout());
        lblEtqAjComentario.setText("Comentario (obligatorio)");
        grpAjComentario.add(lblEtqAjComentario, java.awt.BorderLayout.NORTH);

        grpAjComentario.add(txtAjComentario, java.awt.BorderLayout.CENTER);

        pnlAjFila.add(grpAjComentario);

        pnlAjContenido.add(pnlAjFila);

        pnlAjBotones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        btnAjAplicar.setText("Aplicar ajuste");
        pnlAjBotones.add(btnAjAplicar);

        btnAjLimpiar.setText("Limpiar");
        pnlAjBotones.add(btnAjLimpiar);

        pnlAjContenido.add(pnlAjBotones);

        tarjetaAjuste.add(pnlAjContenido, java.awt.BorderLayout.CENTER);

        tabAsistencias.add(tarjetaAjuste, java.awt.BorderLayout.SOUTH);

        tabs.addTab("Asistencias", tabAsistencias);

        tabReportes.setLayout(new java.awt.BorderLayout());
        tarjetaResumen.setLayout(new java.awt.BorderLayout());
        lblTituloResumen.setText("Resumen de horas por alumno");
        tarjetaResumen.add(lblTituloResumen, java.awt.BorderLayout.NORTH);

        pnlResumenContenido.setLayout(new java.awt.BorderLayout());
        pnlResBuscar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        txtRBuscar.setColumns(18);
        pnlResBuscar.add(txtRBuscar);

        btnRBuscar.setText("Consultar");
        pnlResBuscar.add(btnRBuscar);

        btnRTodos.setText("Ver todos");
        pnlResBuscar.add(btnRTodos);

        pnlResumenContenido.add(pnlResBuscar, java.awt.BorderLayout.NORTH);

        tblResumen.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "No. control",
            "Alumno",
            "Asistencias",
            "Aumentos",
            "Descuentos",
            "Total",
            "Faltan",
            "Avance %",
            "En servicio"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spResumen.setViewportView(tblResumen);

        pnlResumenContenido.add(spResumen, java.awt.BorderLayout.CENTER);

        tarjetaResumen.add(pnlResumenContenido, java.awt.BorderLayout.CENTER);

        tabReportes.add(tarjetaResumen, java.awt.BorderLayout.CENTER);

        tarjetaMes.setLayout(new java.awt.BorderLayout());
        tarjetaMes.setPreferredSize(new java.awt.Dimension(100, 230));
        lblTituloMes.setText("Reporte por mes");
        tarjetaMes.add(lblTituloMes, java.awt.BorderLayout.NORTH);

        tblMes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Mes",
            "Alumnos",
            "Horas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spMes.setViewportView(tblMes);

        tarjetaMes.add(spMes, java.awt.BorderLayout.CENTER);

        tabReportes.add(tarjetaMes, java.awt.BorderLayout.SOUTH);

        tabs.addTab("Reportes", tabReportes);

        tabBitacora.setLayout(new java.awt.BorderLayout());
        tarjetaBitacora.setLayout(new java.awt.BorderLayout());
        lblTituloBitacora.setText("Bitácora");
        tarjetaBitacora.add(lblTituloBitacora, java.awt.BorderLayout.NORTH);

        pnlBitContenido.setLayout(new java.awt.BorderLayout());
        pnlBitFiltro.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        lblBControl.setText("No. control");
        pnlBitFiltro.add(lblBControl);

        txtBControl.setColumns(12);
        pnlBitFiltro.add(txtBControl);

        lblBMov.setText("Movimiento");
        pnlBitFiltro.add(lblBMov);

        cmbBMov.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "AUMENTO", "DESCUENTO" }));
        pnlBitFiltro.add(cmbBMov);

        btnBBuscar.setText("Consultar");
        pnlBitFiltro.add(btnBBuscar);

        pnlBitContenido.add(pnlBitFiltro, java.awt.BorderLayout.NORTH);

        tblBit.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Fecha y hora",
            "Movimiento",
            "No. control",
            "Alumno",
            "Detalle",
            "Comentario",
            "Autor"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spBit.setViewportView(tblBit);

        pnlBitContenido.add(spBit, java.awt.BorderLayout.CENTER);

        tarjetaBitacora.add(pnlBitContenido, java.awt.BorderLayout.CENTER);

        tabBitacora.add(tarjetaBitacora, java.awt.BorderLayout.CENTER);

        tabs.addTab("Bitácora", tabBitacora);

        pnlCuerpo.add(tabs, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnADesde;
    private javax.swing.JButton btnAFiltrar;
    private javax.swing.JButton btnAHasta;
    private javax.swing.JButton btnAVerTodos;
    private javax.swing.JButton btnAjAplicar;
    private javax.swing.JButton btnAjLimpiar;
    private javax.swing.JButton btnAlta;
    private javax.swing.JButton btnAplicar;
    private javax.swing.JButton btnBBuscar;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRBuscar;
    private javax.swing.JButton btnRTodos;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnVerTodos;
    private javax.swing.JPanel cajaHAcum;
    private javax.swing.JPanel cajaHEstado;
    private javax.swing.JPanel cajaHFaltan;
    private javax.swing.JCheckBox chkAAbiertas;
    private javax.swing.JComboBox<String> cmbAjTipo;
    private javax.swing.JComboBox<String> cmbBMov;
    private javax.swing.JComboBox<String> cmbHTipo;
    private javax.swing.JPanel grpAjComentario;
    private javax.swing.JPanel grpAjControl;
    private javax.swing.JPanel grpAjTiempo;
    private javax.swing.JPanel grpAjTipo;
    private javax.swing.JPanel grpApellidos;
    private javax.swing.JPanel grpControl;
    private javax.swing.JPanel grpHComentario;
    private javax.swing.JPanel grpHControl;
    private javax.swing.JPanel grpHTiempo;
    private javax.swing.JPanel grpHTipo;
    private javax.swing.JPanel grpNombre;
    private javax.swing.JLabel lblADesde;
    private javax.swing.JLabel lblAHasta;
    private javax.swing.JLabel lblAjH;
    private javax.swing.JLabel lblAlumnosEstado;
    private javax.swing.JLabel lblBControl;
    private javax.swing.JLabel lblBMov;
    private javax.swing.JLabel lblEtqAjComentario;
    private javax.swing.JLabel lblEtqAjControl;
    private javax.swing.JLabel lblEtqAjTiempo;
    private javax.swing.JLabel lblEtqAjTipo;
    private javax.swing.JLabel lblEtqApellidos;
    private javax.swing.JLabel lblEtqControl;
    private javax.swing.JLabel lblEtqHComentario;
    private javax.swing.JLabel lblEtqHControl;
    private javax.swing.JLabel lblEtqHTiempo;
    private javax.swing.JLabel lblEtqHTipo;
    private javax.swing.JLabel lblEtqNombre;
    private javax.swing.JLabel lblHAcum;
    private javax.swing.JLabel lblHAcumEt;
    private javax.swing.JLabel lblHDatos;
    private javax.swing.JLabel lblHEstado;
    private javax.swing.JLabel lblHEstadoEt;
    private javax.swing.JLabel lblHFaltan;
    private javax.swing.JLabel lblHFaltanEt;
    private javax.swing.JLabel lblHH;
    private javax.swing.JLabel lblHM;
    private javax.swing.JLabel lblHNombre;
    private javax.swing.JLabel lblHProgreso;
    private javax.swing.JLabel lblHeaderTitulo;
    private javax.swing.JLabel lblTituloAjuste;
    private javax.swing.JLabel lblTituloAlumnoForm;
    private javax.swing.JLabel lblTituloAlumnosLista;
    private javax.swing.JLabel lblTituloAsisLista;
    private javax.swing.JLabel lblTituloBitacora;
    private javax.swing.JLabel lblTituloHorasAvance;
    private javax.swing.JLabel lblTituloHorasForm;
    private javax.swing.JLabel lblTituloMes;
    private javax.swing.JLabel lblTituloResumen;
    private javax.swing.JProgressBar pgbHAvance;
    private javax.swing.JPanel pnlAjBotones;
    private javax.swing.JPanel pnlAjContenido;
    private javax.swing.JPanel pnlAjFila;
    private javax.swing.JPanel pnlAjTiempoCampos;
    private javax.swing.JPanel pnlAlumnoBotones;
    private javax.swing.JPanel pnlAlumnoCampos;
    private javax.swing.JPanel pnlAlumnoContenido;
    private javax.swing.JPanel pnlAlumnosBuscar;
    private javax.swing.JPanel pnlAlumnosContenido;
    private javax.swing.JPanel pnlAsisContenido;
    private javax.swing.JPanel pnlAsisFiltro;
    private javax.swing.JPanel pnlBitContenido;
    private javax.swing.JPanel pnlBitFiltro;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlHAvanceArriba;
    private javax.swing.JPanel pnlHAvanceCab;
    private javax.swing.JPanel pnlHAvanceContenido;
    private javax.swing.JPanel pnlHCajas;
    private javax.swing.JPanel pnlHTiempoCampos;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHorasBotones;
    private javax.swing.JPanel pnlHorasCampos;
    private javax.swing.JPanel pnlHorasContenido;
    private javax.swing.JPanel pnlPestanas;
    private javax.swing.JPanel pnlResBuscar;
    private javax.swing.JPanel pnlResumenContenido;
    private javax.swing.JScrollPane spAlumnos;
    private javax.swing.JScrollPane spAsis;
    private javax.swing.JScrollPane spBit;
    private javax.swing.JScrollPane spHComentario;
    private javax.swing.JScrollPane spMes;
    private javax.swing.JScrollPane spResumen;
    private javax.swing.JPanel tabAlumnos;
    private javax.swing.JPanel tabAsistencias;
    private javax.swing.JPanel tabBitacora;
    private javax.swing.JPanel tabHoras;
    private javax.swing.JPanel tabReportes;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JPanel tarjetaAjuste;
    private javax.swing.JPanel tarjetaAlumnoForm;
    private javax.swing.JPanel tarjetaAlumnosLista;
    private javax.swing.JPanel tarjetaAsisLista;
    private javax.swing.JPanel tarjetaBitacora;
    private javax.swing.JPanel tarjetaHorasAvance;
    private javax.swing.JPanel tarjetaHorasForm;
    private javax.swing.JPanel tarjetaMes;
    private javax.swing.JPanel tarjetaResumen;
    private javax.swing.JTable tblAlumnos;
    private javax.swing.JTable tblAsis;
    private javax.swing.JTable tblBit;
    private javax.swing.JTable tblMes;
    private javax.swing.JTable tblResumen;
    private javax.swing.JToggleButton tglAlumnos;
    private javax.swing.JToggleButton tglAsistencias;
    private javax.swing.JToggleButton tglBitacora;
    private javax.swing.JToggleButton tglHoras;
    private javax.swing.JToggleButton tglReportes;
    private javax.swing.JTextField txtADesde;
    private javax.swing.JTextField txtAHasta;
    private javax.swing.JTextField txtAjComentario;
    private javax.swing.JTextField txtAjControl;
    private javax.swing.JTextField txtAjHoras;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtBControl;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtControl;
    private javax.swing.JTextArea txtHComentario;
    private javax.swing.JTextField txtHControl;
    private javax.swing.JTextField txtHHoras;
    private javax.swing.JTextField txtHMinutos;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtRBuscar;
    // End of variables declaration//GEN-END:variables
}
