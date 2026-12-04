package GUI;

import DP.Cargo;
import DP.Departamento;
import DP.Empleado;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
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
    private final JButton guardar = new JButton("Guardar"), actualizar = new JButton("Actualizar"), eliminar = new JButton("Eliminar");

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
        eliminar.addActionListener(e -> eliminar()); cerrar.addActionListener(e -> dispose());
        botones.add(nuevo); botones.add(guardar); botones.add(actualizar); botones.add(eliminar); botones.add(cerrar);
        JPanel datos = new JPanel(new BorderLayout()); datos.add(tabs, BorderLayout.CENTER); datos.add(botones, BorderLayout.SOUTH);
        JScrollPane lista = new JScrollPane(tabla); lista.setPreferredSize(new Dimension(880, 180));
        setLayout(new BorderLayout(8, 8)); add(datos, BorderLayout.CENTER); add(lista, BorderLayout.SOUTH);
    }
    private void aplicarPermisos() {
        boolean editar = sesion != null && !sesion.esSoloConsulta();
        guardar.setEnabled(editar); actualizar.setEnabled(editar); eliminar.setEnabled(editar);
        personales.setEditable(editar); laborales.setEditable(editar); financieros.setEditable(editar);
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
            empleados.clear(); empleados.addAll(Empleado.consultarTodosDP(sesion.getConexionActiva())); modelo.setRowCount(0);
            for (Empleado e : empleados) modelo.addRow(new Object[]{e.getIdEmpleado(), e.getEmpCedula(), e.getEmpNombre1() + " " + e.getEmpApellido1(), e.getEmpEstado()});
        } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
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
            if (leerFormulario().actualizarDP(sesion.getConexionActiva())) { aviso("Empleado actualizado."); cargarDatos(); limpiar(); }
            else aviso("No se encontró el empleado.");
        } catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { aviso("Seleccione un empleado de la tabla para eliminarlo."); return; }
        Empleado e = new Empleado(); e.setIdEmpleado(String.valueOf(modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0)));
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el empleado " + e.getIdEmpleado() + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { if (e.eliminarDP(sesion.getConexionActiva())) { cargarDatos(); limpiar(); } else aviso("No se encontró el empleado."); }
        catch (IllegalArgumentException ex) { validacion(ex); } catch (SQLException ex) { ManejadorErroresSQL.mostrarError(this, ex); }
    }
    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow(); if (fila < 0) return;
        Empleado e = empleados.get(tabla.convertRowIndexToModel(fila)); personales.cargar(e); laborales.cargar(e); financieros.cargar(e);
    }
    private void limpiar() { tabla.clearSelection(); personales.limpiar(); laborales.limpiar(); financieros.limpiar(); }
    private void aviso(String mensaje) { JOptionPane.showMessageDialog(this, mensaje, "Empleados", JOptionPane.INFORMATION_MESSAGE); }
    private void validacion(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE); }
}
