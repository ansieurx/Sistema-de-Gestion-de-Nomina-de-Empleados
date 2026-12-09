package util;

import java.text.Normalizer;
import java.util.Locale;

/** Utilidades de normalización de texto para búsquedas insensibles a tildes y mayúsculas. */
public final class TextoUtil {

    private TextoUtil() {
    }

    /** Convierte un texto a minúsculas sin espacios extremos ni signos diacríticos. */
    public static String normalizarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        String descompuesto = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD);
        return descompuesto.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
