package GUI;

import DP.Cargo;
import DP.Departamento;
import DP.Empleado;
import com.toedter.calendar.JDateChooser;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import util.EstiloFormularioUtil;

/** Adscripción y condiciones laborales del empleado. */
public class PanelDatosLaborales extends JPanel {

    private final JComboBox<Cargo> cargo = new JComboBox<>();
    private final JComboBox<Departamento> departamento = new JComboBox<>();
    private final JComboBox<String> contrato = new JComboBox<>(
            new String[]{"Temporal", "Permanente", "Tercerizado", "Servicios Profesionales"}
    );
    private final JComboBox<String> estado = new JComboBox<>(new String[]{"ACT", "INA"});
    private final JDateChooser ingreso = new JDateChooser();

    public PanelDatosLaborales() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        configurarCampos();
        construirFormulario();
    }

    private void configurarCampos() {
        EstiloFormularioUtil.aplicarTamanoCampo(cargo, 250);
        EstiloFormularioUtil.aplicarTamanoCampo(departamento, 250);
        EstiloFormularioUtil.aplicarTamanoCampo(contrato, 250);
        EstiloFormularioUtil.configurarDateChooser(ingreso);
        EstiloFormularioUtil.aplicarTamanoCampo(estado, 120);
        estado.setEnabled(false);
    }

    private void construirFormulario() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 12);
        gbc.anchor = GridBagConstraints.WEST;

        int fila = 0;
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Cargo"), cargo);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Departamento"), departamento);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Tipo de contrato"), contrato);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Fecha de ingreso"), ingreso);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Estado"), estado);

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weighty = 1.0;
        add(new JLabel(), gbc);
    }

    private int agregarFila(GridBagConstraints gbc, int fila, JLabel etiqueta, java.awt.Component campo) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        add(etiqueta, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        add(campo, gbc);
        return fila + 1;
    }

    public void cargarCatalogos(List<Cargo> cargos, List<Departamento> departamentos) {
        cargo.removeAllItems();
        for (Cargo c : cargos) {
            cargo.addItem(c);
        }
        departamento.removeAllItems();
        for (Departamento d : departamentos) {
            departamento.addItem(d);
        }
    }

    public void cargar(Empleado e) {
        seleccionarCargo(e.getIdRol());
        seleccionarDepartamento(e.getIdDepartamentos());
        contrato.setSelectedItem(e.getEmpTipoContrato());
        estado.setSelectedItem(e.getEmpEstado());
        EstiloFormularioUtil.cargarFecha(ingreso, e.getEmpFechaIngreso());
    }

    public void aplicarA(Empleado e) {
        Cargo c = (Cargo) cargo.getSelectedItem();
        Departamento d = (Departamento) departamento.getSelectedItem();
        e.setIdRol(c == null ? null : c.getIdRol());
        e.setIdDepartamentos(d == null ? null : d.getIdDepartamentos());
        e.setEmpTipoContrato((String) contrato.getSelectedItem());
        e.setEmpEstado((String) estado.getSelectedItem());
        e.setEmpFechaIngreso(EstiloFormularioUtil.leerFecha(ingreso, "ingreso"));
    }

    public void limpiar() {
        if (cargo.getItemCount() > 0) {
            cargo.setSelectedIndex(0);
        }
        if (departamento.getItemCount() > 0) {
            departamento.setSelectedIndex(0);
        }
        contrato.setSelectedIndex(0);
        estado.setSelectedItem("ACT");
        estado.setEnabled(false);
        ingreso.setDate(null);
    }

    public void setEditable(boolean editable) {
        cargo.setEnabled(editable);
        departamento.setEnabled(editable);
        contrato.setEnabled(editable);
        estado.setEnabled(false);
        ingreso.setEnabled(editable);
        if (ingreso.getDateEditor().getUiComponent() instanceof JTextField editor) {
            editor.setEditable(false);
        }
    }

    private void seleccionarCargo(String id) {
        for (int i = 0; i < cargo.getItemCount(); i++) {
            if (cargo.getItemAt(i).getIdRol().equals(id)) {
                cargo.setSelectedIndex(i);
            }
        }
    }

    private void seleccionarDepartamento(String id) {
        for (int i = 0; i < departamento.getItemCount(); i++) {
            if (departamento.getItemAt(i).getIdDepartamentos().equals(id)) {
                departamento.setSelectedIndex(i);
            }
        }
    }
}
