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
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import util.EstiloFormularioUtil;
import util.FiltroEntradaUtil;
import util.ManejadorErroresSQL;

/** Subdiálogo modal para gestionar bonificaciones y descuentos de un colaborador en un rol (HU-09). */
public class DialogoAjustesRol extends JDialog {

    private final Sesion sesion;
    private final Pago pagoSeleccionado;
    private EmpleadoXPago detalleEmpleado;
    private final boolean puedeEditar;

    private final JLabel lblSueldoBase = new JLabel();
    private final JLabel lblTotalIngresos = new JLabel();
    private final JLabel lblTotalDescuentos = new JLabel();
    private final JLabel lblNeto = new JLabel();
    private final JLabel lblAlerta = new JLabel();

    private PanelTabAjuste tabBonificaciones;
    private PanelTabAjuste tabDescuentos;

    public DialogoAjustesRol(Window owner, Sesion sesion, Pago pagoSeleccionado, EmpleadoXPago detalleEmpleado) {
        super(owner, "Bonificaciones y Descuentos del Colaborador", ModalityType.APPLICATION_MODAL);
        this.sesion = sesion;
        this.pagoSeleccionado = pagoSeleccionado;
        this.detalleEmpleado = detalleEmpleado;
        String estadoRol = pagoSeleccionado != null ? pagoSeleccionado.getPaEstado().trim() : "";
        this.puedeEditar = sesion != null && sesion.puedeGenerarRolPagos() && "ABI".equalsIgnoreCase(estadoRol);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 620);
        setLocationRelativeTo(owner);
        construirInterfaz(estadoRol);
        actualizarCabecera();
    }

    private void construirInterfaz(String estadoRol) {
        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel panelNorte = new JPanel(new BorderLayout(6, 6));
        String motivoReversion = pagoSeleccionado != null ? pagoSeleccionado.getPaMotivoReversion() : "";
        if (!motivoReversion.isEmpty() && "ABI".equalsIgnoreCase(estadoRol)) {
            JLabel lblMotivo = new JLabel("Motivo de reversión del Jefe: " + motivoReversion);
            lblMotivo.setOpaque(true);
            lblMotivo.setBackground(new Color(255, 244, 229));
            lblMotivo.setForeground(new Color(140, 70, 0));
            lblMotivo.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblMotivo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 175, 90)),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)
            ));
            panelNorte.add(lblMotivo, BorderLayout.NORTH);
        } else if (!puedeEditar) {
            JLabel lblBanner = new JLabel(
                    "Modo solo lectura: el rol se encuentra en estado " + estadoRol + " y no admite modificaciones."
            );
            lblBanner.setForeground(new Color(160, 40, 20));
            lblBanner.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblBanner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(210, 140, 120)),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)
            ));
            panelNorte.add(lblBanner, BorderLayout.NORTH);
        }

        JPanel cabecera = new JPanel(new GridLayout(4, 2, 10, 4));
        cabecera.setBorder(BorderFactory.createTitledBorder("Resumen del Colaborador en el Rol"));
        String periodo = pagoSeleccionado.getIdPago() + " (" + pagoSeleccionado.getPaMes() + " " + pagoSeleccionado.getPaAnio() + ")";
        String colaborador = detalleEmpleado.getIdEmpleado() + " - " + detalleEmpleado.getNombreCompletoEmpleado();

        cabecera.add(new JLabel("Periodo: " + periodo));
        cabecera.add(new JLabel("Estado del Rol: " + estadoRol));
        cabecera.add(new JLabel("Colaborador: " + colaborador));
        cabecera.add(lblSueldoBase);
        cabecera.add(lblTotalIngresos);
        cabecera.add(lblTotalDescuentos);
        cabecera.add(lblNeto);
        cabecera.add(lblAlerta);
        panelNorte.add(cabecera, BorderLayout.CENTER);

        tabBonificaciones = new PanelTabAjuste(true);
        tabDescuentos = new PanelTabAjuste(false);
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Bonificaciones del Colaborador", tabBonificaciones);
        pestanas.addTab("Descuentos del Colaborador", tabDescuentos);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelSur.add(btnCerrar);

        raiz.add(panelNorte, BorderLayout.NORTH);
        raiz.add(pestanas, BorderLayout.CENTER);
        raiz.add(panelSur, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private void actualizarCabecera() {
        lblSueldoBase.setText("Sueldo Base: $" + formatear(detalleEmpleado.getEpSueldo()));
        lblTotalIngresos.setText("Total Ingresos: $" + formatear(detalleEmpleado.getTotalIngresos()));
        lblTotalDescuentos.setText("Total Descuentos: $" + formatear(detalleEmpleado.getEpDescuentos()));
        lblNeto.setText("Neto a Depositar: $" + formatear(detalleEmpleado.getEpValorNeto()));

        if (detalleEmpleado.esDescuentoMayorAIngresos()) {
            lblAlerta.setText("ALERTA: Descuentos > Ingresos");
            lblAlerta.setForeground(Color.RED);
            lblAlerta.setFont(new Font("SansSerif", Font.BOLD, 12));
        } else {
            lblAlerta.setText("Estado financiero: OK");
            lblAlerta.setForeground(new Color(0, 120, 60));
            lblAlerta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        }
    }

    private void refrescarDetalleYCabecera() throws SQLException {
        List<EmpleadoXPago> detalles = EmpleadoXPago.consultarPorPagoDP(
                sesion.getConexionActiva(),
                pagoSeleccionado.getIdPago()
        );
        for (EmpleadoXPago item : detalles) {
            if (detalleEmpleado.getIdEmpleado().equalsIgnoreCase(item.getIdEmpleado())) {
                this.detalleEmpleado = item;
                break;
            }
        }
        actualizarCabecera();
    }

    private String formatear(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }

    private class PanelTabAjuste extends JPanel {

        private final boolean esBonificacion;
        private final JComboBox<Object> cmbConcepto = new JComboBox<>();
        private final JTextField txtValor = new JTextField(10);
        private final JButton btnAgregar = new JButton("Agregar");
        private final JButton btnQuitar = new JButton("Quitar");

        private final DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Código", "Descripción", "Cantidad", "Valor", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        private final JTable tabla = new JTable(modelo);

        PanelTabAjuste(boolean esBonificacion) {
            this.esBonificacion = esBonificacion;
            setLayout(new BorderLayout(8, 8));
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            construir();
            cargarCatalogoActivo();
            cargarAjustes();
            aplicarBloqueo();
        }

        private void construir() {
            EstiloFormularioUtil.aplicarTamanoCampo(cmbConcepto, 250);
            EstiloFormularioUtil.aplicarTamanoCampo(txtValor, 160);
            FiltroEntradaUtil.aplicarDecimal(txtValor, 8, 2);

            JPanel form = new JPanel(new GridBagLayout());
            cmbConcepto.setEditable(false);
            cmbConcepto.addActionListener(e -> precargarValorConcepto());

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 6, 4, 10);
            gbc.anchor = GridBagConstraints.WEST;

            agregarFila(form, gbc, 0, EstiloFormularioUtil.etiquetaObligatoria(
                    esBonificacion ? "Bonificación activa:" : "Descuento activo:"), cmbConcepto);
            agregarFila(form, gbc, 1, EstiloFormularioUtil.etiquetaObligatoria("Valor ($):"), txtValor);

            JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            btnAgregar.addActionListener(e -> agregarAjuste());
            btnQuitar.addActionListener(e -> quitarAjuste());
            botones.add(btnAgregar);
            botones.add(btnQuitar);

            JPanel superior = new JPanel(new BorderLayout(4, 4));
            superior.add(form, BorderLayout.CENTER);
            superior.add(botones, BorderLayout.SOUTH);

            tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            add(superior, BorderLayout.NORTH);
            add(new JScrollPane(tabla), BorderLayout.CENTER);
        }

        private void agregarFila(JPanel p, GridBagConstraints gbc, int fila, JLabel etiqueta, java.awt.Component campo) {
            gbc.gridy = fila;
            gbc.gridx = 0;
            gbc.weightx = 0.0;
            p.add(etiqueta, gbc);
            gbc.gridx = 1;
            gbc.weightx = 1.0;
            p.add(campo, gbc);
        }

        private void aplicarBloqueo() {
            cmbConcepto.setEnabled(puedeEditar);
            txtValor.setEnabled(puedeEditar);
            txtValor.setEditable(puedeEditar);
            btnAgregar.setEnabled(puedeEditar);
            btnQuitar.setEnabled(puedeEditar);
        }

        private void cargarCatalogoActivo() {
            cmbConcepto.removeAllItems();
            if (sesion == null || sesion.getConexionActiva() == null) {
                return;
            }
            try {
                if (esBonificacion) {
                    for (Bonificacion b : Bonificacion.consultarActivosDP(sesion.getConexionActiva())) {
                        cmbConcepto.addItem(b);
                    }
                } else {
                    for (Descuento d : Descuento.consultarActivosDP(sesion.getConexionActiva())) {
                        cmbConcepto.addItem(d);
                    }
                }
                precargarValorConcepto();
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(DialogoAjustesRol.this, ex);
            }
        }

        private void precargarValorConcepto() {
            Object seleccionado = cmbConcepto.getSelectedItem();
            if (seleccionado instanceof Bonificacion b) {
                txtValor.setText(String.format(Locale.US, "%.2f", b.getBonValor()));
            } else if (seleccionado instanceof Descuento d) {
                txtValor.setText(String.format(Locale.US, "%.2f", d.getDesValor()));
            } else {
                txtValor.setText("");
            }
        }

        private void cargarAjustes() {
            modelo.setRowCount(0);
            if (sesion == null || sesion.getConexionActiva() == null) {
                return;
            }
            try {
                if (esBonificacion) {
                    List<BonificacionXEmpleado> lista = BonificacionXEmpleado.consultarPorEmpleadoYPagoDP(
                            sesion.getConexionActiva(), pagoSeleccionado.getIdPago(), detalleEmpleado.getIdEmpleado()
                    );
                    for (BonificacionXEmpleado item : lista) {
                        modelo.addRow(new Object[]{
                            item.getIdBonificacion(), item.getBonDescripcion(),
                            item.getBeCantidad(), item.getBeValor(), item.getBeEstado()
                        });
                    }
                } else {
                    List<DescuentoXEmpleado> lista = DescuentoXEmpleado.consultarPorEmpleadoYPagoDP(
                            sesion.getConexionActiva(), pagoSeleccionado.getIdPago(), detalleEmpleado.getIdEmpleado()
                    );
                    for (DescuentoXEmpleado item : lista) {
                        modelo.addRow(new Object[]{
                            item.getIdDescuento(), item.getDesDescripcion(),
                            item.getDeCantidad(), item.getDeValor(), item.getDeEstado()
                        });
                    }
                }
            } catch (IllegalArgumentException ex) {
                mostrarAdvertencia(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(DialogoAjustesRol.this, ex);
            }
        }

        private void agregarAjuste() {
            Object seleccionado = cmbConcepto.getSelectedItem();
            if (seleccionado == null) {
                mostrarAdvertencia("No existen conceptos activos disponibles para asignar.");
                return;
            }
            try {
                BigDecimal valor = new BigDecimal(txtValor.getText().trim());
                boolean ok;
                if (esBonificacion && seleccionado instanceof Bonificacion b) {
                    BonificacionXEmpleado item = new BonificacionXEmpleado();
                    item.setIdPago(pagoSeleccionado.getIdPago());
                    item.setIdEmpleado(detalleEmpleado.getIdEmpleado());
                    item.setIdBonificacion(b.getIdBonificacion());
                    item.setBeValor(valor);
                    ok = item.registrarDP(sesion.getConexionActiva());
                } else if (!esBonificacion && seleccionado instanceof Descuento d) {
                    DescuentoXEmpleado item = new DescuentoXEmpleado();
                    item.setIdPago(pagoSeleccionado.getIdPago());
                    item.setIdEmpleado(detalleEmpleado.getIdEmpleado());
                    item.setIdDescuento(d.getIdDescuento());
                    item.setDeValor(valor);
                    ok = item.registrarDP(sesion.getConexionActiva());
                } else {
                    return;
                }
                if (ok) {
                    cargarAjustes();
                    refrescarDetalleYCabecera();
                } else {
                    mostrarAdvertencia("El concepto seleccionado ya se encuentra asignado a este colaborador en el rol.");
                }
            } catch (NumberFormatException ex) {
                mostrarAdvertencia("Ingrese un valor numérico válido mayor a cero.");
            } catch (IllegalArgumentException ex) {
                mostrarAdvertencia(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(DialogoAjustesRol.this, ex);
            }
        }

        private void quitarAjuste() {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                mostrarAdvertencia("Seleccione un ajuste de la tabla para quitarlo.");
                return;
            }
            String codigoConcepto = String.valueOf(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0)).trim();
            try {
                boolean ok = esBonificacion
                        ? BonificacionXEmpleado.eliminarDP(sesion.getConexionActiva(), codigoConcepto, pagoSeleccionado.getIdPago(), detalleEmpleado.getIdEmpleado())
                        : DescuentoXEmpleado.eliminarDP(sesion.getConexionActiva(), codigoConcepto, pagoSeleccionado.getIdPago(), detalleEmpleado.getIdEmpleado());
                if (ok) {
                    cargarAjustes();
                    refrescarDetalleYCabecera();
                } else {
                    mostrarAdvertencia("No se encontró el ajuste seleccionado.");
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
