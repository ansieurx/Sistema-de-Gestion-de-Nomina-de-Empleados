package GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Diálogo informativo "Acerca de" del sistema. */
public class AcercaDe extends JDialog {

    public AcercaDe(Window owner) {
        super(owner, "Acerca de", ModalityType.APPLICATION_MODAL);
        setSize(520, 560);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(owner);
        construirInterfaz();
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBackground(Color.WHITE);
        raiz.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        raiz.add(crearBannerSuperior(), BorderLayout.NORTH);
        raiz.add(crearPanelCentral(), BorderLayout.CENTER);
        raiz.add(crearPanelBoton(), BorderLayout.SOUTH);

        setContentPane(raiz);
    }

    private JPanel crearBannerSuperior() {
        JPanel banner = new JPanel(new BorderLayout(12, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(30, 95, 175));
                int[] xPuntos = {w - 140, w, w};
                int[] yPuntos = {h, h - 90, h};
                g2.fillPolygon(xPuntos, yPuntos, 3);
                g2.setColor(new Color(255, 165, 0));
                g2.fillRect(0, h - 3, w, 3);
                g2.dispose();
            }
        };
        banner.setBackground(Color.WHITE);
        banner.setPreferredSize(new Dimension(520, 115));
        banner.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel emblema = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 95, 175));
                g2.fillRoundRect(4, 4, 52, 52, 14, 14);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                g2.drawString("TH", 17, 37);
                g2.dispose();
            }
        };
        emblema.setOpaque(false);
        emblema.setPreferredSize(new Dimension(60, 60));

        JLabel lblTitulo = new JLabel(
                "<html><div style='width:370px;'>Sistema de Gestión de Talento Humano y Nómina</div></html>",
                SwingConstants.LEFT
        );
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblTitulo.setForeground(new Color(25, 40, 65));

        banner.add(emblema, BorderLayout.WEST);
        banner.add(lblTitulo, BorderLayout.CENTER);
        return banner;
    }

    private JPanel crearPanelCentral() {
        JPanel centro = new JPanel(new BorderLayout(10, 12));
        centro.setBackground(Color.WHITE);
        centro.setBorder(BorderFactory.createEmptyBorder(6, 22, 6, 22));

        JLabel lblDescripcion = new JLabel(
                "<html><p style='text-align:justify;'>"
                + "Aplicación de escritorio para la administración integral de cargos, departamentos, "
                + "colaboradores, conceptos salariales y generación mensual de roles de pago con control "
                + "de acceso por roles sobre PostgreSQL."
                + "<br><br>Proyecto académico desarrollado en Java 21 + Swing.</p></html>"
        );
        lblDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblDescripcion.setForeground(new Color(55, 65, 81));

        JPanel recuadroInfo = new JPanel(new BorderLayout());
        recuadroInfo.setBackground(new Color(242, 244, 247));
        recuadroInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(208, 213, 221)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        String infoHtml = "<html><body style='font-family:SansSerif; font-size:11px; color:#1F2937;'>"
                + "<p><b>Producto / Versión:</b> Sistema de Gestión de Talento Humano y Nómina 1.0.0</p>"
                + "<p><b>Autores:</b> Andrés Carrión, Luis Arciniegas, Gabriela Larrea, Wladimir Cañizares</p>"
                + "<p><b>Java:</b> " + escaparHtml(System.getProperty("java.version")) + "</p>"
                + "<p><b>Sistema:</b> " + escaparHtml(System.getProperty("os.name") + " " + System.getProperty("os.version")) + "</p>"
                + "<p><b>Directorio de usuario:</b> " + escaparHtml(System.getProperty("user.dir")) + "</p>"
                + "<p><b>Base de datos:</b> Supabase (PostgreSQL)</p>"
                + "</body></html>";

        JLabel lblInfo = new JLabel(infoHtml);
        lblInfo.setVerticalAlignment(SwingConstants.TOP);
        recuadroInfo.add(lblInfo, BorderLayout.CENTER);

        centro.add(lblDescripcion, BorderLayout.NORTH);
        centro.add(recuadroInfo, BorderLayout.CENTER);
        return centro;
    }

    private JPanel crearPanelBoton() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(Color.WHITE);
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panel.add(btnCerrar);
        return panel;
    }

    private String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
