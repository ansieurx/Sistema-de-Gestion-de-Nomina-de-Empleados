package GUI;

import DP.Empleado;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridLayout;

/** Datos personales y de contacto del empleado. */
public class PanelDatosPersonales extends JPanel {
    private final JTextField id = campo(), cedula = campo(), nombre1 = campo(), nombre2 = campo();
    private final JTextField apellido1 = campo(), apellido2 = campo(), nacimiento = campo();
    private final JTextField correo = campo(), ciudad = campo(), direccion = campo();
    private final JTextField telefono = campo(), celular = campo();
    private final JComboBox<String> sexo = new JComboBox<>(new String[]{"M", "F"});
    private final JComboBox<String> sangre = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});

    public PanelDatosPersonales() {
        super(new GridLayout(0, 2, 6, 5));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        agregar("Código", id); agregar("Cédula", cedula); agregar("Primer nombre", nombre1);
        agregar("Segundo nombre", nombre2); agregar("Primer apellido", apellido1);
        agregar("Segundo apellido", apellido2); agregar("Sexo", sexo); agregar("Fecha nacimiento (AAAA-MM-DD)", nacimiento);
        agregar("Tipo de sangre", sangre); agregar("Correo", correo); agregar("Ciudad", ciudad);
        agregar("Dirección", direccion); agregar("Teléfono (10 dígitos)", telefono); agregar("Celular (10 dígitos)", celular);
    }

    private void agregar(String etiqueta, java.awt.Component componente) { add(new JLabel(etiqueta)); add(componente); }
    private static JTextField campo() { return new JTextField(20); }

    public void cargar(Empleado e) {
        id.setText(e.getIdEmpleado()); cedula.setText(e.getEmpCedula()); nombre1.setText(e.getEmpNombre1());
        nombre2.setText(e.getEmpNombre2()); apellido1.setText(e.getEmpApellido1()); apellido2.setText(e.getEmpApellido2());
        sexo.setSelectedItem(e.getEmpSexo()); fecha(nacimiento, e.getEmpFechaNacimiento()); sangre.setSelectedItem(e.getEmpTipoSangre());
        correo.setText(e.getEmpMail()); ciudad.setText(e.getEmpCiudad()); direccion.setText(e.getEmpDireccion());
        telefono.setText(e.getEmpTelefono()); celular.setText(e.getEmpCelular()); id.setEditable(false);
    }

    public Empleado aplicarA(Empleado e) {
        e.setIdEmpleado(id.getText()); e.setEmpCedula(cedula.getText()); e.setEmpNombre1(nombre1.getText());
        e.setEmpNombre2(nombre2.getText()); e.setEmpApellido1(apellido1.getText()); e.setEmpApellido2(apellido2.getText());
        e.setEmpSexo((String) sexo.getSelectedItem()); e.setEmpFechaNacimiento(parsear(nacimiento, "nacimiento"));
        e.setEmpTipoSangre((String) sangre.getSelectedItem()); e.setEmpMail(correo.getText());
        e.setEmpCiudad(ciudad.getText()); e.setEmpDireccion(direccion.getText());
        e.setEmpTelefono(telefono.getText()); e.setEmpCelular(celular.getText());
        return e;
    }

    public void limpiar() {
        for (java.awt.Component c : getComponents()) {
            if (c instanceof JTextField f) f.setText("");
        }
        id.setEditable(true); sexo.setSelectedIndex(0); sangre.setSelectedIndex(0);
    }
    public void setEditable(boolean editable) {
        for (java.awt.Component c : getComponents()) if (!(c instanceof JLabel)) {
            c.setEnabled(editable);
            if (c instanceof JTextField f) f.setEditable(editable);
        }
    }

    static LocalDate parsear(JTextField campo, String nombre) {
        try { return LocalDate.parse(campo.getText().trim()); }
        catch (DateTimeParseException | NullPointerException ex) {
            throw new IllegalArgumentException("Ingrese la fecha de " + nombre + " con formato AAAA-MM-DD.");
        }
    }
    static void fecha(JTextField campo, LocalDate fecha) { campo.setText(fecha == null ? "" : fecha.toString()); }
}
