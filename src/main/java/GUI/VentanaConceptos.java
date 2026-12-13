package GUI;

import DP.Bonificacion;
import DP.Descuento;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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

/** Catálogo de conceptos de nómina: ingresos/bonificaciones y descuentos (HU-07). */
public class VentanaConceptos extends JPanel {

    private final Sesion sesion;

    public VentanaConceptos(Sesion sesion) {
        this.sesion = sesion;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(0, 8));
        add(EstiloFormularioUtil.crearBannerInstruccion(
                "Instrucción: Complete los campos requeridos del formulario de la opción seleccionada. Los campos con * son obligatorios."
        ), BorderLayout.NORTH);
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Ingresos / Bonificaciones", new PanelCatalogoConcepto(true));
        pestanas.addTab("Descuentos", new PanelCatalogoConcepto(false));
        add(pestanas, BorderLayout.CENTER);
    }

    private class PanelCatalogoConcepto extends JPanel {

        private final boolean esIngreso;
        private final JTextField txtCodigo = new JTextField(10);
        private final JTextField txtDescripcion = new JTextField(25);
        private final JTextField txtValor = new JTextField(10);
        private final JTextField txtEstado = new JTextField("ACT", 8);

        private final JButton btnNuevo = new JButton("Nuevo / Limpiar");
        private final JButton btnGuardar = new JButton("Guardar");
        private final JButton btnActualizar = new JButton("Actualizar");
        private final JButton btnCambiarEstado = new JButton("Inactivar / Activar");
        private final JButton btnCerrar = new JButton("Cerrar");

        private final DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Código", "Descripción", "Valor por Defecto", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        private final JTable tabla = new JTable(modelo);

        PanelCatalogoConcepto(boolean esIngreso) {
            this.esIngreso = esIngreso;
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            construirInterfaz();
            aplicarPermisos();
            cargarDatos();
            precargarSiguienteCodigo();
        }

        private void construirInterfaz() {
            EstiloFormularioUtil.configurarCampoCodigo(txtCodigo);
            EstiloFormularioUtil.aplicarTamanoCampo(txtDescripcion, 260);
            EstiloFormularioUtil.aplicarTamanoCampo(txtValor, 160);
            EstiloFormularioUtil.aplicarTamanoCampo(txtEstado, 120);
            FiltroEntradaUtil.aplicarSoloLetras(txtDescripcion, 60);
            FiltroEntradaUtil.aplicarDecimal(txtValor, 8, 2);

            JPanel formulario = new JPanel(new GridBagLayout());
            formulario.setBorder(BorderFactory.createTitledBorder(
                    esIngreso ? "Datos del Concepto de Ingreso" : "Datos del Concepto de Descuento"
            ));
            txtEstado.setEditable(false);
            txtEstado.setEnabled(false);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 6, 4, 10);
            gbc.anchor = GridBagConstraints.WEST;

            agregarFila(formulario, gbc, 0, EstiloFormularioUtil.etiquetaObligatoria("Código (automático):"), txtCodigo);
            agregarFila(formulario, gbc, 1, EstiloFormularioUtil.etiquetaObligatoria("Descripción:"), txtDescripcion);
            agregarFila(formulario, gbc, 2, EstiloFormularioUtil.etiquetaObligatoria("Valor por defecto (>= 0):"), txtValor);
            agregarFila(formulario, gbc, 3, EstiloFormularioUtil.etiquetaObligatoria("Estado:"), txtEstado);

            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
            btnNuevo.addActionListener(e -> limpiar());
            btnGuardar.addActionListener(e -> guardar());
            btnActualizar.addActionListener(e -> actualizar());
            btnCambiarEstado.addActionListener(e -> cambiarEstado());
            btnCerrar.addActionListener(e -> {
                Container parent = VentanaConceptos.this.getParent();
                if (parent != null) {
                    parent.remove(VentanaConceptos.this);
                    parent.revalidate();
                    parent.repaint();
                }
            });

            panelBotones.add(btnNuevo);
            panelBotones.add(btnGuardar);
            panelBotones.add(btnActualizar);
            panelBotones.add(btnCambiarEstado);
            panelBotones.add(btnCerrar);

            JPanel panelSuperior = new JPanel(new BorderLayout(6, 6));
            panelSuperior.add(formulario, BorderLayout.CENTER);
            panelSuperior.add(panelBotones, BorderLayout.SOUTH);

            tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            tabla.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    cargarSeleccion();
                }
            });

            add(panelSuperior, BorderLayout.NORTH);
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

        private void aplicarPermisos() {
            boolean editable = sesion != null && sesion.puedeAdministrarConceptos();
            txtDescripcion.setEnabled(editable);
            txtDescripcion.setEditable(editable);
            txtValor.setEnabled(editable);
            txtValor.setEditable(editable);
            btnNuevo.setEnabled(editable);
            btnGuardar.setEnabled(editable);
            btnActualizar.setEnabled(editable);
            btnCambiarEstado.setEnabled(editable);
        }

        private void cargarDatos() {
            modelo.setRowCount(0);
            if (sesion == null || sesion.getConexionActiva() == null) {
                return;
            }
            try {
                if (esIngreso) {
                    List<Bonificacion> lista = Bonificacion.consultarTodosDP(sesion.getConexionActiva());
                    for (Bonificacion b : lista) {
                        modelo.addRow(new Object[]{
                            b.getIdBonificacion(),
                            b.getBonDescripcion(),
                            String.format(Locale.US, "%.2f", b.getBonValor()),
                            b.getBonEstado()
                        });
                    }
                } else {
                    List<Descuento> lista = Descuento.consultarTodosDP(sesion.getConexionActiva());
                    for (Descuento d : lista) {
                        modelo.addRow(new Object[]{
                            d.getIdDescuento(),
                            d.getDesDescripcion(),
                            String.format(Locale.US, "%.2f", d.getDesValor()),
                            d.getDesEstado()
                        });
                    }
                }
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

        private void guardar() {
            try {
                double valor = parsearValor();
                boolean ok;
                if (esIngreso) {
                    Bonificacion b = new Bonificacion(txtCodigo.getText(), txtDescripcion.getText(), valor, "ACT");
                    ok = b.registrarDP(sesion.getConexionActiva());
                } else {
                    Descuento d = new Descuento(txtCodigo.getText(), txtDescripcion.getText(), valor, "ACT");
                    ok = d.registrarDP(sesion.getConexionActiva());
                }
                if (ok) {
                    mostrarInfo("Concepto registrado correctamente.");
                    cargarDatos();
                    limpiar();
                }
            } catch (IllegalArgumentException ex) {
                mostrarAdvertencia(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(VentanaConceptos.this, ex);
            }
        }

        private void actualizar() {
            if (tabla.getSelectedRow() < 0 && txtCodigo.getText().trim().isEmpty()) {
                mostrarAdvertencia("Seleccione un concepto de la tabla para actualizar.");
                return;
            }
            try {
                double valor = parsearValor();
                String estadoActual = txtEstado.getText().trim().isEmpty() ? "ACT" : txtEstado.getText().trim();
                boolean ok;
                if (esIngreso) {
                    Bonificacion b = new Bonificacion(txtCodigo.getText(), txtDescripcion.getText(), valor, estadoActual);
                    ok = b.actualizarDP(sesion.getConexionActiva());
                } else {
                    Descuento d = new Descuento(txtCodigo.getText(), txtDescripcion.getText(), valor, estadoActual);
                    ok = d.actualizarDP(sesion.getConexionActiva());
                }
                if (ok) {
                    mostrarInfo("Concepto actualizado correctamente.");
                    cargarDatos();
                    limpiar();
                } else {
                    mostrarAdvertencia("No se encontró el concepto seleccionado.");
                }
            } catch (IllegalArgumentException ex) {
                mostrarAdvertencia(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(VentanaConceptos.this, ex);
            }
        }

        private void cambiarEstado() {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                mostrarAdvertencia("Seleccione un concepto de la tabla para cambiar su estado.");
                return;
            }
            int idx = tabla.convertRowIndexToModel(fila);
            String codigo = String.valueOf(modelo.getValueAt(idx, 0)).trim();
            String estadoActual = String.valueOf(modelo.getValueAt(idx, 3)).trim();
            String nuevoEstado = "ACT".equalsIgnoreCase(estadoActual) ? "INA" : "ACT";
            try {
                boolean ok;
                if (esIngreso) {
                    Bonificacion b = new Bonificacion();
                    b.setIdBonificacion(codigo);
                    ok = b.cambiarEstadoDP(sesion.getConexionActiva(), nuevoEstado);
                } else {
                    Descuento d = new Descuento();
                    d.setIdDescuento(codigo);
                    ok = d.cambiarEstadoDP(sesion.getConexionActiva(), nuevoEstado);
                }
                if (ok) {
                    mostrarInfo("Estado del concepto actualizado a " + nuevoEstado + ".");
                    cargarDatos();
                    limpiar();
                } else {
                    mostrarAdvertencia("No se encontró el concepto seleccionado.");
                }
            } catch (IllegalArgumentException ex) {
                mostrarAdvertencia(ex.getMessage());
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(VentanaConceptos.this, ex);
            }
        }

        private void limpiar() {
            tabla.clearSelection();
            txtCodigo.setText("");
            txtDescripcion.setText("");
            txtValor.setText("");
            txtEstado.setText("ACT");
            precargarSiguienteCodigo();
        }

        private void precargarSiguienteCodigo() {
            if (sesion == null || sesion.getConexionActiva() == null || !sesion.puedeAdministrarConceptos()) {
                return;
            }
            try {
                String codigo = esIngreso
                        ? Bonificacion.generarSiguienteCodigoDP(sesion.getConexionActiva())
                        : Descuento.generarSiguienteCodigoDP(sesion.getConexionActiva());
                txtCodigo.setText(codigo);
            } catch (SQLException ex) {
                ManejadorErroresSQL.mostrarError(VentanaConceptos.this, ex);
            }
        }

        private double parsearValor() {
            String texto = txtValor.getText() != null ? txtValor.getText().trim() : "";
            if (texto.isEmpty()) {
                throw new IllegalArgumentException("El valor por defecto es obligatorio.");
            }
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("El valor por defecto debe ser un número válido mayor o igual a 0.");
            }
        }

        private void mostrarInfo(String mensaje) {
            JOptionPane.showMessageDialog(VentanaConceptos.this, mensaje, "Conceptos de Nómina", JOptionPane.INFORMATION_MESSAGE);
        }

        private void mostrarAdvertencia(String mensaje) {
            JOptionPane.showMessageDialog(VentanaConceptos.this, mensaje, "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }
}
