package GUI;

import DP.Cargo;
import DP.Departamento;
import DP.Empleado;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Adscripción y condiciones laborales del empleado. */
public class PanelDatosLaborales extends JPanel {
    private final JComboBox<Cargo> cargo = new JComboBox<>();
    private final JComboBox<Departamento> departamento = new JComboBox<>();
    private final JComboBox<String> contrato = new JComboBox<>(new String[]{"Temporal", "Permanente", "Tercerizado", "Servicios Profesionales"});
    private final JComboBox<String> estado = new JComboBox<>(new String[]{"ACT", "INA"});
    private final JTextField ingreso = new JTextField(20);

    public PanelDatosLaborales() {
        super(new GridLayout(0, 2, 6, 6));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(new JLabel("Cargo")); add(cargo); add(new JLabel("Departamento")); add(departamento);
        add(new JLabel("Tipo de contrato")); add(contrato); add(new JLabel("Fecha de ingreso (AAAA-MM-DD)")); add(ingreso);
        add(new JLabel("Estado")); add(estado);
        estado.setEnabled(false);
    }
    public void cargarCatalogos(List<Cargo> cargos, List<Departamento> departamentos) {
        cargo.removeAllItems(); for (Cargo c : cargos) cargo.addItem(c);
        departamento.removeAllItems(); for (Departamento d : departamentos) departamento.addItem(d);
    }
    public void cargar(Empleado e) {
        seleccionarCargo(e.getIdRol()); seleccionarDepartamento(e.getIdDepartamentos());
        contrato.setSelectedItem(e.getEmpTipoContrato()); estado.setSelectedItem(e.getEmpEstado());
        PanelDatosPersonales.fecha(ingreso, e.getEmpFechaIngreso());
    }
    public void aplicarA(Empleado e) {
        Cargo c = (Cargo) cargo.getSelectedItem(); Departamento d = (Departamento) departamento.getSelectedItem();
        e.setIdRol(c == null ? null : c.getIdRol()); e.setIdDepartamentos(d == null ? null : d.getIdDepartamentos());
        e.setEmpTipoContrato((String) contrato.getSelectedItem()); e.setEmpEstado((String) estado.getSelectedItem());
        e.setEmpFechaIngreso(PanelDatosPersonales.parsear(ingreso, "ingreso"));
    }
    public void limpiar() {
        if (cargo.getItemCount() > 0) cargo.setSelectedIndex(0);
        if (departamento.getItemCount() > 0) departamento.setSelectedIndex(0);
        contrato.setSelectedIndex(0); estado.setSelectedItem("ACT"); estado.setEnabled(false); ingreso.setText("");
    }
    public void setEditable(boolean editable) {
        cargo.setEnabled(editable); departamento.setEnabled(editable); contrato.setEnabled(editable); estado.setEnabled(false);
        ingreso.setEnabled(editable); ingreso.setEditable(editable);
    }
    private void seleccionarCargo(String id) { for (int i=0;i<cargo.getItemCount();i++) if (cargo.getItemAt(i).getIdRol().equals(id)) cargo.setSelectedIndex(i); }
    private void seleccionarDepartamento(String id) { for (int i=0;i<departamento.getItemCount();i++) if (departamento.getItemAt(i).getIdDepartamentos().equals(id)) departamento.setSelectedIndex(i); }
}
