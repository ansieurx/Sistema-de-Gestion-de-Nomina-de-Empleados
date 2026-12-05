package GUI;

import DP.Empleado;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Información bancaria y remuneración base. */
public class PanelDatosFinancieros extends JPanel {
    private final JTextField sueldo = new JTextField(20), banco = new JTextField(20), cuenta = new JTextField(20);
    public PanelDatosFinancieros() {
        super(new GridLayout(0, 2, 6, 6));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(new JLabel("Sueldo base")); add(sueldo); add(new JLabel("Banco")); add(banco); add(new JLabel("Cuenta")); add(cuenta);
    }
    public void cargar(Empleado e) { sueldo.setText(Double.toString(e.getEmpSueldoBase())); banco.setText(e.getEmpBanco()); cuenta.setText(e.getEmpCuenta()); }
    public void aplicarA(Empleado e) {
        try { e.setEmpSueldoBase(Double.parseDouble(sueldo.getText().trim())); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("El sueldo base debe ser numérico."); }
        e.setEmpBanco(banco.getText()); e.setEmpCuenta(cuenta.getText());
    }
    public void limpiar() { sueldo.setText(""); banco.setText(""); cuenta.setText(""); }
    public void setEditable(boolean editable) {
        for (JTextField f : new JTextField[]{sueldo, banco, cuenta}) { f.setEnabled(editable); f.setEditable(editable); }
    }
}
