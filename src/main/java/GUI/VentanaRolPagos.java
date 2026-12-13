package GUI;

import DP.EmpleadoXPago;
import DP.Pago;
import DP.Sesion;
import java.awt.BorderLayout;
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

/** Ventana para generar y consultar roles de pago mensuales (HU-08). */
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
    private JButton btnGestionarAjustes;
    private JButton btnRefrescar;
    private JButton btnCerrar;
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
                "Instrucción: Complete los campos requeridos del formulario de la opción seleccionada. Los campos con * son obligatorios."
        ), BorderLayout.NORTH);
        norte.add(crearPanelGeneracion(), BorderLayout.CENTER);

        add(norte, BorderLayout.NORTH);
        add(crearPanelTablas(), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelGeneracion() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Generación de Rol Mensual (Estado ABI)"));

        cmbAnio = new JComboBox<>(new Integer[]{2025, 2026, 2027});
        EstiloFormularioUtil.aplicarTamanoCampo(cmbAnio, 90);
        int anioActual = LocalDate.now().getYear();
        cmbAnio.setSelectedItem(anioActual);

        cmbMes = new JComboBox<>(MESES_COMBO);
        EstiloFormularioUtil.aplicarTamanoCampo(cmbMes, 150);
        int mesActual = LocalDate.now().getMonthValue();
        if (mesActual >= 1 && mesActual <= 12) {
            cmbMes.setSelectedIndex(mesActual - 1);
        }

        btnGenerarRol = new JButton("Generar Rol Mensual");
        btnGenerarRol.addActionListener(e -> generarRolMensual());

        panel.add(new JLabel("Año:"));
        panel.add(cmbAnio);
        panel.add(new JLabel("Mes:"));
        panel.add(cmbMes);
        panel.add(btnGenerarRol);

        return panel;
    }

    private JSplitPane crearPanelTablas() {
        modeloPagos = crearModeloNoEditable(new String[]{
            "Código", "Descripción", "Año", "Mes", "Empleados",
            "Total Ingresos", "Total Descuentos", "Neto a Depositar", "Estado"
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
        divisor.setDividerLocation(230);
        return divisor;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btnGestionarAjustes = new JButton("Gestionar Bonificaciones y Descuentos");
        btnGestionarAjustes.addActionListener(e -> abrirDialogoAjustes());

        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> cargarRolesDePago(obtenerIdPagoSeleccionado()));

        btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> cerrarVista());

        panel.add(btnGestionarAjustes);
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
        if (sesion == null) {
            bloquearControlesGeneracion();
            return;
        }
        String rol = sesion.getRolActivo();
        if ("rol_jefe".equalsIgnoreCase(rol)) {
            bloquearControlesGeneracion();
            JOptionPane.showMessageDialog(
                    this,
                    "Acceso denegado: el Jefe de TTHH no tiene permisos para generar roles de pago.",
                    "Acceso Denegado",
                    JOptionPane.WARNING_MESSAGE
            );
            cerrarVista();
            return;
        }
        if (!sesion.puedeGenerarRolPagos()) {
            bloquearControlesGeneracion();
        }
    }

    private void bloquearControlesGeneracion() {
        cmbAnio.setEnabled(false);
        cmbMes.setEnabled(false);
        btnGenerarRol.setEnabled(false);
    }

    private void generarRolMensual() {
        if (sesion == null || !sesion.puedeGenerarRolPagos()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No tiene permisos para generar roles de pago.",
                    "Acceso Denegado",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Integer anioSeleccionado = (Integer) cmbAnio.getSelectedItem();
        int mesSeleccionado = cmbMes.getSelectedIndex() + 1;
        if (anioSeleccionado == null || mesSeleccionado < 1 || mesSeleccionado > 12) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un año y mes válidos.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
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
            JOptionPane.showMessageDialog(
                    this,
                    "Rol de pagos generado correctamente en estado ABI (" + idGenerado + ").",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void cargarRolesDePago(String idSeleccionar) {
        pagosActuales.clear();
        detallesActuales.clear();
        modeloPagos.setRowCount(0);
        modeloDetalles.setRowCount(0);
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
                    p.getPaEstado()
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

    private void cargarDetalleSeleccionado() {
        String idPago = obtenerIdPagoSeleccionado();
        detallesActuales.clear();
        modeloDetalles.setRowCount(0);
        if (idPago == null || sesion == null || sesion.getConexionActiva() == null) {
            return;
        }

        try {
            List<EmpleadoXPago> detalles = EmpleadoXPago.consultarPorPagoDP(
                    sesion.getConexionActiva(),
                    idPago
            );
            detallesActuales.addAll(detalles);
            List<String> afectados = new ArrayList<>();
            for (EmpleadoXPago det : detalles) {
                boolean alerta = det.esDescuentoMayorAIngresos();
                String observacion = alerta ? "ALERTA: Descuentos > Ingresos" : "OK";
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

            if (!afectados.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Advertencia: los siguientes colaboradores tienen descuentos mayores a sus ingresos:\n"
                        + String.join("\n", afectados),
                        "Alerta de Descuentos",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Advertencia", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void abrirDialogoAjustes() {
        int filaPago = tblPagos.getSelectedRow();
        if (filaPago < 0 || filaPago >= pagosActuales.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol de pagos de la tabla superior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int filaDetalle = tblDetalles.getSelectedRow();
        if (filaDetalle < 0 || filaDetalle >= detallesActuales.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione un colaborador de la tabla inferior.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Pago pagoSeleccionado = pagosActuales.get(filaPago);
        EmpleadoXPago empleadoSeleccionado = detallesActuales.get(filaDetalle);
        new DialogoAjustesRol(
                SwingUtilities.getWindowAncestor(this),
                sesion,
                pagoSeleccionado,
                empleadoSeleccionado
        ).setVisible(true);
        cargarRolesDePago(pagoSeleccionado.getIdPago());
    }

    private void cerrarVista() {
        Container parent = getParent();
        if (parent != null) {
            parent.remove(this);
            parent.revalidate();
            parent.repaint();
        }
    }

    private String obtenerIdPagoSeleccionado() {
        int fila = tblPagos.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        Object valor = modeloPagos.getValueAt(fila, 0);
        return valor != null ? valor.toString().trim() : null;
    }

    private String formatearMoneda(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }
}
