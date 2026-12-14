package com.mycompany.servicio;

public class Vista_supervisor extends javax.swing.JFrame {

    public Vista_supervisor() {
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
        Estilo.pestanas(tabs, tglHoy, tglAsistencias, tglAlertas);

        Estilo.gaps(pnlCuerpo, 0, 16);
        Estilo.gaps(pnlPestanas, 10, 0);
        Estilo.gaps(tabHoy, 20, 0);
        Estilo.gaps(pnlHoyContenido, 0, 10);
        Estilo.gaps(pnlAlumnosBuscar, 10, 4);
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
        Estilo.gaps(pnlAlertasContenido, 0, 10);
        Estilo.gaps(pnlAlertasPie, 10, 4);

        Estilo.tarjeta(tarjetaPresentes, lblTituloPresentes);
        Estilo.tarjeta(tarjetaHoy, lblTituloHoy);
        Estilo.tarjeta(tarjetaAsisLista, lblTituloAsisLista);
        Estilo.tarjeta(tarjetaAjuste, lblTituloAjuste);
        Estilo.tarjeta(tarjetaAlertas, lblTituloAlertas);

        Estilo.etiqueta(lblAlumnosEstado, Estilo.PEQUENA, Estilo.TEXTO_SUAVE);

        int[] anchos = {90, 190, 80, 80, 60, 95, 80, 80, 95};
        for (int i = 0; i < anchos.length; i++) {
            tblAlumnos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        Estilo.etiqueta(lblAlertasAyuda, Estilo.PEQUENA, Estilo.TEXTO_SUAVE);

        Estilo.etiqueta(lblAlertaVerAyuda, Estilo.NEGRITA, Estilo.PRIMARIO);

        Estilo.footer(getContentPane(), "Servicio Social · Control de asistencia");
        Estilo.pantallaCompleta(this);   // ocupa toda la pantalla (sin controles de ventana)
    }

    private final Conexion db = new Conexion();

    private java.util.List<Long> alertaIds = new java.util.ArrayList<Long>();
    private boolean cargando;
    private javax.swing.Timer reloj;

    private void conectarEventos() {

        btnAFiltrar.addActionListener(e -> cargarAsistencias());
        btnAVerTodos.addActionListener(e -> verTodasAsistencias());
        tblAsis.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarAsistencia();
            }
        });

        Calendario.vincular(txtADesde, btnADesde, null);
        Calendario.vincular(txtAHasta, btnAHasta, null);

        btnBuscar.addActionListener(e -> cargarAlumnos(false));
        txtBuscar.addActionListener(e -> cargarAlumnos(false));
        btnVerTodos.addActionListener(e -> {
            txtBuscar.setText("");
            cargarAlumnos(false);
        });
        tblAlumnos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarAlumno();
            }
        });

        btnAjAplicar.addActionListener(e -> aplicarAjuste());
        btnAjLimpiar.addActionListener(e -> limpiarAjuste());

        btnAlertaVer.addActionListener(e -> verAlerta());

        tglHoy.addActionListener(e -> cargarHoy(false));
        tglAsistencias.addActionListener(e -> cargarAsistencias());
        tglAlertas.addActionListener(e -> cargarAlertas());

        btnSalir.addActionListener(e -> volverAlLogin());

        reloj = new javax.swing.Timer(60000, e -> {
            if (tglHoy.isSelected()) {
                cargarHoy(true);
            }
        });
        reloj.start();
    }

    private void iniciar() {
        cargarHoy(false);
    }

    private void volverAlLogin() {
        reloj.stop();
        dispose();
        Acceso.cerrar();
        new Vista_login().setVisible(true);
    }

    private void cargarHoy(boolean silencioso) {
        try {
            Util.llenar(tblPresentes, db.presentesAhora());
            cargarAlumnos(silencioso);
        } catch (java.sql.SQLException ex) {
            if (!silencioso) {
                Util.error(this, ex);
            }
        }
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

    private void cargarAlumnos(boolean silencioso) {
        int fila = tblAlumnos.getSelectedRow();
        Object elegido = fila >= 0 ? tblAlumnos.getValueAt(fila, 0) : null;
        try {
            java.util.List<Object[]> filas = db.consultarHoy(txtBuscar.getText());
            cargando = true;
            Util.llenar(tblAlumnos, filas);
            if (elegido != null) {
                for (int i = 0; i < filas.size(); i++) {
                    if (elegido.equals(filas.get(i)[0])) {
                        tblAlumnos.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            }
            int enServicio = 0;
            int conSesion = 0;
            for (Object[] f : filas) {
                if ("Sí".equals(f[8])) {
                    enServicio++;
                }
                if (!"".equals(f[2])) {
                    conSesion++;
                }
            }
            lblAlumnosEstado.setText(filas.size() + (filas.size() == 1 ? " alumno" : " alumnos") + " · "
                    + enServicio + " en servicio · " + conSesion + " con sesión hoy");
        } catch (java.sql.SQLException ex) {
            if (!silencioso) {
                Util.error(this, ex);
            }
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
            return;
        }
        txtAjControl.setText(String.valueOf(tblAlumnos.getValueAt(fila, 0)));
    }

    private void aplicarAjuste() {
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
            limpiarAjuste();
            cargarAlumnos(false);
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void limpiarAjuste() {
        txtAjHoras.setText("");
        txtAjComentario.setText("");
        cmbAjTipo.setSelectedIndex(0);
    }

    private void cargarAlertas() {
        try {
            java.util.List<Object[]> datos = db.alertas();
            java.util.List<Object[]> filas = new java.util.ArrayList<Object[]>();
            alertaIds.clear();
            for (Object[] d : datos) {
                alertaIds.add((Long) d[0]);
                filas.add(new Object[]{d[1], d[2], d[3], d[4], d[5]});
            }
            Util.llenar(tblAlertas, filas);
        } catch (java.sql.SQLException ex) {
            Util.error(this, ex);
        }
    }

    private void verAlerta() {
        int fila = tblAlertas.getSelectedRow();
        if (fila < 0 || fila >= alertaIds.size()) {
            Util.aviso(this, "Selecciona primero una alerta.");
            return;
        }
        long id = alertaIds.get(fila);
        txtADesde.setText("");
        txtAHasta.setText("");
        chkAAbiertas.setSelected(false);
        tglAsistencias.doClick();
        Util.seleccionarPorId(tblAsis, id);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblHeaderTitulo = new javax.swing.JLabel();
        btnSalir = new javax.swing.JButton();
        pnlCuerpo = new javax.swing.JPanel();
        pnlPestanas = new javax.swing.JPanel();
        tglHoy = new javax.swing.JToggleButton();
        tglAsistencias = new javax.swing.JToggleButton();
        tglAlertas = new javax.swing.JToggleButton();
        tabs = new javax.swing.JTabbedPane();
        tabHoy = new javax.swing.JPanel();
        tarjetaPresentes = new javax.swing.JPanel();
        lblTituloPresentes = new javax.swing.JLabel();
        spPresentes = new javax.swing.JScrollPane();
        tblPresentes = new javax.swing.JTable();
        tarjetaHoy = new javax.swing.JPanel();
        lblTituloHoy = new javax.swing.JLabel();
        pnlHoyContenido = new javax.swing.JPanel();
        pnlAlumnosBuscar = new javax.swing.JPanel();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnVerTodos = new javax.swing.JButton();
        spAlumnos = new javax.swing.JScrollPane();
        tblAlumnos = new javax.swing.JTable();
        lblAlumnosEstado = new javax.swing.JLabel();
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
        tabAlertas = new javax.swing.JPanel();
        tarjetaAlertas = new javax.swing.JPanel();
        lblTituloAlertas = new javax.swing.JLabel();
        pnlAlertasContenido = new javax.swing.JPanel();
        lblAlertasAyuda = new javax.swing.JLabel();
        spAlertas = new javax.swing.JScrollPane();
        tblAlertas = new javax.swing.JTable();
        pnlAlertasPie = new javax.swing.JPanel();
        lblAlertaVerAyuda = new javax.swing.JLabel();
        btnAlertaVer = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Servicio Social - Supervisor");
        setUndecorated(true);
        getContentPane().setLayout(new java.awt.BorderLayout());

        pnlHeader.setLayout(new java.awt.BorderLayout());
        lblHeaderTitulo.setText("Panel del supervisor");
        pnlHeader.add(lblHeaderTitulo, java.awt.BorderLayout.WEST);

        btnSalir.setText("Cerrar sesión");
        pnlHeader.add(btnSalir, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCuerpo.setLayout(new java.awt.BorderLayout());
        pnlCuerpo.setPreferredSize(new java.awt.Dimension(1180, 640));
        pnlPestanas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        tglHoy.setText("Hoy");
        pnlPestanas.add(tglHoy);

        tglAsistencias.setText("Asistencias");
        pnlPestanas.add(tglAsistencias);

        tglAlertas.setText("Alertas");
        pnlPestanas.add(tglAlertas);

        pnlCuerpo.add(pnlPestanas, java.awt.BorderLayout.NORTH);

        tabHoy.setLayout(new java.awt.BorderLayout());
        tarjetaPresentes.setLayout(new java.awt.BorderLayout());
        tarjetaPresentes.setPreferredSize(new java.awt.Dimension(370, 400));
        lblTituloPresentes.setText("Presentes ahora");
        tarjetaPresentes.add(lblTituloPresentes, java.awt.BorderLayout.NORTH);

        tblPresentes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Alumno",
            "Entrada",
            "Tiempo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spPresentes.setViewportView(tblPresentes);

        tarjetaPresentes.add(spPresentes, java.awt.BorderLayout.CENTER);

        tabHoy.add(tarjetaPresentes, java.awt.BorderLayout.WEST);

        tarjetaHoy.setLayout(new java.awt.BorderLayout());
        lblTituloHoy.setText("Sesiones de hoy y avance de los alumnos");
        tarjetaHoy.add(lblTituloHoy, java.awt.BorderLayout.NORTH);

        pnlHoyContenido.setLayout(new java.awt.BorderLayout());
        pnlAlumnosBuscar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        txtBuscar.setColumns(18);
        pnlAlumnosBuscar.add(txtBuscar);

        btnBuscar.setText("Consultar");
        pnlAlumnosBuscar.add(btnBuscar);

        btnVerTodos.setText("Ver todos");
        pnlAlumnosBuscar.add(btnVerTodos);

        pnlHoyContenido.add(pnlAlumnosBuscar, java.awt.BorderLayout.NORTH);

        tblAlumnos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "No. control",
            "Alumno",
            "Entrada",
            "Salida",
            "Hoy",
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
        spAlumnos.setViewportView(tblAlumnos);

        pnlHoyContenido.add(spAlumnos, java.awt.BorderLayout.CENTER);

        lblAlumnosEstado.setText("0 alumnos");
        pnlHoyContenido.add(lblAlumnosEstado, java.awt.BorderLayout.SOUTH);

        tarjetaHoy.add(pnlHoyContenido, java.awt.BorderLayout.CENTER);

        tabHoy.add(tarjetaHoy, java.awt.BorderLayout.CENTER);

        tabs.addTab("Hoy", tabHoy);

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

        tabAlertas.setLayout(new java.awt.BorderLayout());
        tarjetaAlertas.setLayout(new java.awt.BorderLayout());
        lblTituloAlertas.setText("Alertas");
        tarjetaAlertas.add(lblTituloAlertas, java.awt.BorderLayout.NORTH);

        pnlAlertasContenido.setLayout(new java.awt.BorderLayout());
        lblAlertasAyuda.setText("Cierres automáticos (el alumno no marcó salida) y sesiones abiertas por más de 4 horas. Revísalos en la pestaña Asistencias.");
        pnlAlertasContenido.add(lblAlertasAyuda, java.awt.BorderLayout.NORTH);

        tblAlertas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Tipo",
            "No. control",
            "Alumno",
            "Entrada",
            "Detalle"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spAlertas.setViewportView(tblAlertas);

        pnlAlertasContenido.add(spAlertas, java.awt.BorderLayout.CENTER);

        pnlAlertasPie.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        lblAlertaVerAyuda.setText("Selecciona una alerta de la tabla y presiona «Ver en Asistencias» para abrir esa sesión y corregir su hora de salida.");
        pnlAlertasPie.add(lblAlertaVerAyuda);

        btnAlertaVer.setText("Ver en Asistencias");
        pnlAlertasPie.add(btnAlertaVer);

        pnlAlertasContenido.add(pnlAlertasPie, java.awt.BorderLayout.SOUTH);

        tarjetaAlertas.add(pnlAlertasContenido, java.awt.BorderLayout.CENTER);

        tabAlertas.add(tarjetaAlertas, java.awt.BorderLayout.CENTER);

        tabs.addTab("Alertas", tabAlertas);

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
    private javax.swing.JButton btnAlertaVer;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnVerTodos;
    private javax.swing.JCheckBox chkAAbiertas;
    private javax.swing.JComboBox<String> cmbAjTipo;
    private javax.swing.JPanel grpAjComentario;
    private javax.swing.JPanel grpAjControl;
    private javax.swing.JPanel grpAjTiempo;
    private javax.swing.JPanel grpAjTipo;
    private javax.swing.JLabel lblADesde;
    private javax.swing.JLabel lblAHasta;
    private javax.swing.JLabel lblAjH;
    private javax.swing.JLabel lblAlertaVerAyuda;
    private javax.swing.JLabel lblAlertasAyuda;
    private javax.swing.JLabel lblAlumnosEstado;
    private javax.swing.JLabel lblEtqAjComentario;
    private javax.swing.JLabel lblEtqAjControl;
    private javax.swing.JLabel lblEtqAjTiempo;
    private javax.swing.JLabel lblEtqAjTipo;
    private javax.swing.JLabel lblHeaderTitulo;
    private javax.swing.JLabel lblTituloAjuste;
    private javax.swing.JLabel lblTituloAlertas;
    private javax.swing.JLabel lblTituloAsisLista;
    private javax.swing.JLabel lblTituloHoy;
    private javax.swing.JLabel lblTituloPresentes;
    private javax.swing.JPanel pnlAjBotones;
    private javax.swing.JPanel pnlAjContenido;
    private javax.swing.JPanel pnlAjFila;
    private javax.swing.JPanel pnlAjTiempoCampos;
    private javax.swing.JPanel pnlAlertasContenido;
    private javax.swing.JPanel pnlAlertasPie;
    private javax.swing.JPanel pnlAlumnosBuscar;
    private javax.swing.JPanel pnlAsisContenido;
    private javax.swing.JPanel pnlAsisFiltro;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHoyContenido;
    private javax.swing.JPanel pnlPestanas;
    private javax.swing.JScrollPane spAlertas;
    private javax.swing.JScrollPane spAlumnos;
    private javax.swing.JScrollPane spAsis;
    private javax.swing.JScrollPane spPresentes;
    private javax.swing.JPanel tabAlertas;
    private javax.swing.JPanel tabAsistencias;
    private javax.swing.JPanel tabHoy;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JPanel tarjetaAjuste;
    private javax.swing.JPanel tarjetaAlertas;
    private javax.swing.JPanel tarjetaAsisLista;
    private javax.swing.JPanel tarjetaHoy;
    private javax.swing.JPanel tarjetaPresentes;
    private javax.swing.JTable tblAlertas;
    private javax.swing.JTable tblAlumnos;
    private javax.swing.JTable tblAsis;
    private javax.swing.JTable tblPresentes;
    private javax.swing.JToggleButton tglAlertas;
    private javax.swing.JToggleButton tglAsistencias;
    private javax.swing.JToggleButton tglHoy;
    private javax.swing.JTextField txtADesde;
    private javax.swing.JTextField txtAHasta;
    private javax.swing.JTextField txtAjComentario;
    private javax.swing.JTextField txtAjControl;
    private javax.swing.JTextField txtAjHoras;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
