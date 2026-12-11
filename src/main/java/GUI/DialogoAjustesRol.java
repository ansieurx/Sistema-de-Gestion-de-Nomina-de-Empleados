package GUI;

import DP.Bonificacion;
import DP.BonificacionXEmpleado;
import DP.Descuento;
import DP.DescuentoXEmpleado;
import DP.EmpleadoXPago;
import DP.Pago;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import util.ManejadorErroresSQL;

/** Subdiálogo modal para gestionar bonificaciones y descuentos del catálogo sobre un rol (HU-09). */
public class DialogoAjustesRol extends JDialog {

    private final Sesion sesion;
    private final Pago pagoSeleccionado;
    private EmpleadoXPago detalleEmpleado;
    private final boolean puedeEditar;
    private final String estadoRol;

    private final JLabel lblSueldoBase = new JLabel();
    private final JLabel lblTotalIngresos = new JLabel();
    private final JLabel lblTotalDescuentos = new JLabel();
    private final JLabel lblNetoDepositar = new JLabel();
    private final JLabel lblAlerta = new JLabel();
    private PanelAjuste panelBonificaciones;
    private PanelAjuste panelDescuentos;

    public DialogoAjustesRol(Frame owner, Sesion sesion, Pago pagoSeleccionado, EmpleadoXPago detalleEmpleado) {
        super(owner, "Bonificaciones y Descuentos - " + detalleEmpleado.getNombreCompletoEmpleado(), true);
        this.sesion = sesion;
        this.pagoSeleccionado = pagoSeleccionado;
        this.detalleEmpleado = detalleEmpleado;
        this.estadoRol = pagoSeleccionado.getPaEstado() != null ? pagoSeleccionado.getPaEstado().trim() : "";
        this.puedeEditar = sesion != null && sesion.puedeGenerarRolPagos() && "ABI".equalsIgnoreCase(estadoRol);

        setSize(900, 620);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        construirInterfaz();
        actualizarCabeceraResumen();
        recargarDatos();
    }

    private void construirInterfaz() {
        JPanel principal = new JPanel(new BorderLayout(8, 8));
        principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        principal.add(crearPanelCabecera(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        panelBonificaciones = new PanelAjuste(true);
        panelDescuentos = new PanelAjuste(false);
        pestanas.addTab("Bonificaciones del Colaborador", panelBonificaciones);
        pestanas.addTab("Descuentos del Colaborador", panelDescuentos);
        principal.add(pestanas, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        pie.add(btnCerrar);
        principal.add(pie, BorderLayout.SOUTH);

        setContentPane(principal);
    }

    private JPanel crearPanelCabecera() {
        JPanel contenedor = new JPanel(new BorderLayout(6, 6));
        JPanel datos = new JPanel(new GridLayout(0, 4, 8, 4));
        datos.setBorder(BorderFactory.createTitledBorder("Resumen del Colaborador en el Rol"));

        datos.add(new JLabel("Periodo:"));
        datos.add(new JLabel(pagoSeleccionado.getIdPago() + " (" + pagoSeleccionado.getPaMes()
                + " " + pagoSeleccionado.getPaAnio() + ")"));
        datos.add(new JLabel("Estado del Rol:"));
        datos.add(new JLabel(estadoRol));

        datos.add(new JLabel("Colaborador:"));
        datos.add(new JLabel(detalleEmpleado.getCedulaEmpleado() + " - "
                + detalleEmpleado.getNombreCompletoEmpleado()));
        datos.add(new JLabel("Sueldo Base:"));
        datos.add(lblSueldoBase);

        datos.add(new JLabel("Total Ingresos:"));
        datos.add(lblTotalIngresos);
        datos.add(new JLabel("Total Descuentos:"));
        datos.add(lblTotalDescuentos);

        datos.add(new JLabel("Neto a Depositar:"));
        lblNetoDepositar.setFont(new Font("SansSerif", Font.BOLD, 12));
        datos.add(lblNetoDepositar);
        lblAlerta.setForeground(new Color(180, 0, 0));
        lblAlerta.setFont(new Font("SansSerif", Font.BOLD, 12));
        datos.add(new JLabel("Estado Neto:"));
        datos.add(lblAlerta);

        contenedor.add(datos, BorderLayout.CENTER);

        if (!puedeEditar) {
            JLabel banner = new JLabel("Modo solo lectura: el rol se encuentra en estado "
                    + estadoRol + " y no admite modificaciones.");
            banner.setOpaque(true);
            banner.setBackground(new Color(255, 243, 205));
            banner.setForeground(new Color(133, 100, 4));
            banner.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            contenedor.add(banner, BorderLayout.SOUTH);
        }
        return contenedor;
    }

    private void actualizarCabeceraResumen() {
        lblSueldoBase.setText(formatear(detalleEmpleado.getEpSueldo()));
        lblTotalIngresos.setText(formatear(detalleEmpleado.getTotalIngresos()));
        lblTotalDescuentos.setText(formatear(detalleEmpleado.getEpDescuentos()));
        lblNetoDepositar.setText(formatear(detalleEmpleado.getEpValorNeto()));
        if (detalleEmpleado.esDescuentoMayorAIngresos()) {
            lblAlerta.setText("ALERTA: Descuentos > Ingresos");
        } else {
            lblAlerta.setText("OK");
        }
    }

    private void recargarDatos() {
        panelBonificaciones.cargarCatalogo();
        panelDescuentos.cargarCatalogo();
        panelBonificaciones.cargarAsignados();
        panelDescuentos.cargarAsignados();
        actualizarDetalleDesdeBD();
    }

    private void actualizarDetalleDesdeBD() {
        if (sesion == null || sesion.getConexionActiva() == null) {
            return;
        }
        try {
            List<EmpleadoXPago> lista = EmpleadoXPago.consultarPorPagoDP(
                    sesion.getConexionActiva(), pagoSeleccionado.getIdPago());
            for (EmpleadoXPago det : lista) {
                if (detalleEmpleado.getIdEmpleado().equalsIgnoreCase(det.getIdEmpleado())) {
                    this.detalleEmpleado = det;
                    break;
                }
            }
            actualizarCabeceraResumen();
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private String formatear(double valor) {
        return String.format(Locale.US, "$ %.2f", valor);
    }

    /** Panel reutilizable para gestionar bonificaciones o descuentos asignados al colaborador. */
    private class PanelAjuste extends JPanel {

        private final boolean esBonificacion;
        private final JComboBox<Object> cmbConcepto = new JComboBox<>();
        private final JTextField txtValor = new JTextField(10);
        private final JTextField txtObservacion = new JTextField(18);
        private final JButton btnAgregar;
        private final JButton btnQuitar;
        private final Map<String, String> observaciones = new HashMap<>();
        private final DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Código", "Concepto", "Fecha", "Valor", "Observación"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        private final JTable tabla = new JTable(modelo);

        PanelAjuste(boolean esBonificacion) {
            super(new BorderLayout(8, 8));
            this.esBonificacion = esBonificacion;
            this.btnAgregar = new JButton(esBonificacion ? "Agregar Bonificación" : "Agregar Descuento");
            this.btnQuitar = new JButton(esBonificacion ? "Quitar Seleccionada" : "Quitar Seleccionado");
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            construirContenido();
            aplicarPermisos();
        }

        private void construirContenido() {
            cmbConcepto.setEditable(false);
            cmbConcepto.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Bonificacion b) {
                        setText(b.getIdBonificacion() + " - " + b.getBonDescripcion());
                    } else if (value instanceof Descuento d) {
                        setText(d.getIdDescuento() + " - " + d.getDesDescripcion());
                    }
                    return this;
                }
            });
            cmbConcepto.addActionListener(e -> precargarValor());

            JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            formulario.setBorder(BorderFactory.createTitledBorder("Conceptos Activos del Catálogo"));
            formulario.add(new JLabel("Concepto:"));
            formulario.add(cmbConcepto);
            formulario.add(new JLabel("Valor ($):"));
            formulario.add(txtValor);
            formulario.add(new JLabel("Observación:"));
            formulario.add(txtObservacion);

            JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            btnAgregar.addActionListener(e -> agregar());
            btnQuitar.addActionListener(e -> quitar());
            acciones.add(btnAgregar);
            acciones.add(btnQuitar);

            JPanel superior = new JPanel(new BorderLayout());
            superior.add(formulario, BorderLayout.CENTER);
            superior.add(acciones, BorderLayout.SOUTH);

            tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            add(superior, BorderLayout.NORTH);
            add(new JScrollPane(tabla), BorderLayout.CENTER);
        }

        private void aplicarPermisos() {
            cmbConcepto.setEnabled(puedeEditar);
            txtValor.setEditable(puedeEditar);
            txtValor.setEnabled(puedeEditar);
            txtObservacion.setEditable(puedeEditar);
            txtObservacion.setEnabled(puedeEditar);
            btnAgregar.setEnabled(puedeEditar);
            btnQuitar.setEnabled(puedeEditar);
        }

        private void precargarValor() {
            Object item = cmbConcepto.getSelectedItem();
            if (item instanceof Bonificacion b && b.getBonValor() > 0) {
                txtValor.setText(String.format(Locale.US, "%.2f", b.getBonValor()));
            } else if (item instanceof Descuento d && d.getDesValor() > 0) {
                txtValor.setText(String.format(Locale.US, "%.2f", d.getDesValor()));
            }
        }

        void cargarCatalogo() {
            if (sesion == null || sesion.getConexionActiva() == null) {
                return;
            }
            try {
                cmbConcepto.removeAllItems();
                if (esBonificacion) {
                    for (Bonificacion b : Bonificacion.consultarActivosDP(sesion.getConexionActiva())) {
                        if ("ACT".equalsIgnoreCase(b.getBonEstado())) {
                            cmbConcepto.addItem(b);
                        }
                    }
                } else {
                    for (Descuento d : Descuento.consultarActivosDP(sesion.getConexionActiva())) {
                        if ("ACT".equalsIgnoreCase(d.getDesEstado())) {
                            cmbConcepto.addItem(d);
                        }
                    }
                }
                precargarValor();
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(DialogoAjustesRol.this, ex);
            }
        }

        void cargarAsignados() {
            if (sesion == null || sesion.getConexionActiva() == null) {
                return;
            }
            try {
                modelo.setRowCount(0);
                String fechaRol = pagoSeleccionado.getPaFechaFin() != null
                        ? pagoSeleccionado.getPaFechaFin().toString() : "";
                if (esBonificacion) {
                    List<BonificacionXEmpleado> lista = BonificacionXEmpleado.consultarPorEmpleadoYPagoDP(
                            sesion.getConexionActiva(), pagoSeleccionado.getIdPago(), detalleEmpleado.getIdEmpleado());
                    for (BonificacionXEmpleado b : lista) {
                        String obs = observaciones.getOrDefault(b.getIdBonificacion(), "Estado: " + b.getBeEstado());
                        modelo.addRow(new Object[]{b.getIdBonificacion(), b.getBonDescripcion(),
                                fechaRol, String.format(Locale.US, "%.2f", b.getBeValor()), obs});
                    }
                } else {
                    List<DescuentoXEmpleado> lista = DescuentoXEmpleado.consultarPorEmpleadoYPagoDP(
                            sesion.getConexionActiva(), pagoSeleccionado.getIdPago(), detalleEmpleado.getIdEmpleado());
                    for (DescuentoXEmpleado d : lista) {
                        String obs = observaciones.getOrDefault(d.getIdDescuento(), "Estado: " + d.getDeEstado());
                        modelo.addRow(new Object[]{d.getIdDescuento(), d.getDesDescripcion(),
                                fechaRol, String.format(Locale.US, "%.2f", d.getDeValor()), obs});
                    }
                }
            } catch (IllegalArgumentException ex) {
                mostrarAdvertencia(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(DialogoAjustesRol.this, ex);
            }
        }

        private BigDecimal leerValor() {
            String texto = txtValor.getText() != null ? txtValor.getText().trim().replace(",", ".") : "";
            if (texto.isEmpty()) {
                throw new IllegalArgumentException("El valor del ajuste es obligatorio.");
            }
            try {
                return new BigDecimal(texto);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("El valor ingresado no es un número válido.");
            }
        }

        private void agregar() {
            Object seleccion = cmbConcepto.getSelectedItem();
            if (seleccion == null) {
                mostrarAdvertencia("No hay conceptos activos disponibles en el catálogo.");
                return;
            }
            try {
                BigDecimal valor = leerValor();
                String codigoConcepto;
                boolean ok;
                if (esBonificacion && seleccion instanceof Bonificacion b) {
                    codigoConcepto = b.getIdBonificacion();
                    BonificacionXEmpleado reg = new BonificacionXEmpleado();
                    reg.setIdPago(pagoSeleccionado.getIdPago());
                    reg.setIdEmpleado(detalleEmpleado.getIdEmpleado());
                    reg.setIdBonificacion(codigoConcepto);
                    reg.setBeValor(valor);
                    ok = reg.registrarDP(sesion.getConexionActiva());
                } else if (!esBonificacion && seleccion instanceof Descuento d) {
                    codigoConcepto = d.getIdDescuento();
                    DescuentoXEmpleado reg = new DescuentoXEmpleado();
                    reg.setIdPago(pagoSeleccionado.getIdPago());
                    reg.setIdEmpleado(detalleEmpleado.getIdEmpleado());
                    reg.setIdDescuento(codigoConcepto);
                    reg.setDeValor(valor);
                    ok = reg.registrarDP(sesion.getConexionActiva());
                } else {
                    return;
                }
                if (ok) {
                    String nota = txtObservacion.getText() != null ? txtObservacion.getText().trim() : "";
                    if (!nota.isEmpty()) {
                        observaciones.put(codigoConcepto, nota);
                    }
                    txtObservacion.setText("");
                    cargarAsignados();
                    actualizarDetalleDesdeBD();
                }
            } catch (IllegalArgumentException ex) {
                mostrarAdvertencia(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(DialogoAjustesRol.this, ex);
            }
        }

        private void quitar() {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                mostrarAdvertencia("Seleccione un registro de la tabla para quitarlo.");
                return;
            }
            String codigo = String.valueOf(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0));
            if (JOptionPane.showConfirmDialog(DialogoAjustesRol.this,
                    "¿Desea quitar el concepto " + codigo + " del colaborador?",
                    "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                boolean ok = esBonificacion
                        ? BonificacionXEmpleado.eliminarDP(sesion.getConexionActiva(), codigo,
                                pagoSeleccionado.getIdPago(), detalleEmpleado.getIdEmpleado())
                        : DescuentoXEmpleado.eliminarDP(sesion.getConexionActiva(), codigo,
                                pagoSeleccionado.getIdPago(), detalleEmpleado.getIdEmpleado());
                if (ok) {
                    observaciones.remove(codigo);
                    cargarAsignados();
                    actualizarDetalleDesdeBD();
                }
            } catch (IllegalArgumentException ex) {
                mostrarAdvertencia(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(DialogoAjustesRol.this, ex);
            }
        }

        private void mostrarAdvertencia(String mensaje) {
            JOptionPane.showMessageDialog(DialogoAjustesRol.this, mensaje, "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }
}
