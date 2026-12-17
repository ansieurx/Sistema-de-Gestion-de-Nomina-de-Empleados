package GUI;

import DP.Departamento;
import DP.Empleado;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

/** CRUD de departamentos con asignación opcional de responsable. */
public class VentanaDepartamentos extends JPanel {
    private final Sesion sesion;
    private final List<Departamento> departamentos = new ArrayList<>();
    private final JTextField id = new JTextField(14), nombre = new JTextField(20), centro = new JTextField(16);
    private final JTextField telefono = new JTextField(14), correo = new JTextField(20);
    private final JComboBox<Empleado> responsable = new JComboBox<>();
    private final JComboBox<String> estado = new JComboBox<>(new String[]{"ACT", "INA"});
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código", "Nombre", "Centro de costo", "Responsable", "Teléfono", "Correo", "Estado"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JButton guardar = new JButton("Guardar"), actualizar = new JButton("Actualizar"), eliminar = new JButton("Eliminar");

    public VentanaDepartamentos(Sesion sesion) {
        this.sesion = sesion;
        construirInterfaz(); aplicarPermisos(); cargarCatalogos(); cargarDatos(); precargarSiguienteCodigo();
    }
    private void construirInterfaz() {
        JPanel principal = new JPanel(new BorderLayout(8, 8)); principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        configurarCampos();
        JPanel formulario = new JPanel(new GridBagLayout()); formulario.setBorder(BorderFactory.createTitledBorder("Datos del departamento"));
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(4, 6, 4, 10); gbc.anchor = GridBagConstraints.WEST;
        agregarPar(formulario, gbc, 0, 0, EstiloFormularioUtil.etiquetaObligatoria("Código"), id);
        agregarPar(formulario, gbc, 0, 2, EstiloFormularioUtil.etiquetaObligatoria("Nombre"), nombre);
        agregarPar(formulario, gbc, 1, 0, EstiloFormularioUtil.etiquetaOpcional("Centro de costo"), centro);
        agregarPar(formulario, gbc, 1, 2, EstiloFormularioUtil.etiquetaObligatoria("Teléfono (10 dígitos)"), telefono);
        agregarPar(formulario, gbc, 2, 0, EstiloFormularioUtil.etiquetaObligatoria("Correo"), correo);
        agregarPar(formulario, gbc, 2, 2, EstiloFormularioUtil.etiquetaOpcional("Responsable"), responsable);
        agregarPar(formulario, gbc, 3, 0, EstiloFormularioUtil.etiquetaObligatoria("Estado"), estado);
        JPanel botones = new JPanel(new FlowLayout()); JButton nuevo = new JButton("Nuevo / Limpiar"); JButton cerrar = new JButton("Cerrar");
        nuevo.addActionListener(e -> limpiar()); guardar.addActionListener(e -> guardar()); actualizar.addActionListener(e -> actualizar());
        eliminar.addActionListener(e -> eliminar()); cerrar.addActionListener(e -> {
            Container parent = getParent();
            if (parent != null) { parent.remove(this); parent.revalidate(); parent.repaint(); }
        });
        botones.add(nuevo); botones.add(guardar); botones.add(actualizar); botones.add(eliminar); botones.add(cerrar);
        JPanel superior = new JPanel(new BorderLayout(0, 6));
        superior.add(EstiloFormularioUtil.crearBannerInstruccion(
                "Instrucción: Complete los campos requeridos del formulario de la opción seleccionada. Los campos con * son obligatorios."
        ), BorderLayout.NORTH);
        superior.add(formulario, BorderLayout.CENTER); superior.add(botones, BorderLayout.SOUTH);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { cargarSeleccion(); }
        });
        principal.add(superior, BorderLayout.NORTH); principal.add(new JScrollPane(tabla), BorderLayout.CENTER);
        setLayout(new BorderLayout()); add(principal, BorderLayout.CENTER);
    }
    private void configurarCampos() {
        EstiloFormularioUtil.configurarCampoCodigo(id);
        EstiloFormularioUtil.aplicarTamanoCampo(nombre, 200);
        EstiloFormularioUtil.aplicarTamanoCampo(centro, 200);
        EstiloFormularioUtil.aplicarTamanoCampo(telefono, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(correo, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(responsable, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(estado, 120);
        FiltroEntradaUtil.aplicarSoloLetras(nombre, 50);
        FiltroEntradaUtil.aplicarLongitudMaxima(centro, 50, true);
        FiltroEntradaUtil.aplicarSoloDigitos(telefono, 10);
        FiltroEntradaUtil.aplicarLongitudMaxima(correo, 50, false);
    }
    private void agregarPar(JPanel p, GridBagConstraints gbc, int fila, int col, JLabel etiqueta, java.awt.Component componente) {
        gbc.gridy = fila; gbc.gridx = col; gbc.weightx = 0.0; p.add(etiqueta, gbc);
        gbc.gridx = col + 1; gbc.weightx = 0.5; p.add(componente, gbc);
    }
    private void aplicarPermisos() {
        boolean consulta = sesion == null || sesion.esSoloConsulta();
        for (JTextField f : new JTextField[]{nombre, centro, telefono, correo}) f.setEditable(!consulta);
        estado.setEnabled(!consulta); responsable.setEnabled(!consulta); guardar.setEnabled(!consulta); actualizar.setEnabled(!consulta); eliminar.setEnabled(!consulta);
    }
    private void cargarCatalogos() {
        if (sesion == null || sesion.getConexionActiva() == null) return;
        try {
            responsable.removeAllItems();
            responsable.addItem(null);
            for (Empleado e : Empleado.consultarTodosDP(sesion.getConexionActiva())) responsable.addItem(e);
        } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void cargarDatos() {
        if (sesion == null || sesion.getConexionActiva() == null) return;
        try {
            departamentos.clear(); departamentos.addAll(Departamento.consultarTodosDP(sesion.getConexionActiva())); modelo.setRowCount(0);
            for (Departamento d : departamentos) modelo.addRow(new Object[]{d.getIdDepartamentos(), d.getDepNombre(), d.getDepCentroCostos(),
                    d.getNombreResponsable() == null || d.getNombreResponsable().isBlank() ? "Sin asignar" : d.getNombreResponsable(),
                    d.getDepTelefono(), d.getDepMail(), d.getDepEstado()});
        } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private Departamento formulario() {
        Departamento d = new Departamento(id.getText(), nombre.getText(), centro.getText(),
                responsable.isEnabled() && responsable.getSelectedItem() instanceof Empleado e ? e.getIdEmpleado() : null,
                telefono.getText(), correo.getText(), (String) estado.getSelectedItem());
        return d;
    }
    private void guardar() {
        try {
            Departamento d = formulario();
            if (d.registrarDP(sesion.getConexionActiva())) {
                aviso(d.getIdEmpleadoResponsable() == null
                        ? "Departamento creado sin responsable asignado."
                        : "Departamento creado con responsable asignado.");
                cargarDatos();
                limpiar();
            }
        } catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void actualizar() {
        try {
            Departamento d = formulario();
            if (d.actualizarDP(sesion.getConexionActiva())) { aviso("Departamento actualizado."); cargarDatos(); limpiar(); }
            else aviso("No se encontró el departamento.");
        } catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void eliminar() {
        Departamento d = formulario();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el departamento " + d.getIdDepartamentos() + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { if (d.eliminarDP(sesion.getConexionActiva())) { cargarDatos(); limpiar(); } else aviso("No se encontró el departamento."); }
        catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow(); if (fila < 0) return;
        Departamento d = departamentos.get(tabla.convertRowIndexToModel(fila)); id.setText(d.getIdDepartamentos()); id.setEditable(false);
        nombre.setText(d.getDepNombre()); centro.setText(d.getDepCentroCostos()); telefono.setText(d.getDepTelefono()); correo.setText(d.getDepMail()); estado.setSelectedItem(d.getDepEstado());
        seleccionarResponsable(d.getIdEmpleadoResponsable());
        // El selector queda habilitado en edición para asignar, cambiar o retirar al responsable.
        if (sesion == null || !sesion.esSoloConsulta()) responsable.setEnabled(true);
    }
    private void seleccionarResponsable(String idEmpleado) {
        responsable.setSelectedItem(null);
        if (idEmpleado == null) return;
        for (int i = 0; i < responsable.getItemCount(); i++) {
            Empleado item = responsable.getItemAt(i);
            if (item != null && idEmpleado.equals(item.getIdEmpleado())) responsable.setSelectedIndex(i);
        }
    }
    private void limpiar() {
        id.setText(""); nombre.setText(""); centro.setText(""); telefono.setText(""); correo.setText(""); estado.setSelectedItem("ACT");
        tabla.clearSelection(); seleccionarResponsable(null);
        boolean editable = sesion == null || !sesion.esSoloConsulta();
        responsable.setEnabled(editable);
        precargarSiguienteCodigo();
    }
    private void precargarSiguienteCodigo() {
        if (sesion == null || sesion.getConexionActiva() == null || (sesion != null && sesion.esSoloConsulta())) return;
        try { id.setText(Departamento.generarSiguienteCodigoDP(sesion.getConexionActiva())); }
        catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void aviso(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Departamentos", JOptionPane.INFORMATION_MESSAGE); }
    private void validacion(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE); }
}
