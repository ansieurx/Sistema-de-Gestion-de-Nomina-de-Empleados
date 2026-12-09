package GUI;

import DP.Cargo;
import DP.Departamento;
import DP.Empleado;
import DP.HistorialSalario;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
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

/** Pantalla de administración de empleados organizada en tres paneles. */
public class VentanaEmpleados extends JFrame {
    private final Sesion sesion;
    private final List<Empleado> empleados = new ArrayList<>();
    private final PanelDatosPersonales personales = new PanelDatosPersonales();
    private final PanelDatosLaborales laborales = new PanelDatosLaborales();
    private final PanelDatosFinancieros financieros = new PanelDatosFinancieros();
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código", "Cédula", "Empleado", "Estado"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtBuscar = new JTextField(20);
    private final JButton btnBuscar = new JButton("Buscar"), btnMostrarTodos = new JButton("Mostrar Todos");
    private final JButton guardar = new JButton("Guardar"), actualizar = new JButton("Actualizar");
    private final JButton btnInactivar = new JButton("Dar de Baja (Inactivar)");
    private final JButton btnReintegrar = new JButton("Reintegrar");
    private final JButton btnHistorial = new JButton("Ver Historial Salarial");

    public VentanaEmpleados(Sesion sesion) {
        this.sesion = sesion; setTitle("Gestión de Empleados"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(920, 700); setLocationRelativeTo(null); construirInterfaz(); cargarCatalogos(); aplicarPermisos(); cargarDatos();
    }
    private void construirInterfaz() {
        JTabbedPane tabs = new JTabbedPane(); tabs.addTab("Datos personales", new JScrollPane(personales));
        tabs.addTab("Datos laborales", new JScrollPane(laborales)); tabs.addTab("Datos financieros", new JScrollPane(financieros));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) cargarSeleccion(); });
        JPanel botones = new JPanel(new FlowLayout()); JButton nuevo = new JButton("Nuevo / Limpiar"), cerrar = new JButton("Cerrar");
        nuevo.addActionListener(e -> limpiar()); guardar.addActionListener(e -> guardar()); actualizar.addActionListener(e -> actualizar());
        btnInactivar.addActionListener(e -> inactivar()); btnReintegrar.addActionListener(e -> reintegrar());
        btnHistorial.addActionListener(e -> verHistorialSalarial()); cerrar.addActionListener(e -> dispose());
        botones.add(nuevo); botones.add(guardar); botones.add(actualizar);
        botones.add(btnInactivar); botones.add(btnReintegrar); botones.add(btnHistorial); botones.add(cerrar);
        JPanel datos = new JPanel(new BorderLayout()); datos.add(tabs, BorderLayout.CENTER); datos.add(botones, BorderLayout.SOUTH);
        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraBusqueda.add(new JLabel("Buscar (apellido o código):")); barraBusqueda.add(txtBuscar);
        barraBusqueda.add(btnBuscar); barraBusqueda.add(btnMostrarTodos);
        txtBuscar.addActionListener(e -> buscar());
        btnBuscar.addActionListener(e -> buscar());
        btnMostrarTodos.addActionListener(e -> { txtBuscar.setText(""); cargarDatos(); });
        JScrollPane lista = new JScrollPane(tabla); lista.setPreferredSize(new Dimension(880, 170));
        JPanel panelTabla = new JPanel(new BorderLayout(4, 4));
        panelTabla.add(barraBusqueda, BorderLayout.NORTH); panelTabla.add(lista, BorderLayout.CENTER);
        setLayout(new BorderLayout(8, 8)); add(datos, BorderLayout.CENTER); add(panelTabla, BorderLayout.SOUTH);
    }
    private void aplicarPermisos() {
        boolean editar = sesion != null && !sesion.esSoloConsulta();
        guardar.setEnabled(editar); actualizar.setEnabled(editar);
        personales.setEditable(editar); laborales.setEditable(editar); financieros.setEditable(editar);
        actualizarBotonesSeleccion(null);
    }
    private void cargarCatalogos() {
        if (sesion == null || sesion.getConexionActiva() == null) return;
        try {
            laborales.cargarCatalogos(Cargo.consultarTodosDP(sesion.getConexionActiva()), Departamento.consultarTodosDP(sesion.getConexionActiva()));
        }
        catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void cargarDatos() {
        if (sesion == null || sesion.getConexionActiva() == null) return;
        try {
            refrescarTabla(Empleado.consultarTodosDP(sesion.getConexionActiva()));
        } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void buscar() {
        if (sesion == null || sesion.getConexionActiva() == null) return;
        try {
            refrescarTabla(Empleado.buscarPorCriterioDP(sesion.getConexionActiva(), txtBuscar.getText()));
        } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void refrescarTabla(List<Empleado> lista) {
        empleados.clear(); empleados.addAll(lista); modelo.setRowCount(0);
        for (Empleado e : empleados) {
            modelo.addRow(new Object[]{e.getIdEmpleado(), e.getEmpCedula(), e.getEmpNombre1() + " " + e.getEmpApellido1(), e.getEmpEstado()});
        }
        actualizarBotonesSeleccion(null);
    }
    private Empleado leerFormulario() {
        Empleado e = personales.aplicarA(new Empleado()); laborales.aplicarA(e); financieros.aplicarA(e); return e;
    }
    private void guardar() {
        try { if (leerFormulario().registrarDP(sesion.getConexionActiva())) { aviso("Empleado registrado."); cargarDatos(); limpiar(); } }
        catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void actualizar() {
        try {
            Empleado emp = leerFormulario();
            String usuario = sesion != null ? sesion.getUsuario() : null;
            if (emp.actualizarDP(sesion.getConexionActiva(), usuario)) {
                aviso("Datos del empleado actualizados correctamente");
                cargarDatos();
                limpiar();
            } else {
                aviso("No se encontró el empleado.");
            }
        } catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private Empleado obtenerEmpleadoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return null;
        return empleados.get(tabla.convertRowIndexToModel(fila));
    }
    private void actualizarBotonesSeleccion(Empleado seleccionado) {
        boolean haySeleccion = seleccionado != null;
        btnHistorial.setEnabled(haySeleccion);
        boolean puedeEditar = sesion != null && !sesion.esSoloConsulta();
        if (!puedeEditar || !haySeleccion) {
            btnInactivar.setEnabled(false);
            btnReintegrar.setEnabled(false);
            return;
        }
        String estado = seleccionado.getEmpEstado();
        btnInactivar.setEnabled("ACT".equals(estado));
        btnReintegrar.setEnabled("INA".equals(estado));
    }
    private void inactivar() {
        Empleado seleccionado = obtenerEmpleadoSeleccionado();
        if (seleccionado == null) { aviso("Seleccione un empleado de la tabla."); return; }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea inactivar al empleado seleccionado? Se conservará todo su historial.",
                "Confirmar baja lógica", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) return;
        try {
            Empleado.inactivarEmpleadoDP(sesion.getConexionActiva(), seleccionado.getIdEmpleado());
            aviso("Empleado inactivado correctamente (estado INA).");
            cargarDatos();
            limpiar();
        } catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void reintegrar() {
        Empleado seleccionado = obtenerEmpleadoSeleccionado();
        if (seleccionado == null) { aviso("Seleccione un empleado de la tabla."); return; }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea reintegrar al empleado seleccionado a estado activo (ACT)?",
                "Confirmar reintegro", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) return;
        try {
            Empleado.reintegrarEmpleadoDP(sesion.getConexionActiva(), seleccionado.getIdEmpleado());
            aviso("Empleado reintegrado correctamente (estado ACT).");
            cargarDatos();
            limpiar();
        } catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void verHistorialSalarial() {
        Empleado seleccionado = obtenerEmpleadoSeleccionado();
        if (seleccionado == null || sesion == null || sesion.getConexionActiva() == null) return;
        try {
            List<HistorialSalario> historial = HistorialSalario.consultarPorEmpleadoDP(
                    sesion.getConexionActiva(), seleccionado.getIdEmpleado());
            if (historial.isEmpty()) {
                aviso("El empleado no tiene registros en su historial salarial.");
                return;
            }
            DefaultTableModel modeloHist = new DefaultTableModel(
                    new String[]{"Código", "Sueldo", "Fecha Cambio", "Motivo"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            for (HistorialSalario h : historial) {
                modeloHist.addRow(new Object[]{
                        h.getIdHistSalario(), String.format("%.2f", h.getHsSueldo()),
                        h.getHsFechaCambio(), h.getHsMotivo()
                });
            }
            JTable tablaHist = new JTable(modeloHist);
            tablaHist.setPreferredScrollableViewportSize(new Dimension(620, 220));
            JOptionPane.showMessageDialog(this, new JScrollPane(tablaHist),
                    "Historial Salarial - " + seleccionado.getIdEmpleado(), JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void cargarSeleccion() {
        Empleado e = obtenerEmpleadoSeleccionado();
        if (e == null) { actualizarBotonesSeleccion(null); return; }
        personales.cargar(e); laborales.cargar(e); financieros.cargar(e);
        actualizarBotonesSeleccion(e);
    }
    private void limpiar() { tabla.clearSelection(); personales.limpiar(); laborales.limpiar(); financieros.limpiar(); aplicarPermisos(); }
    private void aviso(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Empleados", JOptionPane.INFORMATION_MESSAGE); }
    private void validacion(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE); }
}
