package util;

import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/** Filtros de entrada en tiempo real mediante DocumentFilter para campos Swing. */
public final class FiltroEntradaUtil {

    private FiltroEntradaUtil() {
    }

    public static void aplicarSoloDigitos(JTextField campo, int maxLongitud) {
        instalarFiltro(campo, new FiltroRegla(maxLongitud, "^\\d*$"));
    }

    public static void aplicarSoloLetras(JTextField campo, int maxLongitud) {
        instalarFiltro(campo, new FiltroRegla(maxLongitud, "^[\\p{L} áéíóúÁÉÍÓÚüÜñÑ]*$"));
    }

    public static void aplicarDecimal(JTextField campo, int maxEnteros, int maxDecimales) {
        String regex = "^\\d{0," + maxEnteros + "}(\\.\\d{0," + maxDecimales + "})?$";
        instalarFiltro(campo, new FiltroRegla(maxEnteros + 1 + maxDecimales, regex));
    }

    public static void aplicarLongitudMaxima(JTextField campo, int maxLongitud, boolean permitirEspacios) {
        String regex = permitirEspacios ? "^.*$" : "^\\S*$";
        instalarFiltro(campo, new FiltroRegla(maxLongitud, regex));
    }

    private static void instalarFiltro(JTextField campo, DocumentFilter filtro) {
        if (campo.getDocument() instanceof AbstractDocument doc) {
            doc.setDocumentFilter(filtro);
        }
    }

    private static class FiltroRegla extends DocumentFilter {

        private final int maxLongitud;
        private final String regexTotal;

        FiltroRegla(int maxLongitud, String regexTotal) {
            this.maxLongitud = maxLongitud;
            this.regexTotal = regexTotal;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            String textoActual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String nuevoTexto = text == null ? "" : text;
            String resultado = textoActual.substring(0, offset)
                    + nuevoTexto
                    + textoActual.substring(offset + length);

            if (resultado.isEmpty()) {
                super.replace(fb, offset, length, nuevoTexto, attrs);
                return;
            }
            if (resultado.length() <= maxLongitud && resultado.matches(regexTotal)) {
                super.replace(fb, offset, length, nuevoTexto, attrs);
            }
        }
    }
}
