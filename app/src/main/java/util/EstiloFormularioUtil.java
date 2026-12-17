package util;

import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;

/** Utilidades visuales para etiquetas obligatorias, tamaños uniformes, banners y calendarios. */
public final class EstiloFormularioUtil {

    public static final int ALTURA_CAMPO = 28;
    private static final Color FONDO_BLOQUEADO = new Color(240, 242, 245);
    private static final Color FONDO_INSTRUCCION = new Color(238, 244, 250);
    private static final Color BORDE_INSTRUCCION = new Color(182, 212, 254);
    private static final Color TEXTO_INSTRUCCION = new Color(30, 58, 95);

    private EstiloFormularioUtil() {
    }

    public static JLabel etiquetaObligatoria(String texto) {
        return new JLabel("<html>" + texto + " <font color='#D32F2F'><b>*</b></font></html>");
    }

    public static JLabel etiquetaOpcional(String texto) {
        return new JLabel(texto);
    }

    public static void aplicarTamanoCampo(JComponent componente, int ancho) {
        Dimension pref = new Dimension(ancho, ALTURA_CAMPO);
        Dimension min = new Dimension(Math.min(ancho, 120), ALTURA_CAMPO);
        Dimension max = new Dimension(Integer.MAX_VALUE, ALTURA_CAMPO);
        componente.setPreferredSize(pref);
        componente.setMinimumSize(min);
        componente.setMaximumSize(max);
    }

    public static void configurarCampoCodigo(JTextField campo) {
        campo.setEditable(false);
        campo.setBackground(FONDO_BLOQUEADO);
        aplicarTamanoCampo(campo, 180);
    }

    public static JLabel crearBannerInstruccion(String texto) {
        JLabel banner = new JLabel(texto);
        banner.setOpaque(true);
        banner.setBackground(FONDO_INSTRUCCION);
        banner.setForeground(TEXTO_INSTRUCCION);
        banner.setFont(new Font("SansSerif", Font.PLAIN, 12));
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_INSTRUCCION),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return banner;
    }

    public static void configurarDateChooser(JDateChooser chooser) {
        chooser.setDateFormatString("yyyy-MM-dd");
        chooser.setLocale(new Locale("es", "EC"));
        if (chooser.getDateEditor().getUiComponent() instanceof JTextField editor) {
            editor.setEditable(false);
        }
        aplicarTamanoCampo(chooser, 220);
    }

    public static LocalDate leerFecha(JDateChooser chooser, String nombreCampo) {
        Date fecha = chooser.getDate();
        if (fecha == null) {
            throw new IllegalArgumentException("Seleccione la fecha de " + nombreCampo + " desde el calendario.");
        }
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static void cargarFecha(JDateChooser chooser, LocalDate fecha) {
        if (fecha == null) {
            chooser.setDate(null);
            return;
        }
        Date utilDate = Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
        chooser.setDate(utilDate);
    }
}
