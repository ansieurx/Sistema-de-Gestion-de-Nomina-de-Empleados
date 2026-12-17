package GUI;

import DP.Cargo;
import DP.Departamento;
import DP.Empleado;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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

/** Pantalla de administración de empleados organizada en tres paneles. */
public class VentanaEmpleados extends JPanel {
    private final Sesion sesion;
    private final List<Empleado> empleados = new ArrayList<>();
    private final PanelDatosPersonales personales = new PanelDatosPersonales();
    private final PanelDatosLaborales laborales = new PanelDatosLaborales();
    private final PanelDatosFinancieros financieros = new PanelDatosFinancieros();
    private final PanelCargasFamiliares cargasFamiliares;
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código", "Cédula", "Empleado", "Estado"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtBuscar = new JTextField(20);
    private final JButton btnBuscar = new JButton("Buscar"), btnMostrarTodos = new JButton("Mostrar Todos");
    private final JButton guardar = new JButton("Guardar"), actualizar = new JButton("Actualizar");
    private final JButton btnInactivar = new JButton("Dar de Baja (Inactivar)");
    private final JButton btnReintegrar = new JButton("Reintegrar");

    public VentanaEmpleados(Sesion sesion) {
        this.sesion = sesion;
        this.cargasFamiliares = new PanelCargasFamiliares(sesion);
        construirInterfaz(); cargarCatalogos(); aplicarPermisos(); cargarDatos(); precargarSiguienteCodigo();
    }
    private void construirInterfaz() {
        JTabbedPane tabs = new JTabbedPane(); tabs.addTab("Datos personales", new JScrollPane(personales));
        tabs.addTab("Datos laborales", new JScrollPane(laborales)); tabs.addTab("Datos financieros", new JScrollPane(financieros));
        tabs.addTab("Cargas familiares", new JScrollPane(cargasFamiliares));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) cargarSeleccion(); });
        JPanel botones = new JPanel(new FlowLayout()); JButton nuevo = new JButton("Nuevo / Limpiar"), cerrar = new JButton("Cerrar");
        nuevo.addActionListener(e -> limpiar()); guardar.addActionListener(e -> guardar()); actualizar.addActionListener(e -> actualizar());
        btnInactivar.addActionListener(e -> inactivar()); btnReintegrar.addActionListener(e -> reintegrar()); cerrar.addActionListener(e -> {
            Container parent = getParent();
            if (parent != null) { parent.remove(this); parent.revalidate(); parent.repaint(); }
        });
        botones.add(nuevo); botones.add(guardar); botones.add(actualizar); botones.add(btnInactivar); botones.add(btnReintegrar); botones.add(cerrar);
        JPanel datos = new JPanel(new BorderLayout()); datos.add(tabs, BorderLayout.CENTER); datos.add(botones, BorderLayout.SOUTH);
        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        EstiloFormularioUtil.aplicarTamanoCampo(txtBuscar, 220);
        FiltroEntradaUtil.aplicarLongitudMaxima(txtBuscar, 50, true);
        barraBusqueda.add(new JLabel("Buscar (apellido o código):")); barraBusqueda.add(txtBuscar);
        barraBusqueda.add(btnBuscar); barraBusqueda.add(btnMostrarTodos);
        txtBuscar.addActionListener(e -> buscar());
        btnBuscar.addActionListener(e -> buscar());
        btnMostrarTodos.addActionListener(e -> { txtBuscar.setText(""); cargarDatos(); });
        JScrollPane lista = new JScrollPane(tabla); lista.setPreferredSize(new Dimension(880, 170));
        JPanel panelTabla = new JPanel(new BorderLayout(4, 4));
        panelTabla.add(barraBusqueda, BorderLayout.NORTH); panelTabla.add(lista, BorderLayout.CENTER);
        JLabel banner = EstiloFormularioUtil.crearBannerInstruccion(
                "Instrucción: Complete las tres secciones del colaborador (Datos Personales, Datos Laborales y Datos Financieros) antes de guardar. Los campos con * son obligatorios."
        );
        setLayout(new BorderLayout(8, 8)); add(banner, BorderLayout.NORTH); add(datos, BorderLayout.CENTER); add(panelTabla, BorderLayout.SOUTH);
    }
    private void aplicarPermisos() {
        boolean editar = sesion != null && !sesion.esSoloConsulta();
        guardar.setEnabled(editar); actualizar.setEnabled(editar);
        personales.setEditable(editar); laborales.setEditable(editar); financieros.setEditable(editar);
        cargasFamiliares.setEditable(editar);
        actualizarBotonesEstado(null);
    }
    private void actualizarBotonesEstado(Empleado seleccionado) {
        boolean editar = sesion != null && !sesion.esSoloConsulta();
        if (!editar || seleccionado == null) {
            btnInactivar.setEnabled(false);
            btnReintegrar.setEnabled(false);
            return;
        }
        boolean activo = seleccionado.estaActivo();
        btnInactivar.setEnabled(activo);
        btnReintegrar.setEnabled(!activo);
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
            List<Empleado> todos = Empleado.consultarTodosDP(sesion.getConexionActiva());
            refrescarTabla(todos);
            cargasFamiliares.cargarEmpleados(todos);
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
    private void inactivar() {
        String idEmpleado = obtenerIdSeleccionado();
        if (idEmpleado == null) { aviso("Seleccione un empleado de la tabla para inactivarlo."); return; }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea inactivar al empleado seleccionado? Se conservará todo su historial.",
                "Confirmar Baja Lógica",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacion != JOptionPane.YES_OPTION) return;
        try {
            Empleado.inactivarEmpleadoDP(sesion.getConexionActiva(), idEmpleado);
            aviso("Empleado inactivado correctamente (estado INA).");
            cargarDatos();
            limpiar();
        } catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void reintegrar() {
        String idEmpleado = obtenerIdSeleccionado();
        if (idEmpleado == null) { aviso("Seleccione un empleado de la tabla para reintegrarlo."); return; }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea reintegrar al empleado seleccionado a estado activo (ACT)?",
                "Confirmar Reintegro",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacion != JOptionPane.YES_OPTION) return;
        try {
            Empleado.reintegrarEmpleadoDP(sesion.getConexionActiva(), idEmpleado);
            aviso("Empleado reintegrado correctamente (estado ACT).");
            cargarDatos();
            limpiar();
        } catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private String obtenerIdSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return null;
        return String.valueOf(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0)).trim();
    }
    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow(); if (fila < 0) return;
        Empleado e = empleados.get(tabla.convertRowIndexToModel(fila));
        personales.cargar(e); laborales.cargar(e); financieros.cargar(e);
        cargasFamiliares.seleccionarEmpleado(e);
        actualizarBotonesEstado(e);
    }
    private void limpiar() {
        tabla.clearSelection(); personales.limpiar(); laborales.limpiar(); financieros.limpiar(); cargasFamiliares.limpiarFormulario(); aplicarPermisos(); precargarSiguienteCodigo();
    }
    private void precargarSiguienteCodigo() {
        if (sesion == null || sesion.getConexionActiva() == null || sesion.esSoloConsulta()) return;
        try { personales.setCodigoSugerido(Empleado.generarSiguienteCodigoDP(sesion.getConexionActiva())); }
        catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void aviso(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Empleados", JOptionPane.INFORMATION_MESSAGE); }
    private void validacion(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE); }
}
