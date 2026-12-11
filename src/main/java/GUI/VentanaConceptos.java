package GUI;

import DP.Bonificacion;
import DP.Descuento;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import util.ManejadorErroresSQL;

/** Catálogo de conceptos de ingresos (bonificaciones) y descuentos de nómina. */
public class VentanaConceptos extends JFrame {

    private final Sesion sesion;

    public VentanaConceptos(Sesion sesion) {
        this.sesion = sesion;
        setTitle("Catálogo de Conceptos de Nómina");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 560);
        setLocationRelativeTo(null);
        construirInterfaz();
    }

    private void construirInterfaz() {
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Ingresos / Bonificaciones", new PanelCatalogo(true));
        pestanas.addTab("Descuentos", new PanelCatalogo(false));
        setContentPane(pestanas);
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Catálogo de Conceptos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void validacion(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación", JOptionPane.WARNING_MESSAGE);
    }

    /** Panel reutilizable para administrar el catálogo de bonificaciones o descuentos. */
    private class PanelCatalogo extends JPanel {

        private final boolean esIngreso;
        private final JTextField txtCodigo = new JTextField(10);
        private final JTextField txtDescripcion = new JTextField(28);
        private final JTextField txtValor = new JTextField(10);
        private final JTextField txtEstado = new JTextField(6);
        private final JButton btnGuardar = new JButton("Guardar");
        private final JButton btnActualizar = new JButton("Actualizar");
        private final JButton btnCambiarEstado = new JButton("Inactivar / Activar");
        private final DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Código", "Descripción", "Valor", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        private final JTable tabla = new JTable(modelo);

        PanelCatalogo(boolean esIngreso) {
            super(new BorderLayout(8, 8));
            this.esIngreso = esIngreso;
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            construirContenido();
            aplicarPermisos();
            cargarDatos();
        }

        private void construirContenido() {
            JPanel formulario = new JPanel(new GridLayout(0, 4, 8, 8));
            formulario.setBorder(BorderFactory.createTitledBorder(
                    esIngreso ? "Datos de Bonificación (BONIFICACIONES)" : "Datos de Descuento (DESCUENTOS)"));
            agregarCampo(formulario, esIngreso ? "Código (ej. BON-001):" : "Código (ej. DES-001):", txtCodigo);
            agregarCampo(formulario, "Descripción:", txtDescripcion);
            agregarCampo(formulario, "Valor por defecto:", txtValor);
            agregarCampo(formulario, "Estado:", txtEstado);
            txtEstado.setText("ACT");
            txtEstado.setEditable(false);
            txtEstado.setEnabled(false);

            JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
            JButton btnNuevo = new JButton("Nuevo / Limpiar");
            JButton btnCerrar = new JButton("Cerrar");
            btnNuevo.addActionListener(e -> limpiar());
            btnGuardar.addActionListener(e -> guardar());
            btnActualizar.addActionListener(e -> actualizar());
            btnCambiarEstado.addActionListener(e -> alternarEstado());
            btnCerrar.addActionListener(e -> dispose());
            botones.add(btnNuevo);
            botones.add(btnGuardar);
            botones.add(btnActualizar);
            botones.add(btnCambiarEstado);
            botones.add(btnCerrar);

            JPanel superior = new JPanel(new BorderLayout(4, 4));
            superior.add(formulario, BorderLayout.CENTER);
            superior.add(botones, BorderLayout.SOUTH);

            tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            tabla.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    cargarSeleccion();
                }
            });

            add(superior, BorderLayout.NORTH);
            add(new JScrollPane(tabla), BorderLayout.CENTER);
        }

        private void agregarCampo(JPanel panel, String etiqueta, JComponent campo) {
            panel.add(new JLabel(etiqueta));
            panel.add(campo);
        }

        private void aplicarPermisos() {
            boolean editable = sesion != null && sesion.puedeAdministrarConceptos();
            for (JTextField campo : new JTextField[]{txtCodigo, txtDescripcion, txtValor}) {
                campo.setEditable(editable);
                campo.setEnabled(editable);
            }
            btnGuardar.setEnabled(editable);
            btnActualizar.setEnabled(editable);
            btnCambiarEstado.setEnabled(editable);
        }

        private void cargarDatos() {
            if (sesion == null || sesion.getConexionActiva() == null) {
                return;
            }
            try {
                modelo.setRowCount(0);
                if (esIngreso) {
                    for (Bonificacion b : Bonificacion.consultarTodosDP(sesion.getConexionActiva())) {
                        modelo.addRow(new Object[]{b.getIdBonificacion(), b.getBonDescripcion(),
                                String.format(Locale.US, "%.2f", b.getBonValor()), b.getBonEstado()});
                    }
                } else {
                    for (Descuento d : Descuento.consultarTodosDP(sesion.getConexionActiva())) {
                        modelo.addRow(new Object[]{d.getIdDescuento(), d.getDesDescripcion(),
                                String.format(Locale.US, "%.2f", d.getDesValor()), d.getDesEstado()});
                    }
                }
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(VentanaConceptos.this, ex);
            }
        }

        private double leerValor() {
            String texto = txtValor.getText() != null ? txtValor.getText().trim().replace(",", ".") : "";
            if (texto.isEmpty()) {
                throw new IllegalArgumentException("El valor por defecto es obligatorio.");
            }
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("El valor por defecto debe ser un número válido.");
            }
        }

        private void guardar() {
            try {
                double valor = leerValor();
                boolean ok = esIngreso
                        ? new Bonificacion(txtCodigo.getText(), txtDescripcion.getText(), valor, "ACT")
                                .registrarDP(sesion.getConexionActiva())
                        : new Descuento(txtCodigo.getText(), txtDescripcion.getText(), valor, "ACT")
                                .registrarDP(sesion.getConexionActiva());
                if (ok) {
                    aviso("Concepto registrado correctamente.");
                    cargarDatos();
                    limpiar();
                }
            } catch (IllegalArgumentException ex) {
                validacion(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(VentanaConceptos.this, ex);
            }
        }

        private void actualizar() {
            try {
                double valor = leerValor();
                String estadoActual = txtEstado.getText();
                boolean ok = esIngreso
                        ? new Bonificacion(txtCodigo.getText(), txtDescripcion.getText(), valor, estadoActual)
                                .actualizarDP(sesion.getConexionActiva())
                        : new Descuento(txtCodigo.getText(), txtDescripcion.getText(), valor, estadoActual)
                                .actualizarDP(sesion.getConexionActiva());
                if (ok) {
                    aviso("Concepto actualizado correctamente.");
                    cargarDatos();
                    limpiar();
                } else {
                    aviso("No se encontró el concepto especificado.");
                }
            } catch (IllegalArgumentException ex) {
                validacion(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(VentanaConceptos.this, ex);
            }
        }

        private void alternarEstado() {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                validacion("Seleccione un concepto de la tabla para cambiar su estado.");
                return;
            }
            String codigo = txtCodigo.getText().trim();
            String nuevoEstado = "ACT".equalsIgnoreCase(txtEstado.getText().trim()) ? "INA" : "ACT";
            String accion = "INA".equals(nuevoEstado) ? "inactivar" : "activar";
            if (JOptionPane.showConfirmDialog(VentanaConceptos.this,
                    "¿Desea " + accion + " el concepto " + codigo + "?",
                    "Confirmar cambio de estado", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                boolean ok = esIngreso
                        ? new Bonificacion(codigo, txtDescripcion.getText(), 0, txtEstado.getText())
                                .cambiarEstadoDP(sesion.getConexionActiva(), nuevoEstado)
                        : new Descuento(codigo, txtDescripcion.getText(), 0, txtEstado.getText())
                                .cambiarEstadoDP(sesion.getConexionActiva(), nuevoEstado);
                if (ok) {
                    aviso("Estado actualizado a " + nuevoEstado + ".");
                    cargarDatos();
                    limpiar();
                }
            } catch (IllegalArgumentException ex) {
                validacion(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(VentanaConceptos.this, ex);
            }
        }

        private void cargarSeleccion() {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                return;
            }
            int idx = tabla.convertRowIndexToModel(fila);
            txtCodigo.setText(String.valueOf(modelo.getValueAt(idx, 0)));
            txtDescripcion.setText(String.valueOf(modelo.getValueAt(idx, 1)));
            txtValor.setText(String.valueOf(modelo.getValueAt(idx, 2)));
            txtEstado.setText(String.valueOf(modelo.getValueAt(idx, 3)));
            txtCodigo.setEditable(false);
        }

        private void limpiar() {
            txtCodigo.setText("");
            txtDescripcion.setText("");
            txtValor.setText("");
            txtEstado.setText("ACT");
            tabla.clearSelection();
            if (sesion != null && sesion.puedeAdministrarConceptos()) {
                txtCodigo.setEditable(true);
            }
        }
    }
}
