package GUI;

import DP.BonificacionXEmpleado;
import DP.DescuentoXEmpleado;
import DP.EmpleadoXPago;
import DP.Pago;
import DP.Sesion;
import com.lowagie.text.DocumentException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import util.ExportadorRolPdfUtil;
import util.ManejadorErroresSQL;

/** Subdiálogo modal para visualizar e imprimir/exportar a PDF el rol detallado de un colaborador (HU-13). */
public class DialogoDetalleRol extends JDialog {

    private final Sesion sesion;
    private final Pago pago;
    private final EmpleadoXPago detalle;
    private final List<BonificacionXEmpleado> bonificaciones = new ArrayList<>();
    private final List<DescuentoXEmpleado> descuentos = new ArrayList<>();

    private final DefaultTableModel modeloConceptos = new DefaultTableModel(
            new String[]{"Tipo", "Código", "Concepto", "Cantidad", "Ingreso (+)", "Descuento (-)", "Estado"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblConceptos = new JTable(modeloConceptos);

    public DialogoDetalleRol(Window owner, Sesion sesion, Pago pago, EmpleadoXPago detalle) {
        super(owner, "Rol de Pagos Detallado", ModalityType.APPLICATION_MODAL);
        this.sesion = sesion;
        this.pago = pago;
        this.detalle = detalle;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 600);
        setLocationRelativeTo(owner);
        cargarConceptos();
        construirInterfaz();
    }

    private void cargarConceptos() {
        bonificaciones.clear();
        descuentos.clear();
        modeloConceptos.setRowCount(0);

        modeloConceptos.addRow(new Object[]{
            "INGRESO (+)",
            "SUELDO",
            "Sueldo Base Mensual",
            "1",
            formatearMoneda(detalle.getEpSueldo()),
            "",
            detalle.getEpEstado()
        });

        if (sesion == null || sesion.getConexionActiva() == null) {
            return;
        }

        try {
            bonificaciones.addAll(BonificacionXEmpleado.consultarPorEmpleadoYPagoDP(
                    sesion.getConexionActiva(), pago.getIdPago(), detalle.getIdEmpleado()
            ));
            for (BonificacionXEmpleado b : bonificaciones) {
                java.math.BigDecimal cant = b.getBeCantidad() != null ? b.getBeCantidad() : java.math.BigDecimal.ONE;
                java.math.BigDecimal val = b.getBeValor() != null ? b.getBeValor() : java.math.BigDecimal.ZERO;
                modeloConceptos.addRow(new Object[]{
                    "INGRESO (+)",
                    b.getIdBonificacion(),
                    b.getBonDescripcion(),
                    cant.toPlainString(),
                    formatearMoneda(val.doubleValue()),
                    "",
                    b.getBeEstado()
                });
            }

            descuentos.addAll(DescuentoXEmpleado.consultarPorEmpleadoYPagoDP(
                    sesion.getConexionActiva(), pago.getIdPago(), detalle.getIdEmpleado()
            ));
            for (DescuentoXEmpleado d : descuentos) {
                java.math.BigDecimal cant = d.getDeCantidad() != null ? d.getDeCantidad() : java.math.BigDecimal.ONE;
                java.math.BigDecimal val = d.getDeValor() != null ? d.getDeValor() : java.math.BigDecimal.ZERO;
                modeloConceptos.addRow(new Object[]{
                    "DESCUENTO (-)",
                    d.getIdDescuento(),
                    d.getDesDescripcion(),
                    cant.toPlainString(),
                    "",
                    formatearMoneda(val.doubleValue()),
                    d.getDeEstado()
                });
            }
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel panelNorte = new JPanel(new BorderLayout(6, 6));
        if (!pago.getPaMotivoReversion().isEmpty() && "ABI".equalsIgnoreCase(pago.getPaEstado())) {
            JLabel lblMotivo = new JLabel(
                    "Motivo de reversión del Jefe: " + pago.getPaMotivoReversion()
            );
            lblMotivo.setOpaque(true);
            lblMotivo.setBackground(new Color(255, 244, 229));
            lblMotivo.setForeground(new Color(140, 70, 0));
            lblMotivo.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblMotivo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 175, 90)),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)
            ));
            panelNorte.add(lblMotivo, BorderLayout.NORTH);
        }

        JPanel cabecera = new JPanel(new GridLayout(4, 2, 12, 4));
        cabecera.setBorder(BorderFactory.createTitledBorder("Datos del Colaborador y Periodo"));
        cabecera.add(new JLabel("Colaborador: " + detalle.getIdEmpleado() + " - " + detalle.getNombreCompletoEmpleado()));
        cabecera.add(new JLabel("Cédula: " + detalle.getCedulaEmpleado()));
        cabecera.add(new JLabel("Periodo: " + pago.getIdPago() + " (" + pago.getPaMes() + " " + pago.getPaAnio() + ")"));
        cabecera.add(new JLabel("Estado del Rol: " + pago.getPaEstado()));
        cabecera.add(new JLabel("Cargo: " + textoODefault(detalle.getCargoEmpleado(), "-")));
        cabecera.add(new JLabel("Departamento: " + textoODefault(detalle.getDepartamentoEmpleado(), "-")));
        cabecera.add(new JLabel("Banco: " + textoODefault(detalle.getBancoEmpleado(), "-")));
        cabecera.add(new JLabel("Cuenta: " + textoODefault(detalle.getCuentaEmpleado(), "-")));
        panelNorte.add(cabecera, BorderLayout.CENTER);

        configurarColoresTabla();
        JScrollPane scrollTabla = new JScrollPane(tblConceptos);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Detalle de Ingresos (+) y Descuentos (-)"));

        JPanel panelSur = new JPanel(new BorderLayout(8, 8));
        JPanel panelTotales = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 6));
        panelTotales.setBorder(BorderFactory.createTitledBorder("Resumen de Liquidación"));

        JLabel lblIngresos = new JLabel("Total Ingresos (+): $" + formatearMoneda(detalle.getTotalIngresos()));
        lblIngresos.setForeground(new Color(0, 110, 55));
        lblIngresos.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel lblDescuentos = new JLabel("Total Descuentos (-): $" + formatearMoneda(detalle.getEpDescuentos()));
        lblDescuentos.setForeground(new Color(175, 40, 30));
        lblDescuentos.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel lblNeto = new JLabel("Neto a Depositar: $" + formatearMoneda(detalle.getEpValorNeto()));
        lblNeto.setForeground(new Color(13, 71, 161));
        lblNeto.setFont(new Font("SansSerif", Font.BOLD, 14));

        panelTotales.add(lblIngresos);
        panelTotales.add(lblDescuentos);
        panelTotales.add(lblNeto);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        JButton btnExportarPdf = new JButton("Exportar a PDF");
        btnExportarPdf.addActionListener(e -> exportarPdf());
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelBotones.add(btnExportarPdf);
        panelBotones.add(btnCerrar);

        panelSur.add(panelTotales, BorderLayout.NORTH);
        panelSur.add(panelBotones, BorderLayout.SOUTH);

        raiz.add(panelNorte, BorderLayout.NORTH);
        raiz.add(scrollTabla, BorderLayout.CENTER);
        raiz.add(panelSur, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private void configurarColoresTabla() {
        DefaultTableCellRenderer renderTipo = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String tipo = String.valueOf(table.getValueAt(row, 0));
                if (!isSelected) {
                    if (tipo.startsWith("INGRESO")) {
                        setForeground(new Color(0, 110, 55));
                    } else {
                        setForeground(new Color(175, 40, 30));
                    }
                }
                return this;
            }
        };
        tblConceptos.getColumnModel().getColumn(0).setCellRenderer(renderTipo);
    }

    private void exportarPdf() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar Rol de Pagos en PDF");
        selector.setFileFilter(new FileNameExtensionFilter("Documentos PDF (*.pdf)", "pdf"));
        String nombreSugerido = "Rol_" + pago.getIdPago() + "_" + detalle.getIdEmpleado() + ".pdf";
        selector.setSelectedFile(new File(nombreSugerido));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File seleccionado = selector.getSelectedFile();
        String ruta = seleccionado.getAbsolutePath();
        if (!ruta.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            ruta = ruta + ".pdf";
        }
        Path destino = Path.of(ruta);

        try {
            ExportadorRolPdfUtil.exportarRolDetallado(destino, pago, detalle, bonificaciones, descuentos);
            int abrir = JOptionPane.showConfirmDialog(
                    this,
                    "PDF generado correctamente en:\n" + destino + "\n\n¿Desea abrir el documento?",
                    "Exportación Exitosa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (abrir == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(destino.toFile());
            }
        } catch (IOException | DocumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo generar el archivo PDF: " + ex.getMessage(),
                    "Error al Exportar",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String formatearMoneda(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }

    private String textoODefault(String valor, String porDefecto) {
        return (valor == null || valor.trim().isEmpty()) ? porDefecto : valor.trim();
    }
}
