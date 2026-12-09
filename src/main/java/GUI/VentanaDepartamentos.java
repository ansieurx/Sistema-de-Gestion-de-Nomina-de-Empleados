package GUI;

import DP.Departamento;
import DP.Empleado;
import DP.Sesion;
import MD.EmpleadoMD;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import util.ManejadorErroresSQL;
import util.TextoUtil;

/** CRUD de departamentos con asignación opcional de responsable. */
public class VentanaDepartamentos extends JFrame {
    private final Sesion sesion;
    private final List<Departamento> departamentos = new ArrayList<>();
    private final List<Departamento> departamentosFiltrados = new ArrayList<>();
    private final JTextField id = new JTextField(14), nombre = new JTextField(20), centro = new JTextField(16);
    private final JTextField telefono = new JTextField(14), correo = new JTextField(20), txtBuscar = new JTextField(20);
    private final JComboBox<Empleado> responsable = new JComboBox<>();
    private final JComboBox<String> estado = new JComboBox<>(new String[]{"ACT", "INAC"});
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código", "Nombre", "Responsable", "Teléfono", "Correo", "Estado"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JButton guardar = new JButton("Guardar"), actualizar = new JButton("Actualizar"), eliminar = new JButton("Eliminar");
    private final JButton btnBuscar = new JButton("Buscar"), btnMostrarTodos = new JButton("Mostrar Todos");

    public VentanaDepartamentos(Sesion sesion) {
        this.sesion = sesion; setTitle("Gestión de Departamentos"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 580); setLocationRelativeTo(null); construirInterfaz(); aplicarPermisos(); cargarCatalogos(); cargarDatos();
    }
    private void construirInterfaz() {
        JPanel principal = new JPanel(new BorderLayout(8, 8)); principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel formulario = new JPanel(new GridLayout(0, 4, 6, 6)); formulario.setBorder(BorderFactory.createTitledBorder("Datos del departamento"));
        agregar(formulario, "Código", id); agregar(formulario, "Nombre", nombre); agregar(formulario, "Centro de costos", centro);
        agregar(formulario, "Teléfono (10 dígitos)", telefono); agregar(formulario, "Correo", correo);
        agregar(formulario, "Responsable (asignar al editar)", responsable); agregar(formulario, "Estado", estado);
        JPanel botones = new JPanel(new FlowLayout()); JButton nuevo = new JButton("Nuevo / Limpiar"); JButton cerrar = new JButton("Cerrar");
        nuevo.addActionListener(e -> limpiar()); guardar.addActionListener(e -> guardar()); actualizar.addActionListener(e -> actualizar());
        eliminar.addActionListener(e -> eliminar()); cerrar.addActionListener(e -> dispose());
        botones.add(nuevo); botones.add(guardar); botones.add(actualizar); botones.add(eliminar); botones.add(cerrar);
        JPanel superior = new JPanel(new BorderLayout()); superior.add(formulario, BorderLayout.CENTER); superior.add(botones, BorderLayout.SOUTH);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { cargarSeleccion(); }
        });
        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraBusqueda.add(new JLabel("Buscar (código, nombre o centro):"));
        barraBusqueda.add(txtBuscar); barraBusqueda.add(btnBuscar); barraBusqueda.add(btnMostrarTodos);
        txtBuscar.addActionListener(e -> filtrarDepartamentos());
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { filtrarDepartamentos(); }
        });
        btnBuscar.addActionListener(e -> filtrarDepartamentos());
        btnMostrarTodos.addActionListener(e -> { txtBuscar.setText(""); filtrarDepartamentos(); });
        JPanel panelTabla = new JPanel(new BorderLayout(4, 4));
        panelTabla.add(barraBusqueda, BorderLayout.NORTH); panelTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);
        principal.add(superior, BorderLayout.NORTH); principal.add(panelTabla, BorderLayout.CENTER); setContentPane(principal);
    }
    private void agregar(JPanel p, String etiqueta, java.awt.Component componente) { p.add(new JLabel(etiqueta)); p.add(componente); }
    private void aplicarPermisos() {
        boolean consulta = sesion == null || sesion.esSoloConsulta();
        for (JTextField f : new JTextField[]{id, nombre, centro, telefono, correo}) f.setEditable(!consulta);
        estado.setEnabled(!consulta); responsable.setEnabled(false); guardar.setEnabled(!consulta); actualizar.setEnabled(!consulta); eliminar.setEnabled(!consulta);
    }
    private void cargarCatalogos() {
        if (sesion == null || sesion.getConexionActiva() == null) return;
        try {
            responsable.removeAllItems();
            for (Empleado e : EmpleadoMD.consultarTodos(sesion.getConexionActiva())) responsable.addItem(e);
        } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void cargarDatos() {
        if (sesion == null || sesion.getConexionActiva() == null) return;
        try {
<<<<<<< Updated upstream
            departamentos.clear(); departamentos.addAll(Departamento.consultarTodosDP(sesion.getConexionActiva())); modelo.setRowCount(0);
            for (Departamento d : departamentos) modelo.addRow(new Object[]{d.getIdDepartamentos(), d.getDepNombre(),
                    d.getNombreResponsable() == null || d.getNombreResponsable().isBlank() ? "Sin asignar" : d.getNombreResponsable(),
                    d.getDepTelefono(), d.getDepMail(), d.getDepEstado()});
=======
            departamentos.clear(); departamentos.addAll(Departamento.consultarTodosDP(sesion.getConexionActiva()));
            filtrarDepartamentos();
>>>>>>> Stashed changes
        } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void filtrarDepartamentos() {
        String filtro = TextoUtil.normalizarTexto(txtBuscar.getText());
        departamentosFiltrados.clear(); modelo.setRowCount(0);
        for (Departamento d : departamentos) {
            String codigo = TextoUtil.normalizarTexto(d.getIdDepartamentos());
            String nombreDep = TextoUtil.normalizarTexto(d.getDepNombre());
            String centroCostos = TextoUtil.normalizarTexto(d.getDepCentroCostos());
            if (filtro.isEmpty() || codigo.contains(filtro) || nombreDep.contains(filtro) || centroCostos.contains(filtro)) {
                departamentosFiltrados.add(d);
                modelo.addRow(new Object[]{d.getIdDepartamentos(), d.getDepNombre(), d.getDepCentroCostos(),
                        d.getNombreResponsable() == null || d.getNombreResponsable().isBlank() ? "Sin asignar" : d.getNombreResponsable(),
                        d.getDepTelefono(), d.getDepMail(), d.getDepEstado()});
            }
        }
    }
    private Departamento formulario() {
        Departamento d = new Departamento(id.getText(), nombre.getText(), centro.getText(),
                responsable.isEnabled() && responsable.getSelectedItem() instanceof Empleado e ? e.getIdEmpleado() : null,
                telefono.getText(), correo.getText(), (String) estado.getSelectedItem());
        return d;
    }
    private void guardar() {
        try {
            Departamento d = formulario(); d.setIdEmpleadoResponsable(null);
            if (d.registrarDP(sesion.getConexionActiva())) { aviso("Departamento creado sin responsable asignado."); cargarDatos(); limpiar(); }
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
        Departamento d = departamentosFiltrados.get(tabla.convertRowIndexToModel(fila)); id.setText(d.getIdDepartamentos()); id.setEditable(false);
        nombre.setText(d.getDepNombre()); centro.setText(d.getDepCentroCostos()); telefono.setText(d.getDepTelefono()); correo.setText(d.getDepMail()); estado.setSelectedItem(d.getDepEstado());
        seleccionarResponsable(d.getIdEmpleadoResponsable());
        // El selector queda habilitado en edición para asignar, cambiar o retirar al responsable.
        if (sesion == null || !sesion.esSoloConsulta()) responsable.setEnabled(true);
    }
    private void seleccionarResponsable(String idEmpleado) {
        responsable.setSelectedItem(null);
        for (int i=0;i<responsable.getItemCount();i++) if (responsable.getItemAt(i).getIdEmpleado().equals(idEmpleado)) responsable.setSelectedIndex(i);
    }
    private void limpiar() {
        id.setText(""); nombre.setText(""); centro.setText(""); telefono.setText(""); correo.setText(""); estado.setSelectedItem("ACT");
        tabla.clearSelection(); seleccionarResponsable(null); id.setEditable(sesion == null || !sesion.esSoloConsulta());
        responsable.setEnabled(false);
    }
    private void aviso(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Departamentos", JOptionPane.INFORMATION_MESSAGE); }
    private void validacion(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE); }
}
