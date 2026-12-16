package GUI;

import DP.EmpleadoXPago;
import DP.Pago;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import util.EstiloFormularioUtil;
import util.ManejadorErroresSQL;

/** Ventana integral para generación, ajustes, aprobación, pago, cierre y consulta de roles de pago (HU-08 a HU-13). */
public class VentanaRolPagos extends JPanel {

    private static final String[] MESES_COMBO = {
        "01 - Enero", "02 - Febrero", "03 - Marzo", "04 - Abril",
        "05 - Mayo", "06 - Junio", "07 - Julio", "08 - Agosto",
        "09 - Septiembre", "10 - Octubre", "11 - Noviembre", "12 - Diciembre"
    };

    private final Sesion sesion;
    private JComboBox<Integer> cmbAnio;
    private JComboBox<String> cmbMes;
    private JButton btnGenerarRol;
    private JButton btnCerrarPeriodo;
    private JButton btnGestionarAjustes;
    private JButton btnVerDetalleRol;
    private JButton btnAprobar;
    private JButton btnRevertir;
    private JButton btnAnular;
    private JButton btnRegistrarPago;
    private JButton btnRefrescar;
    private JButton btnCerrar;
    private JLabel lblInfoEstadoRol;

    private final List<Pago> pagosActuales = new ArrayList<>();
    private final List<EmpleadoXPago> detallesActuales = new ArrayList<>();
    private JTable tblPagos;
    private DefaultTableModel modeloPagos;
    private JTable tblDetalles;
    private DefaultTableModel modeloDetalles;

    public VentanaRolPagos(Sesion sesion) {
        this.sesion = sesion;
        inicializarComponentes();
        aplicarControlAcceso();
        cargarRolesDePago(null);
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.add(EstiloFormularioUtil.crearBannerInstruccion(
                "Instrucción: Seleccione el periodo o un rol de la tabla superior para generar, ajustar, aprobar, pagar o consultar el detalle."
        ), BorderLayout.NORTH);
        norte.add(crearPanelGeneracion(), BorderLayout.CENTER);

        lblInfoEstadoRol = new JLabel(" ");
        lblInfoEstadoRol.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblInfoEstadoRol.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        norte.add(lblInfoEstadoRol, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(crearPanelTablas(), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelGeneracion() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Periodo Mensual (Generación y Cierre)"));

        int anioActual = LocalDate.now().getYear();
        Integer[] anios = new Integer[5];
        for (int i = 0; i < anios.length; i++) {
            anios[i] = anioActual - 2 + i;
        }
        cmbAnio = new JComboBox<>(anios);
        EstiloFormularioUtil.aplicarTamanoCampo(cmbAnio, 90);
        cmbAnio.setSelectedItem(anioActual);

        cmbMes = new JComboBox<>(MESES_COMBO);
        EstiloFormularioUtil.aplicarTamanoCampo(cmbMes, 150);
        int mesActual = LocalDate.now().getMonthValue();
        if (mesActual >= 1 && mesActual <= 12) {
            cmbMes.setSelectedIndex(mesActual - 1);
        }

        btnGenerarRol = new JButton("Generar Rol Mensual");
        btnGenerarRol.addActionListener(e -> generarRolMensual());

        btnCerrarPeriodo = new JButton("Cerrar Periodo");
        btnCerrarPeriodo.addActionListener(e -> cerrarPeriodo());

        panel.add(new JLabel("Año:"));
        panel.add(cmbAnio);
        panel.add(new JLabel("Mes:"));
        panel.add(cmbMes);
        panel.add(btnGenerarRol);
        panel.add(btnCerrarPeriodo);

        return panel;
    }

    private JSplitPane crearPanelTablas() {
        modeloPagos = crearModeloNoEditable(new String[]{
            "Código", "Descripción", "Año", "Mes", "Empleados",
            "Total Ingresos", "Total Descuentos", "Neto a Depositar", "Estado", "Seguimiento"
        });
        tblPagos = new JTable(modeloPagos);
        tblPagos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPagos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    cargarDetalleSeleccionado();
                }
            }
        });

        JPanel panelSuperior = new JPanel(new BorderLayout(4, 4));
        JLabel lblCabeceras = new JLabel("Roles de Pago Generados");
        lblCabeceras.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelSuperior.add(lblCabeceras, BorderLayout.NORTH);
        panelSuperior.add(new JScrollPane(tblPagos), BorderLayout.CENTER);

        modeloDetalles = crearModeloNoEditable(new String[]{
            "Cód. Empleado", "Cédula", "Colaborador", "Sueldo Base",
            "Bonificaciones", "Total Ingresos", "Descuentos", "Neto a Depositar", "Observación"
        });
        tblDetalles = new JTable(modeloDetalles);
        tblDetalles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panelInferior = new JPanel(new BorderLayout(4, 4));
        JLabel lblDetalles = new JLabel("Detalle por Colaborador");
        lblDetalles.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelInferior.add(lblDetalles, BorderLayout.NORTH);
        panelInferior.add(new JScrollPane(tblDetalles), BorderLayout.CENTER);

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelSuperior, panelInferior);
        divisor.setResizeWeight(0.42);
        divisor.setDividerLocation(220);
        return divisor;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));

        btnGestionarAjustes = new JButton("Bonificaciones y Descuentos");
        btnGestionarAjustes.addActionListener(e -> abrirDialogoAjustes());

        btnVerDetalleRol = new JButton("Ver Rol Detallado / PDF");
        btnVerDetalleRol.addActionListener(e -> abrirDetalleRol());

        btnAprobar = new JButton("Aprobar Rol");
        btnAprobar.addActionListener(e -> aprobarRol());

        btnRevertir = new JButton("Revertir Rol");
        btnRevertir.addActionListener(e -> revertirRol());

        btnAnular = new JButton("Anular Rol");
        btnAnular.addActionListener(e -> anularRol());

        btnRegistrarPago = new JButton("Registrar Pago");
        btnRegistrarPago.addActionListener(e -> registrarPago());

        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> cargarRolesDePago(obtenerIdPagoSeleccionado()));

        btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> cerrarVista());

        panel.add(btnGestionarAjustes);
        panel.add(btnVerDetalleRol);
        panel.add(btnAprobar);
        panel.add(btnRevertir);
        panel.add(btnAnular);
        panel.add(btnRegistrarPago);
        panel.add(btnRefrescar);
        panel.add(btnCerrar);
        return panel;
    }

    private DefaultTableModel crearModeloNoEditable(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void aplicarControlAcceso() {
        boolean puedeGenerar = sesion != null && sesion.puedeGenerarRolPagos();
        boolean esJefe = sesion != null && sesion.puedeAprobarRolPagos();
        boolean puedeConsultar = sesion != null && sesion.puedeConsultarRolPagos();

        if (!puedeConsultar) {
            bloquearTodo();
            JOptionPane.showMessageDialog(
                    this,
                    "No tiene permisos para esta operación",
                    "Acceso Restringido",
                    JOptionPane.WARNING_MESSAGE
            );
            cerrarVista();
            return;
        }

        btnGenerarRol.setEnabled(puedeGenerar);
        btnGestionarAjustes.setEnabled(puedeGenerar);

        btnAprobar.setEnabled(esJefe);
        btnRevertir.setEnabled(esJefe);
        btnAnular.setEnabled(esJefe);
        btnRegistrarPago.setEnabled(esJefe);
        btnCerrarPeriodo.setEnabled(esJefe);

        cmbAnio.setEnabled(puedeGenerar || esJefe);
        cmbMes.setEnabled(puedeGenerar || esJefe);
        btnVerDetalleRol.setEnabled(true);
    }

    private void bloquearTodo() {
        cmbAnio.setEnabled(false);
        cmbMes.setEnabled(false);
        btnGenerarRol.setEnabled(false);
        btnCerrarPeriodo.setEnabled(false);
        btnGestionarAjustes.setEnabled(false);
        btnVerDetalleRol.setEnabled(false);
        btnAprobar.setEnabled(false);
        btnRevertir.setEnabled(false);
        btnAnular.setEnabled(false);
        btnRegistrarPago.setEnabled(false);
    }

    private void generarRolMensual() {
        if (sesion == null || !sesion.puedeGenerarRolPagos()) {
            mostrarSinPermisos();
            return;
        }

        Integer anioSeleccionado = (Integer) cmbAnio.getSelectedItem();
        int mesSeleccionado = cmbMes.getSelectedIndex() + 1;
        if (anioSeleccionado == null || mesSeleccionado < 1 || mesSeleccionado > 12) {
            JOptionPane.showMessageDialog(this, "Seleccione un año y mes válidos.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Pago nuevoPago = Pago.generarRolMensualDP(
                    sesion.getConexionActiva(),
                    anioSeleccionado,
                    mesSeleccionado
            );
            String idGenerado = nuevoPago != null ? nuevoPago.getIdPago() : null;
            cargarRolesDePago(idGenerado);
            String resumen = nuevoPago == null
                    ? "Rol de pagos generado correctamente en estado ABI."
                    : String.format(
                            Locale.US,
                            "Rol de pagos generado correctamente en estado ABI (%s).%nColaboradores incluidos: %d%nTotal neto a pagar: $%.2f",
                            idGenerado,
                            nuevoPago.getCantidadEmpleados(),
                            nuevoPago.getTotalNeto()
                    );
            JOptionPane.showMessageDialog(this, resumen, "Resumen de Generación", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Advertencia", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void aprobarRol() {
        if (sesion == null || !sesion.puedeAprobarRolPagos()) {
            mostrarSinPermisos();
            return;
        }
        Pago seleccionado = obtenerPagoSeleccionado();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol de pagos de la tabla superior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea aprobar el rol " + seleccionado.getIdPago() + " (" + seleccionado.getPaDescripcion() + ")?",
                "Confirmar Aprobación",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Pago actualizado = Pago.aprobarRolDP(
                    sesion.getConexionActiva(),
                    seleccionado.getIdPago(),
                    sesion.getUsuario()
            );
            cargarRolesDePago(actualizado.getIdPago());
            JOptionPane.showMessageDialog(
                    this,
                    "Rol aprobado correctamente (estado APR) por " + actualizado.getPaUsuarioAprobacion()
                    + " el " + actualizado.getPaFechaAprobacion() + ".",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Advertencia", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void revertirRol() {
        if (sesion == null || !sesion.puedeAprobarRolPagos()) {
            mostrarSinPermisos();
            return;
        }
        Pago seleccionado = obtenerPagoSeleccionado();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol de pagos de la tabla superior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String motivo = JOptionPane.showInputDialog(
                this,
                "Indique el motivo de reversión para el rol " + seleccionado.getIdPago() + ":",
                "Revertir Rol Aprobado",
                JOptionPane.QUESTION_MESSAGE
        );
        if (motivo == null) {
            return;
        }
        try {
            Pago actualizado = Pago.revertirRolDP(
                    sesion.getConexionActiva(),
                    seleccionado.getIdPago(),
                    motivo
            );
            cargarRolesDePago(actualizado.getIdPago());
            JOptionPane.showMessageDialog(
                    this,
                    "El rol volvió a estado ABI con el motivo registrado.",
                    "Rol Revertido",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Advertencia", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void anularRol() {
        if (sesion == null || !sesion.puedeAprobarRolPagos()) {
            mostrarSinPermisos();
            return;
        }
        Pago seleccionado = obtenerPagoSeleccionado();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol de pagos de la tabla superior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea anular el rol " + seleccionado.getIdPago() + "? Una vez anulado (ANU) no podrá modificarse.",
                "Confirmar Anulación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Pago actualizado = Pago.anularRolDP(sesion.getConexionActiva(), seleccionado.getIdPago());
            cargarRolesDePago(actualizado.getIdPago());
            JOptionPane.showMessageDialog(this, "Rol anulado correctamente (estado ANU).", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Advertencia", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void registrarPago() {
        if (sesion == null || !sesion.puedeRegistrarPagoYCerrar()) {
            mostrarSinPermisos();
            return;
        }
        Pago seleccionado = obtenerPagoSeleccionado();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol de pagos de la tabla superior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("ABI".equalsIgnoreCase(seleccionado.getPaEstado())) {
            JOptionPane.showMessageDialog(this, "El rol debe estar aprobado", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!"APR".equalsIgnoreCase(seleccionado.getPaEstado())) {
            JOptionPane.showMessageDialog(this, "Solo se puede registrar el pago de roles en estado aprobado (APR).", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DialogoRegistrarPago dialogo = new DialogoRegistrarPago(
                SwingUtilities.getWindowAncestor(this),
                seleccionado.getIdPago(),
                seleccionado.getPaDescripcion()
        );
        dialogo.setVisible(true);
        if (!dialogo.isConfirmado()) {
            return;
        }
        try {
            Pago actualizado = Pago.registrarPagoDP(
                    sesion.getConexionActiva(),
                    seleccionado.getIdPago(),
                    dialogo.getFechaPago(),
                    dialogo.getCuentaDestino()
            );
            cargarRolesDePago(actualizado.getIdPago());
            JOptionPane.showMessageDialog(
                    this,
                    "Pago registrado correctamente. El rol quedó completado (estado PAG).",
                    "Pago Completado",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Advertencia", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void cerrarPeriodo() {
        if (sesion == null || !sesion.puedeRegistrarPagoYCerrar()) {
            mostrarSinPermisos();
            return;
        }
        Integer anioSeleccionado = (Integer) cmbAnio.getSelectedItem();
        int mesSeleccionado = cmbMes.getSelectedIndex() + 1;
        if (anioSeleccionado == null || mesSeleccionado < 1 || mesSeleccionado > 12) {
            JOptionPane.showMessageDialog(this, "Seleccione un año y mes válidos.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea cerrar el periodo " + Pago.obtenerNombreMes(mesSeleccionado) + " " + anioSeleccionado
                + "? No se permitirán más cambios en ese mes.",
                "Confirmar Cierre de Periodo",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Pago.cerrarPeriodoDP(sesion.getConexionActiva(), anioSeleccionado, mesSeleccionado);
            cargarRolesDePago(obtenerIdPagoSeleccionado());
            JOptionPane.showMessageDialog(
                    this,
                    "Periodo cerrado correctamente. No se admiten modificaciones adicionales en ese mes.",
                    "Cierre Exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Roles Pendientes / Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void cargarRolesDePago(String idSeleccionar) {
        pagosActuales.clear();
        detallesActuales.clear();
        modeloPagos.setRowCount(0);
        modeloDetalles.setRowCount(0);
        actualizarBannerEstado(null);
        if (sesion == null || sesion.getConexionActiva() == null) {
            return;
        }

        try {
            List<Pago> pagos = Pago.consultarTodosDP(sesion.getConexionActiva());
            pagosActuales.addAll(pagos);
            int filaASeleccionar = -1;
            for (int i = 0; i < pagos.size(); i++) {
                Pago p = pagos.get(i);
                double totalIngresos = p.getTotalSueldos() + p.getTotalBonificaciones();
                modeloPagos.addRow(new Object[]{
                    p.getIdPago(),
                    p.getPaDescripcion(),
                    p.getPaAnio(),
                    p.getPaMes(),
                    p.getCantidadEmpleados(),
                    formatearMoneda(totalIngresos),
                    formatearMoneda(p.getTotalDescuentos()),
                    formatearMoneda(p.getTotalNeto()),
                    p.getPaEstado(),
                    construirSeguimiento(p)
                });
                if (idSeleccionar != null && idSeleccionar.equalsIgnoreCase(p.getIdPago())) {
                    filaASeleccionar = i;
                }
            }

            if (filaASeleccionar >= 0) {
                tblPagos.setRowSelectionInterval(filaASeleccionar, filaASeleccionar);
            } else if (modeloPagos.getRowCount() > 0) {
                tblPagos.setRowSelectionInterval(0, 0);
            }
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private String construirSeguimiento(Pago p) {
        if (p.isPaCerrado() || "CER".equals(p.getPaEstado())) {
            return "Periodo cerrado" + (p.getPaFechaPago() != null ? " | Pagado " + p.getPaFechaPago() : "");
        }
        if ("PAG".equals(p.getPaEstado())) {
            return "Completado: " + (p.getPaFechaPago() != null ? p.getPaFechaPago() : "")
                    + " (" + p.getPaCuentaDestino() + ")";
        }
        if ("APR".equals(p.getPaEstado())) {
            return "Aprobado por " + p.getPaUsuarioAprobacion()
                    + (p.getPaFechaAprobacion() != null ? " (" + p.getPaFechaAprobacion() + ")" : "");
        }
        if ("ABI".equals(p.getPaEstado()) && !p.getPaMotivoReversion().isEmpty()) {
            return "Revertido: " + p.getPaMotivoReversion();
        }
        if ("ANU".equals(p.getPaEstado())) {
            return "Anulado";
        }
        return "Abierto para ajustes";
    }

    private void actualizarBannerEstado(Pago p) {
        if (p == null) {
            lblInfoEstadoRol.setText(" ");
            lblInfoEstadoRol.setOpaque(false);
            return;
        }
        if ("ABI".equals(p.getPaEstado()) && !p.getPaMotivoReversion().isEmpty()) {
            lblInfoEstadoRol.setText("Motivo de reversión (" + p.getIdPago() + "): " + p.getPaMotivoReversion());
            lblInfoEstadoRol.setOpaque(true);
            lblInfoEstadoRol.setBackground(new Color(255, 244, 229));
            lblInfoEstadoRol.setForeground(new Color(140, 70, 0));
        } else if (p.isPaCerrado() || "CER".equals(p.getPaEstado())) {
            lblInfoEstadoRol.setText("Periodo cerrado (" + p.getPaMes() + " " + p.getPaAnio() + "): no se permiten modificaciones.");
            lblInfoEstadoRol.setOpaque(true);
            lblInfoEstadoRol.setBackground(new Color(236, 240, 245));
            lblInfoEstadoRol.setForeground(new Color(55, 65, 81));
        } else {
            lblInfoEstadoRol.setText("Estado del rol " + p.getIdPago() + ": " + p.getPaEstado() + " | " + construirSeguimiento(p));
            lblInfoEstadoRol.setOpaque(false);
            lblInfoEstadoRol.setForeground(new Color(30, 58, 95));
        }
    }

    private void cargarDetalleSeleccionado() {
        Pago pagoSeleccionado = obtenerPagoSeleccionado();
        actualizarBannerEstado(pagoSeleccionado);
        detallesActuales.clear();
        modeloDetalles.setRowCount(0);
        if (pagoSeleccionado == null || sesion == null || sesion.getConexionActiva() == null) {
            return;
        }

        try {
            List<EmpleadoXPago> detalles = EmpleadoXPago.consultarPorPagoDP(
                    sesion.getConexionActiva(),
                    pagoSeleccionado.getIdPago()
            );
            detallesActuales.addAll(detalles);
            List<String> afectados = new ArrayList<>();
            for (EmpleadoXPago det : detalles) {
                boolean alerta = det.esDescuentoMayorAIngresos();
                String observacion = alerta ? "ALERTA: Descuentos > Ingresos" : det.getEpEstado();
                if (alerta) {
                    afectados.add("- " + det.getIdEmpleado() + " (" + det.getNombreCompletoEmpleado() + ")");
                }
                modeloDetalles.addRow(new Object[]{
                    det.getIdEmpleado(),
                    det.getCedulaEmpleado(),
                    det.getNombreCompletoEmpleado(),
                    formatearMoneda(det.getEpSueldo()),
                    formatearMoneda(det.getEpBonificaciones()),
                    formatearMoneda(det.getTotalIngresos()),
                    formatearMoneda(det.getEpDescuentos()),
                    formatearMoneda(det.getEpValorNeto()),
                    observacion
                });
            }

            if (!afectados.isEmpty() && "ABI".equalsIgnoreCase(pagoSeleccionado.getPaEstado())) {
                lblInfoEstadoRol.setText("ALERTA (" + pagoSeleccionado.getIdPago() + "): "
                        + afectados.size() + " colaborador(es) con descuentos > ingresos. Revise la columna Observación.");
                lblInfoEstadoRol.setOpaque(true);
                lblInfoEstadoRol.setBackground(new Color(255, 235, 238));
                lblInfoEstadoRol.setForeground(new Color(175, 40, 30));
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Advertencia", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void abrirDialogoAjustes() {
        Pago pagoSeleccionado = obtenerPagoSeleccionado();
        if (pagoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol de pagos de la tabla superior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        EmpleadoXPago empleadoSeleccionado = obtenerDetalleSeleccionado();
        if (empleadoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un colaborador de la tabla inferior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new DialogoAjustesRol(
                SwingUtilities.getWindowAncestor(this),
                sesion,
                pagoSeleccionado,
                empleadoSeleccionado
        ).setVisible(true);
        cargarRolesDePago(pagoSeleccionado.getIdPago());
    }

    private void abrirDetalleRol() {
        Pago pagoSeleccionado = obtenerPagoSeleccionado();
        if (pagoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol de pagos de la tabla superior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        EmpleadoXPago empleadoSeleccionado = obtenerDetalleSeleccionado();
        if (empleadoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un colaborador de la tabla inferior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new DialogoDetalleRol(
                SwingUtilities.getWindowAncestor(this),
                sesion,
                pagoSeleccionado,
                empleadoSeleccionado
        ).setVisible(true);
    }

    private void mostrarSinPermisos() {
        JOptionPane.showMessageDialog(
                this,
                "No tiene permisos para esta operación",
                "Acceso Denegado",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void cerrarVista() {
        Container parent = getParent();
        if (parent != null) {
            parent.remove(this);
            parent.revalidate();
            parent.repaint();
        }
    }

    private Pago obtenerPagoSeleccionado() {
        int fila = tblPagos.getSelectedRow();
        if (fila < 0 || fila >= pagosActuales.size()) {
            return null;
        }
        return pagosActuales.get(tblPagos.convertRowIndexToModel(fila));
    }

    private EmpleadoXPago obtenerDetalleSeleccionado() {
        int fila = tblDetalles.getSelectedRow();
        if (fila < 0 || fila >= detallesActuales.size()) {
            return null;
        }
        return detallesActuales.get(tblDetalles.convertRowIndexToModel(fila));
    }

    private String obtenerIdPagoSeleccionado() {
        Pago pago = obtenerPagoSeleccionado();
        return pago != null ? pago.getIdPago() : null;
    }

    private String formatearMoneda(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }
}
