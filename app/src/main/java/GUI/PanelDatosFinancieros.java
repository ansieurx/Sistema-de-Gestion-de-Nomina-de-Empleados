package GUI;

import DP.Empleado;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import util.EstiloFormularioUtil;
import util.FiltroEntradaUtil;

/** Información bancaria y remuneración base. */
public class PanelDatosFinancieros extends JPanel {

    private static final String[] BANCOS_ECUADOR = {
        "Seleccione un banco...",
        "Banco Pichincha",
        "Banco Guayaquil",
        "Produbanco",
        "Banco Bolivariano",
        "Banco Internacional",
        "Banco del Pacífico",
        "Banco del Austro",
        "Banco de Loja",
        "BanEcuador",
        "Banco Solidario",
        "Banco ProCredit",
        "Cooperativa JEP",
        "Cooperativa Policía Nacional",
        "Cooperativa 29 de Octubre"
    };

    private static final String[] TIPOS_CUENTA = {
        "Seleccione tipo...",
        "Ahorros",
        "Corriente"
    };

    private final JTextField sueldo = new JTextField(16);
    private final JComboBox<String> banco = new JComboBox<>(BANCOS_ECUADOR);
    private final JComboBox<String> tipoCuenta = new JComboBox<>(TIPOS_CUENTA);
    private final JTextField cuenta = new JTextField(16);

    public PanelDatosFinancieros() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        configurarCampos();
        construirFormulario();
    }

    private void configurarCampos() {
        EstiloFormularioUtil.aplicarTamanoCampo(sueldo, 180);
        EstiloFormularioUtil.aplicarTamanoCampo(banco, 260);
        EstiloFormularioUtil.aplicarTamanoCampo(tipoCuenta, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(cuenta, 220);

        banco.setEditable(false);
        tipoCuenta.setEditable(false);

        FiltroEntradaUtil.aplicarDecimal(sueldo, 8, 2);
        FiltroEntradaUtil.aplicarSoloDigitos(cuenta, 15);
    }

    private void construirFormulario() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 12);
        gbc.anchor = GridBagConstraints.WEST;

        int fila = 0;
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Sueldo base ($)"), sueldo);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Banco / Institución financiera"), banco);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Tipo de cuenta"), tipoCuenta);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Número de cuenta"), cuenta);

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

    public void cargar(Empleado e) {
        sueldo.setText(Double.toString(e.getEmpSueldoBase()));
        seleccionarBanco(e.getEmpBanco());
        cargarCuenta(e.getEmpCuenta());
    }

    public void aplicarA(Empleado e) {
        try {
            e.setEmpSueldoBase(Double.parseDouble(sueldo.getText().trim()));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El sueldo base debe ser numérico.");
        }
        if (banco.getSelectedIndex() <= 0) {
            throw new IllegalArgumentException("Seleccione una institución financiera.");
        }
        if (tipoCuenta.getSelectedIndex() <= 0) {
            throw new IllegalArgumentException("Seleccione el tipo de cuenta bancaria.");
        }
        String numero = cuenta.getText().trim();
        if (numero.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el número de cuenta bancaria.");
        }
        e.setEmpBanco((String) banco.getSelectedItem());
        e.setEmpCuenta(tipoCuenta.getSelectedItem() + " - " + numero);
    }

    public void limpiar() {
        sueldo.setText("");
        banco.setSelectedIndex(0);
        tipoCuenta.setSelectedIndex(0);
        cuenta.setText("");
    }

    public void setEditable(boolean editable) {
        sueldo.setEnabled(editable);
        sueldo.setEditable(editable);
        banco.setEnabled(editable);
        tipoCuenta.setEnabled(editable);
        cuenta.setEnabled(editable);
        cuenta.setEditable(editable);
    }

    private void seleccionarBanco(String nombreBanco) {
        banco.setSelectedIndex(0);
        if (nombreBanco == null) {
            return;
        }
        for (int i = 1; i < banco.getItemCount(); i++) {
            if (banco.getItemAt(i).equalsIgnoreCase(nombreBanco.trim())) {
                banco.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarCuenta(String valorCuenta) {
        tipoCuenta.setSelectedIndex(0);
        cuenta.setText("");
        if (valorCuenta == null || valorCuenta.trim().isEmpty()) {
            return;
        }
        String texto = valorCuenta.trim();
        int sep = texto.indexOf(" - ");
        if (sep > 0) {
            String tipo = texto.substring(0, sep).trim();
            String numero = texto.substring(sep + 3).replaceAll("\\D", "");
            for (int i = 1; i < tipoCuenta.getItemCount(); i++) {
                if (tipoCuenta.getItemAt(i).equalsIgnoreCase(tipo)) {
                    tipoCuenta.setSelectedIndex(i);
                    break;
                }
            }
            cuenta.setText(numero);
        } else {
            cuenta.setText(texto.replaceAll("\\D", ""));
        }
    }
}
