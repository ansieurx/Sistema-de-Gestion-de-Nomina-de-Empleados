package GUI;

import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import util.EstiloFormularioUtil;
import util.FiltroEntradaUtil;

/** Diálogo modal para registrar la fecha y cuenta de destino del pago de un rol aprobado (HU-12). */
public class DialogoRegistrarPago extends JDialog {

    private final JDateChooser dcFechaPago = new JDateChooser();
    private final JTextField txtCuentaDestino = new JTextField(24);
    private boolean confirmado;
    private LocalDate fechaPago;
    private String cuentaDestino;

    public DialogoRegistrarPago(Window owner, String idPago, String descripcion) {
        super(owner, "Registrar Pago de Rol (" + idPago + ")", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(470, 240);
        setResizable(false);
        setLocationRelativeTo(owner);
        construirInterfaz(descripcion);
    }

    private void construirInterfaz(String descripcion) {
        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        raiz.add(EstiloFormularioUtil.crearBannerInstruccion(
                "Rol seleccionado: " + descripcion + " | Complete los campos obligatorios (*)."
        ), BorderLayout.NORTH);

        EstiloFormularioUtil.configurarDateChooser(dcFechaPago);
        EstiloFormularioUtil.cargarFecha(dcFechaPago, LocalDate.now());
        EstiloFormularioUtil.aplicarTamanoCampo(txtCuentaDestino, 240);
        FiltroEntradaUtil.aplicarLongitudMaxima(txtCuentaDestino, 50, true);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        gbc.gridx = 0;
        form.add(EstiloFormularioUtil.etiquetaObligatoria("Fecha de pago:"), gbc);
        gbc.gridx = 1;
        form.add(dcFechaPago, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        form.add(EstiloFormularioUtil.etiquetaObligatoria("Cuenta destino:"), gbc);
        gbc.gridx = 1;
        form.add(txtCuentaDestino, gbc);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnConfirmar = new JButton("Confirmar Pago");
        btnConfirmar.addActionListener(e -> confirmar());
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        botones.add(btnConfirmar);
        botones.add(btnCancelar);

        raiz.add(form, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private void confirmar() {
        try {
            this.fechaPago = EstiloFormularioUtil.leerFecha(dcFechaPago, "pago");
            String cuenta = txtCuentaDestino.getText() != null ? txtCuentaDestino.getText().trim() : "";
            if (cuenta.isEmpty()) {
                throw new IllegalArgumentException("La cuenta de destino es obligatoria.");
            }
            this.cuentaDestino = cuenta;
            this.confirmado = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public String getCuentaDestino() {
        return cuentaDestino;
    }
}
