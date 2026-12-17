package GUI;

import DP.CargaFamiliar;
import DP.Empleado;
import DP.Sesion;
import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import util.EstiloFormularioUtil;
import util.FiltroEntradaUtil;
import util.ManejadorErroresSQL;

/** Panel de gestión de cargas familiares asociado a la ficha del empleado (HU-14). */
public class PanelCargasFamiliares extends JPanel {

    private static final String[] SEXOS = {"M", "F"};
    private static final String[] PARENTESCOS = {"Hijo/a", "Cónyuge", "Padre", "Madre", "Otro"};
    private static final String[] ESTADOS_CIVILES = {"SOL", "CAS", "DIV", "VIU", "ULIB"};
    private static final String[] DEPENDENCIAS = {"Dependiente", "Estudiante", "Discapacidad", "Adulto Mayor"};

    private final Sesion sesion;
    private final List<CargaFamiliar> cargasActuales = new ArrayList<>();

    private final JComboBox<Empleado> cmbEmpleado = new JComboBox<>();
    private final JTextField txtCodigo = new JTextField(12);
    private final JTextField txtCedula = new JTextField(14);
    private final JTextField txtNombre1 = new JTextField(16);
    private final JTextField txtNombre2 = new JTextField(16);
    private final JTextField txtApellido1 = new JTextField(16);
    private final JTextField txtApellido2 = new JTextField(16);
    private final JComboBox<String> cmbSexo = new JComboBox<>(SEXOS);
    private final JDateChooser dcFechaNacimiento = new JDateChooser();
    private final JComboBox<String> cmbParentesco = new JComboBox<>(PARENTESCOS);
    private final JComboBox<String> cmbEstadoCivil = new JComboBox<>(ESTADOS_CIVILES);
    private final JComboBox<String> cmbDependencia = new JComboBox<>(DEPENDENCIAS);
    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"ACT", "INAC"});

    private final JButton btnNuevo = new JButton("Nueva Carga");
    private final JButton btnGuardar = new JButton("Guardar Carga");
    private final JButton btnActualizar = new JButton("Actualizar Carga");
    private final JButton btnCambiarEstado = new JButton("Inactivar / Activar");

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Cédula", "Apellidos y Nombres", "Sexo", "Fecha Nac.", "Parentesco", "Est. Civil", "Dependencia", "Estado"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private boolean cargandoCombo;

    public PanelCargasFamiliares(Sesion sesion) {
        this.sesion = sesion;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        configurarCampos();
        construirInterfaz();
        aplicarPermisos();
        precargarSiguienteCodigo();
    }

    private void configurarCampos() {
        EstiloFormularioUtil.aplicarTamanoCampo(cmbEmpleado, 260);
        EstiloFormularioUtil.configurarCampoCodigo(txtCodigo);
        EstiloFormularioUtil.aplicarTamanoCampo(txtCedula, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(txtNombre1, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(txtNombre2, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(txtApellido1, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(txtApellido2, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(cmbSexo, 100);
        EstiloFormularioUtil.configurarDateChooser(dcFechaNacimiento);
        EstiloFormularioUtil.aplicarTamanoCampo(cmbParentesco, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(cmbEstadoCivil, 120);
        EstiloFormularioUtil.aplicarTamanoCampo(cmbDependencia, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(cmbEstado, 100);
        cmbEstado.setEnabled(false);

        FiltroEntradaUtil.aplicarSoloDigitos(txtCedula, 10);
        FiltroEntradaUtil.aplicarSoloLetras(txtNombre1, 20);
        FiltroEntradaUtil.aplicarSoloLetras(txtNombre2, 20);
        FiltroEntradaUtil.aplicarSoloLetras(txtApellido1, 20);
        FiltroEntradaUtil.aplicarSoloLetras(txtApellido2, 20);
    }

    private void construirInterfaz() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Registro de Cargas Familiares"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 10);
        gbc.anchor = GridBagConstraints.WEST;

        agregarPar(formulario, gbc, 0, 0, EstiloFormularioUtil.etiquetaObligatoria("Empleado:"), cmbEmpleado);
        agregarPar(formulario, gbc, 0, 2, EstiloFormularioUtil.etiquetaObligatoria("Código carga:"), txtCodigo);

        agregarPar(formulario, gbc, 1, 0, EstiloFormularioUtil.etiquetaObligatoria("Cédula:"), txtCedula);
        agregarPar(formulario, gbc, 1, 2, EstiloFormularioUtil.etiquetaObligatoria("Fecha nacimiento:"), dcFechaNacimiento);

        agregarPar(formulario, gbc, 2, 0, EstiloFormularioUtil.etiquetaObligatoria("Primer nombre:"), txtNombre1);
        agregarPar(formulario, gbc, 2, 2, EstiloFormularioUtil.etiquetaOpcional("Segundo nombre:"), txtNombre2);

        agregarPar(formulario, gbc, 3, 0, EstiloFormularioUtil.etiquetaObligatoria("Primer apellido:"), txtApellido1);
        agregarPar(formulario, gbc, 3, 2, EstiloFormularioUtil.etiquetaOpcional("Segundo apellido:"), txtApellido2);

        agregarPar(formulario, gbc, 4, 0, EstiloFormularioUtil.etiquetaObligatoria("Sexo:"), cmbSexo);
        agregarPar(formulario, gbc, 4, 2, EstiloFormularioUtil.etiquetaObligatoria("Parentesco:"), cmbParentesco);

        agregarPar(formulario, gbc, 5, 0, EstiloFormularioUtil.etiquetaObligatoria("Estado civil:"), cmbEstadoCivil);
        agregarPar(formulario, gbc, 5, 2, EstiloFormularioUtil.etiquetaObligatoria("Dependencia:"), cmbDependencia);

        agregarPar(formulario, gbc, 6, 0, EstiloFormularioUtil.etiquetaObligatoria("Estado:"), cmbEstado);

        cmbEmpleado.addActionListener(e -> {
            if (!cargandoCombo) {
                cargarCargasDelEmpleadoSeleccionado();
            }
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnNuevo.addActionListener(e -> limpiarFormularioCarga());
        btnGuardar.addActionListener(e -> guardarCarga());
        btnActualizar.addActionListener(e -> actualizarCarga());
        btnCambiarEstado.addActionListener(e -> cambiarEstadoCarga());
        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnCambiarEstado);

        JPanel panelNorte = new JPanel(new BorderLayout(4, 4));
        panelNorte.add(formulario, BorderLayout.CENTER);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(780, 140));
        scroll.setBorder(BorderFactory.createTitledBorder("Cargas Familiares Registradas en la Ficha"));

        add(panelNorte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void agregarPar(JPanel panel, GridBagConstraints gbc, int fila, int col,
                            JLabel etiqueta, java.awt.Component campo) {
        gbc.gridy = fila;
        gbc.gridx = col;
        gbc.weightx = 0.0;
        panel.add(etiqueta, gbc);
        gbc.gridx = col + 1;
        gbc.weightx = 0.5;
        panel.add(campo, gbc);
    }

    public void cargarEmpleados(List<Empleado> empleados) {
        cargandoCombo = true;
        try {
            Empleado previo = (Empleado) cmbEmpleado.getSelectedItem();
            cmbEmpleado.removeAllItems();
            if (empleados != null) {
                for (Empleado emp : empleados) {
                    cmbEmpleado.addItem(emp);
                }
            }
            if (previo != null) {
                seleccionarEmpleado(previo);
            }
        } finally {
            cargandoCombo = false;
        }
        cargarCargasDelEmpleadoSeleccionado();
    }

    public void seleccionarEmpleado(Empleado empleado) {
        if (empleado == null || empleado.getIdEmpleado() == null) {
            return;
        }
        cargandoCombo = true;
        try {
            for (int i = 0; i < cmbEmpleado.getItemCount(); i++) {
                Empleado item = cmbEmpleado.getItemAt(i);
                if (item != null && empleado.getIdEmpleado().equalsIgnoreCase(item.getIdEmpleado())) {
                    cmbEmpleado.setSelectedIndex(i);
                    break;
                }
            }
        } finally {
            cargandoCombo = false;
        }
        cargarCargasDelEmpleadoSeleccionado();
    }

    public void setEditable(boolean editable) {
        boolean puedeAdministrar = editable && sesion != null && sesion.puedeAdministrarCargas();
        txtCedula.setEditable(puedeAdministrar);
        txtNombre1.setEditable(puedeAdministrar);
        txtNombre2.setEditable(puedeAdministrar);
        txtApellido1.setEditable(puedeAdministrar);
        txtApellido2.setEditable(puedeAdministrar);
        cmbSexo.setEnabled(puedeAdministrar);
        dcFechaNacimiento.setEnabled(puedeAdministrar);
        if (dcFechaNacimiento.getDateEditor().getUiComponent() instanceof JTextField editor) {
            editor.setEditable(false);
        }
        cmbParentesco.setEnabled(puedeAdministrar);
        cmbEstadoCivil.setEnabled(puedeAdministrar);
        cmbDependencia.setEnabled(puedeAdministrar);
        cmbEstado.setEnabled(false);
        actualizarEstadoBotones();
    }

    private void actualizarEstadoBotones() {
        boolean puedeAdministrar = sesion != null && sesion.puedeAdministrarCargas() && cmbParentesco.isEnabled();
        boolean haySeleccion = tabla.getSelectedRow() >= 0;
        btnNuevo.setEnabled(puedeAdministrar);
        btnGuardar.setEnabled(puedeAdministrar && !haySeleccion);
        btnActualizar.setEnabled(puedeAdministrar && haySeleccion);
        btnCambiarEstado.setEnabled(puedeAdministrar && haySeleccion);
    }

    private void aplicarPermisos() {
        boolean puedeAdministrar = sesion != null && sesion.puedeAdministrarCargas();
        setEditable(puedeAdministrar);
    }

    private void cargarCargasDelEmpleadoSeleccionado() {
        cargasActuales.clear();
        modelo.setRowCount(0);
        limpiarFormularioCarga();
        Empleado seleccionado = (Empleado) cmbEmpleado.getSelectedItem();
        if (seleccionado == null || sesion == null || sesion.getConexionActiva() == null) {
            return;
        }
        try {
            List<CargaFamiliar> lista = CargaFamiliar.consultarPorEmpleadoDP(
                    sesion.getConexionActiva(),
                    seleccionado.getIdEmpleado()
            );
            cargasActuales.addAll(lista);
            for (CargaFamiliar c : lista) {
                modelo.addRow(new Object[]{
                    c.getIdCarga(),
                    c.getCarCedula(),
                    c.getNombreCompleto(),
                    c.getCarSexo(),
                    c.getCarFechaNacimiento() != null ? c.getCarFechaNacimiento().toString() : "",
                    c.getCarParentesco(),
                    c.getCarEstadoCivil(),
                    c.getCarCondicionDependencia(),
                    c.getCarEstado()
                });
            }
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private CargaFamiliar leerFormulario() {
        Empleado empleado = (Empleado) cmbEmpleado.getSelectedItem();
        if (empleado == null) {
            throw new IllegalArgumentException("Debe seleccionar un empleado para registrar la carga familiar.");
        }
        CargaFamiliar c = new CargaFamiliar();
        c.setIdCarga(txtCodigo.getText());
        c.setIdEmpleado(empleado.getIdEmpleado());
        c.setCarCedula(txtCedula.getText());
        c.setCarNombre1(txtNombre1.getText());
        c.setCarNombre2(txtNombre2.getText());
        c.setCarApellido1(txtApellido1.getText());
        c.setCarApellido2(txtApellido2.getText());
        c.setCarSexo((String) cmbSexo.getSelectedItem());
        c.setCarFechaNacimiento(EstiloFormularioUtil.leerFecha(dcFechaNacimiento, "nacimiento"));
        c.setCarParentesco((String) cmbParentesco.getSelectedItem());
        c.setCarEstadoCivil((String) cmbEstadoCivil.getSelectedItem());
        c.setCarCondicionDependencia((String) cmbDependencia.getSelectedItem());
        c.setCarEstado((String) cmbEstado.getSelectedItem());
        return c;
    }

    private void guardarCarga() {
        if (sesion == null || !sesion.puedeAdministrarCargas()) {
            JOptionPane.showMessageDialog(this, "No tiene permisos para esta operación", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (tabla.getSelectedRow() >= 0) {
            JOptionPane.showMessageDialog(this, "Presione 'Nueva Carga' para registrar una nueva carga familiar o 'Actualizar Carga' para modificar la seleccionada.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            CargaFamiliar c = leerFormulario();
            if (c.registrarDP(sesion.getConexionActiva())) {
                JOptionPane.showMessageDialog(this, "Carga familiar registrada correctamente (estado ACT).", "Cargas Familiares", JOptionPane.INFORMATION_MESSAGE);
                cargarCargasDelEmpleadoSeleccionado();
                limpiarFormularioCarga();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void actualizarCarga() {
        if (sesion == null || !sesion.puedeAdministrarCargas()) {
            JOptionPane.showMessageDialog(this, "No tiene permisos para esta operación", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (tabla.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una carga familiar de la tabla para actualizar.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            CargaFamiliar c = leerFormulario();
            if (c.actualizarDP(sesion.getConexionActiva())) {
                JOptionPane.showMessageDialog(this, "Carga familiar actualizada correctamente.", "Cargas Familiares", JOptionPane.INFORMATION_MESSAGE);
                cargarCargasDelEmpleadoSeleccionado();
                limpiarFormularioCarga();
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró la carga familiar seleccionada para actualizar.", "Validación", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void cambiarEstadoCarga() {
        if (sesion == null || !sesion.puedeAdministrarCargas()) {
            JOptionPane.showMessageDialog(this, "No tiene permisos para esta operación", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una carga familiar de la tabla.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(fila);
        if (filaModelo < 0 || filaModelo >= cargasActuales.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione una carga familiar de la tabla.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CargaFamiliar seleccionada = cargasActuales.get(filaModelo);
        String nuevoEstado = seleccionada.estaActivo() ? "INAC" : "ACT";
        try {
            if (seleccionada.cambiarEstadoDP(sesion.getConexionActiva(), nuevoEstado)) {
                JOptionPane.showMessageDialog(this, "Estado actualizado a " + nuevoEstado + ".", "Cargas Familiares", JOptionPane.INFORMATION_MESSAGE);
                cargarCargasDelEmpleadoSeleccionado();
                limpiarFormularioCarga();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            actualizarEstadoBotones();
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(fila);
        if (filaModelo < 0 || filaModelo >= cargasActuales.size()) {
            actualizarEstadoBotones();
            return;
        }
        CargaFamiliar c = cargasActuales.get(filaModelo);
        txtCodigo.setText(c.getIdCarga());
        txtCedula.setText(c.getCarCedula());
        txtNombre1.setText(c.getCarNombre1());
        txtNombre2.setText(c.getCarNombre2());
        txtApellido1.setText(c.getCarApellido1());
        txtApellido2.setText(c.getCarApellido2());
        cmbSexo.setSelectedItem(c.getCarSexo());
        EstiloFormularioUtil.cargarFecha(dcFechaNacimiento, c.getCarFechaNacimiento());
        cmbParentesco.setSelectedItem(c.getCarParentesco());
        cmbEstadoCivil.setSelectedItem(c.getCarEstadoCivil());
        cmbDependencia.setSelectedItem(c.getCarCondicionDependencia());
        cmbEstado.setSelectedItem(c.getCarEstado());
        actualizarEstadoBotones();
    }

    public void limpiarFormulario() {
        limpiarFormularioCarga();
    }

    private void limpiarFormularioCarga() {
        tabla.clearSelection();
        txtCedula.setText("");
        txtNombre1.setText("");
        txtNombre2.setText("");
        txtApellido1.setText("");
        txtApellido2.setText("");
        cmbSexo.setSelectedIndex(0);
        dcFechaNacimiento.setDate(null);
        cmbParentesco.setSelectedIndex(0);
        cmbEstadoCivil.setSelectedIndex(0);
        cmbDependencia.setSelectedIndex(0);
        cmbEstado.setSelectedItem("ACT");
        precargarSiguienteCodigo();
        actualizarEstadoBotones();
    }

    private void precargarSiguienteCodigo() {
        if (sesion == null || sesion.getConexionActiva() == null || !sesion.puedeAdministrarCargas()) {
            return;
        }
        try {
            txtCodigo.setText(CargaFamiliar.generarSiguienteCodigoDP(sesion.getConexionActiva()));
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }
}
