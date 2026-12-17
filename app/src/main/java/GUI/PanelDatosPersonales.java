package GUI;

import DP.Empleado;
import com.toedter.calendar.JDateChooser;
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

/** Datos personales y de contacto del empleado. */
public class PanelDatosPersonales extends JPanel {

    private final JTextField id = new JTextField(16);
    private final JTextField cedula = new JTextField(16);
    private final JTextField nombre1 = new JTextField(20);
    private final JTextField nombre2 = new JTextField(20);
    private final JTextField apellido1 = new JTextField(20);
    private final JTextField apellido2 = new JTextField(20);
    private final JDateChooser nacimiento = new JDateChooser();
    private final JTextField correo = new JTextField(22);
    private final JTextField ciudad = new JTextField(20);
    private final JTextField direccion = new JTextField(24);
    private final JTextField telefono = new JTextField(16);
    private final JTextField celular = new JTextField(16);
    private final JComboBox<String> sexo = new JComboBox<>(new String[]{"M", "F"});
    private final JComboBox<String> sangre = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});

    public PanelDatosPersonales() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        configurarCampos();
        construirFormulario();
    }

    private void configurarCampos() {
        EstiloFormularioUtil.configurarCampoCodigo(id);
        EstiloFormularioUtil.aplicarTamanoCampo(cedula, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(nombre1, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(nombre2, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(apellido1, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(apellido2, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(sexo, 120);
        EstiloFormularioUtil.configurarDateChooser(nacimiento);
        EstiloFormularioUtil.aplicarTamanoCampo(sangre, 120);
        EstiloFormularioUtil.aplicarTamanoCampo(correo, 260);
        EstiloFormularioUtil.aplicarTamanoCampo(ciudad, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(direccion, 280);
        EstiloFormularioUtil.aplicarTamanoCampo(telefono, 220);
        EstiloFormularioUtil.aplicarTamanoCampo(celular, 220);

        FiltroEntradaUtil.aplicarSoloDigitos(cedula, 10);
        FiltroEntradaUtil.aplicarSoloLetras(nombre1, 30);
        FiltroEntradaUtil.aplicarSoloLetras(nombre2, 30);
        FiltroEntradaUtil.aplicarSoloLetras(apellido1, 30);
        FiltroEntradaUtil.aplicarSoloLetras(apellido2, 30);
        FiltroEntradaUtil.aplicarLongitudMaxima(correo, 50, false);
        FiltroEntradaUtil.aplicarSoloLetras(ciudad, 40);
        FiltroEntradaUtil.aplicarLongitudMaxima(direccion, 150, true);
        FiltroEntradaUtil.aplicarSoloDigitos(telefono, 10);
        FiltroEntradaUtil.aplicarSoloDigitos(celular, 10);
    }

    private void construirFormulario() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 12);
        gbc.anchor = GridBagConstraints.WEST;

        int fila = 0;
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Código"), id);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Cédula"), cedula);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Primer nombre"), nombre1);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaOpcional("Segundo nombre"), nombre2);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Primer apellido"), apellido1);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaOpcional("Segundo apellido"), apellido2);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Sexo"), sexo);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Fecha de nacimiento"), nacimiento);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Tipo de sangre"), sangre);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Correo electrónico"), correo);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Ciudad"), ciudad);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Dirección"), direccion);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaOpcional("Teléfono fijo (10 dígitos)"), telefono);
        fila = agregarFila(gbc, fila, EstiloFormularioUtil.etiquetaObligatoria("Celular (10 dígitos)"), celular);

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

    public void setCodigoSugerido(String codigo) {
        id.setText(codigo != null ? codigo : "");
    }

    public void cargar(Empleado e) {
        id.setText(e.getIdEmpleado());
        cedula.setText(e.getEmpCedula());
        nombre1.setText(e.getEmpNombre1());
        nombre2.setText(e.getEmpNombre2() != null ? e.getEmpNombre2() : "");
        apellido1.setText(e.getEmpApellido1());
        apellido2.setText(e.getEmpApellido2() != null ? e.getEmpApellido2() : "");
        sexo.setSelectedItem(e.getEmpSexo());
        EstiloFormularioUtil.cargarFecha(nacimiento, e.getEmpFechaNacimiento());
        sangre.setSelectedItem(e.getEmpTipoSangre());
        correo.setText(e.getEmpMail());
        ciudad.setText(e.getEmpCiudad());
        direccion.setText(e.getEmpDireccion());
        telefono.setText(e.getEmpTelefono() != null ? e.getEmpTelefono() : "");
        celular.setText(e.getEmpCelular());
    }

    public Empleado aplicarA(Empleado e) {
        e.setIdEmpleado(id.getText());
        e.setEmpCedula(cedula.getText());
        e.setEmpNombre1(nombre1.getText());
        e.setEmpNombre2(nombre2.getText());
        e.setEmpApellido1(apellido1.getText());
        e.setEmpApellido2(apellido2.getText());
        e.setEmpSexo((String) sexo.getSelectedItem());
        e.setEmpFechaNacimiento(EstiloFormularioUtil.leerFecha(nacimiento, "nacimiento"));
        e.setEmpTipoSangre((String) sangre.getSelectedItem());
        e.setEmpMail(correo.getText());
        e.setEmpCiudad(ciudad.getText());
        e.setEmpDireccion(direccion.getText());
        e.setEmpTelefono(telefono.getText());
        e.setEmpCelular(celular.getText());
        return e;
    }

    public void limpiar() {
        for (JTextField f : new JTextField[]{id, cedula, nombre1, nombre2, apellido1, apellido2, correo, ciudad, direccion, telefono, celular}) {
            f.setText("");
        }
        nacimiento.setDate(null);
        sexo.setSelectedIndex(0);
        sangre.setSelectedIndex(0);
    }

    public void setEditable(boolean editable) {
        for (JTextField f : new JTextField[]{cedula, nombre1, nombre2, apellido1, apellido2, correo, ciudad, direccion, telefono, celular}) {
            f.setEnabled(editable);
            f.setEditable(editable);
        }
        sexo.setEnabled(editable);
        sangre.setEnabled(editable);
        nacimiento.setEnabled(editable);
        if (nacimiento.getDateEditor().getUiComponent() instanceof JTextField editor) {
            editor.setEditable(false);
        }
    }
}
