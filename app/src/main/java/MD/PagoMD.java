package MD;

import DP.Pago;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Acceso a datos para la cabecera de roles de pago (PAGOS). */
public final class PagoMD {

    private static final String DELIMITADOR_META = " || ";

    private static final String SELECT_BASE = "SELECT p.IDPAGO, p.PADESCRIPCION, p.PAANIO, p.PAMES, "
            + "p.PAFECHAINICIO, p.PAFECHAFIN, p.PAESTADO, "
            + "COUNT(ep.IDEMPLEADO) AS CANTIDAD_EMPLEADOS, "
            + "COALESCE(SUM(ep.EPSUELDO), 0) AS TOTAL_SUELDOS, "
            + "COALESCE(SUM(ep.EPBONIFICACIONES), 0) AS TOTAL_BONIFICACIONES, "
            + "COALESCE(SUM(ep.EPDESCUENTOS), 0) AS TOTAL_DESCUENTOS, "
            + "COALESCE(SUM(ep.EPVALORNETO), 0) AS TOTAL_NETO "
            + "FROM PAGOS p "
            + "LEFT JOIN EMPLEADOXPAGOS ep ON TRIM(p.IDPAGO) = TRIM(ep.IDPAGO) ";

    private static final String GROUP_BY_BASE = "GROUP BY p.IDPAGO, p.PADESCRIPCION, p.PAANIO, p.PAMES, "
            + "p.PAFECHAINICIO, p.PAFECHAFIN, p.PAESTADO ";

    private PagoMD() {
    }

    public static String generarSiguienteCodigo(Connection conn) throws SQLException {
        int max = 0;
        String sql = "SELECT IDPAGO FROM PAGOS";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString(1);
                if (codigo != null) {
                    String limpio = codigo.trim();
                    if (limpio.matches("PAG-\\d+")) {
                        int numero = Integer.parseInt(limpio.substring(4));
                        if (numero > max) {
                            max = numero;
                        }
                    }
                }
            }
        }
        return String.format("PAG-%03d", max + 1);
    }

    public static boolean existePeriodoActivo(Connection conn, int anio, int mes) throws SQLException {
        String nombreMes = Pago.obtenerNombreMes(mes);
        String sql = "SELECT 1 FROM PAGOS "
                + "WHERE PAANIO = ? AND UPPER(TRIM(PAMES)) = UPPER(TRIM(?)) "
                + "AND TRIM(PAESTADO) <> 'ANU' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, anio);
            ps.setString(2, nombreMes);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static boolean existePeriodoCerrado(Connection conn, int anio, int mes) throws SQLException {
        String nombreMes = Pago.obtenerNombreMes(mes);
        String sql = "SELECT 1 FROM PAGOS "
                + "WHERE PAANIO = ? AND UPPER(TRIM(PAMES)) = UPPER(TRIM(?)) "
                + "AND TRIM(PAESTADO) = 'CER' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, anio);
            ps.setString(2, nombreMes);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static Pago consultarPorId(Connection conn, String idPago) throws SQLException {
        String sql = SELECT_BASE
                + "WHERE TRIM(p.IDPAGO) = TRIM(?) "
                + GROUP_BY_BASE;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPago != null ? idPago.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    public static List<Pago> consultarPorPeriodo(Connection conn, int anio, int mes) throws SQLException {
        String nombreMes = Pago.obtenerNombreMes(mes);
        List<Pago> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + "WHERE p.PAANIO = ? AND UPPER(TRIM(p.PAMES)) = UPPER(TRIM(?)) "
                + GROUP_BY_BASE
                + "ORDER BY p.IDPAGO";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, anio);
            ps.setString(2, nombreMes);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public static boolean bloquearParaCambioEstado(Connection conn, String idPago) throws SQLException {
        String sql = "SELECT 1 FROM PAGOS WHERE TRIM(IDPAGO) = TRIM(?) FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPago != null ? idPago.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static boolean bloquearParaAjustes(Connection conn, String idPago) throws SQLException {
        String sql = "SELECT 1 FROM PAGOS WHERE TRIM(IDPAGO) = TRIM(?) FOR SHARE";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, idPago != null ? idPago.trim() : "");
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public static boolean insertar(Connection conn, Pago pago) throws SQLException {
        String sql = "INSERT INTO PAGOS "
                + "(IDPAGO, PADESCRIPCION, PAANIO, PAMES, PAFECHAINICIO, PAFECHAFIN, PAESTADO) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'ABI')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pago.getIdPago());
            ps.setString(2, pago.getPaDescripcion());
            ps.setInt(3, pago.getPaAnio());
            ps.setString(4, pago.getPaMes());
            ps.setDate(5, Date.valueOf(pago.getPaFechaInicio()));
            ps.setDate(6, Date.valueOf(pago.getPaFechaFin()));
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean aprobar(Connection conn, Pago pago, String usuarioAprobacion,
                                  LocalDate fechaAprobacion) throws SQLException {
        pago.setPaEstado("APR");
        pago.setPaUsuarioAprobacion(usuarioAprobacion);
        pago.setPaFechaAprobacion(fechaAprobacion);
        pago.setPaMotivoReversion("");
        return actualizarEstadoYDescripcion(conn, pago.getIdPago(), "APR", construirDescripcionConMetadatos(pago));
    }

    public static boolean revertir(Connection conn, Pago pago, String motivo) throws SQLException {
        pago.setPaEstado("ABI");
        pago.setPaMotivoReversion(motivo);
        pago.setPaUsuarioAprobacion("");
        pago.setPaFechaAprobacion(null);
        return actualizarEstadoYDescripcion(conn, pago.getIdPago(), "ABI", construirDescripcionConMetadatos(pago));
    }

    public static boolean anular(Connection conn, Pago pago) throws SQLException {
        pago.setPaEstado("ANU");
        return actualizarEstadoYDescripcion(conn, pago.getIdPago(), "ANU", construirDescripcionConMetadatos(pago));
    }

    public static boolean registrarPago(Connection conn, Pago pago, LocalDate fechaPago,
                                        String cuentaDestino) throws SQLException {
        pago.setPaEstado("PAG");
        pago.setPaFechaPago(fechaPago);
        pago.setPaCuentaDestino(cuentaDestino);
        return actualizarEstadoYDescripcion(conn, pago.getIdPago(), "PAG", construirDescripcionConMetadatos(pago));
    }

    public static boolean cerrarPeriodo(Connection conn, int anio, int mes) throws SQLException {
        String nombreMes = Pago.obtenerNombreMes(mes);
        String sql = "UPDATE PAGOS SET PAESTADO = 'CER' "
                + "WHERE PAANIO = ? AND UPPER(TRIM(PAMES)) = UPPER(TRIM(?)) "
                + "AND TRIM(PAESTADO) = 'PAG'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, anio);
            ps.setString(2, nombreMes);
            return ps.executeUpdate() > 0;
        }
    }

    private static boolean actualizarEstadoYDescripcion(Connection conn, String idPago,
                                                        String nuevoEstado, String descripcion) throws SQLException {
        String sql = "UPDATE PAGOS SET PAESTADO = ?, PADESCRIPCION = ? WHERE TRIM(IDPAGO) = TRIM(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, descripcion);
            ps.setString(3, idPago != null ? idPago.trim() : "");
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Recalcula los totales consolidados del rol a partir de EMPLEADOXPAGOS.
     * La tabla PAGOS no posee columnas físicas de totales en el esquema, por lo que
     * este método verifica la existencia de la cabecera y consolida los valores reales.
     */
    public static boolean actualizarTotales(Connection conn, String idPago) throws SQLException {
        String sqlExiste = "SELECT 1 FROM PAGOS WHERE TRIM(IDPAGO) = TRIM(?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlExiste)) {
            ps.setString(1, idPago != null ? idPago.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
            }
        }

        String sqlTotales = "SELECT COALESCE(SUM(EPSUELDO), 0), "
                + "COALESCE(SUM(EPBONIFICACIONES), 0), "
                + "COALESCE(SUM(EPDESCUENTOS), 0), "
                + "COALESCE(SUM(EPVALORNETO), 0) "
                + "FROM EMPLEADOXPAGOS WHERE TRIM(IDPAGO) = TRIM(?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlTotales)) {
            ps.setString(1, idPago != null ? idPago.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static List<Pago> consultarTodos(Connection conn) throws SQLException {
        List<Pago> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + GROUP_BY_BASE
                + "ORDER BY p.PAANIO DESC, "
                + "CASE UPPER(TRIM(p.PAMES)) "
                + "WHEN 'ENERO' THEN 1 WHEN 'FEBRERO' THEN 2 WHEN 'MARZO' THEN 3 "
                + "WHEN 'ABRIL' THEN 4 WHEN 'MAYO' THEN 5 WHEN 'JUNIO' THEN 6 "
                + "WHEN 'JULIO' THEN 7 WHEN 'AGOSTO' THEN 8 WHEN 'SEPTIEMBRE' THEN 9 "
                + "WHEN 'OCTUBRE' THEN 10 WHEN 'NOVIEMBRE' THEN 11 WHEN 'DICIEMBRE' THEN 12 "
                + "ELSE 0 END DESC, p.IDPAGO DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private static Pago mapear(ResultSet rs) throws SQLException {
        Pago p = new Pago();
        p.setIdPago(rs.getString("IDPAGO"));
        p.setPaAnio(rs.getInt("PAANIO"));
        p.setPaMes(rs.getString("PAMES"));
        Date inicio = rs.getDate("PAFECHAINICIO");
        Date fin = rs.getDate("PAFECHAFIN");
        p.setPaFechaInicio(inicio != null ? inicio.toLocalDate() : null);
        p.setPaFechaFin(fin != null ? fin.toLocalDate() : null);
        p.setPaEstado(rs.getString("PAESTADO"));
        p.setPaCerrado("CER".equalsIgnoreCase(p.getPaEstado()));
        extraerDescripcionYMetadatos(p, rs.getString("PADESCRIPCION"));
        p.setCantidadEmpleados(rs.getInt("CANTIDAD_EMPLEADOS"));
        p.setTotalSueldos(rs.getDouble("TOTAL_SUELDOS"));
        p.setTotalBonificaciones(rs.getDouble("TOTAL_BONIFICACIONES"));
        p.setTotalDescuentos(rs.getDouble("TOTAL_DESCUENTOS"));
        p.setTotalNeto(rs.getDouble("TOTAL_NETO"));
        return p;
    }

    private static String construirDescripcionConMetadatos(Pago p) {
        String base = p.getPaDescripcion().replace(DELIMITADOR_META, " ").trim();
        if (base.isEmpty()) {
            base = "Rol de pagos - " + p.getPaMes() + " " + p.getPaAnio();
        }
        StringBuilder sb = new StringBuilder(base);
        String estado = p.getPaEstado();

        if (("APR".equals(estado) || "PAG".equals(estado) || "CER".equals(estado))
                && !p.getPaUsuarioAprobacion().isEmpty()) {
            String usuario = p.getPaUsuarioAprobacion().replace(DELIMITADOR_META, " ").trim();
            String fecha = p.getPaFechaAprobacion() != null ? p.getPaFechaAprobacion().toString() : "";
            sb.append(DELIMITADOR_META).append("APR:").append(usuario).append('@').append(fecha);
        }
        if ("ABI".equals(estado) && !p.getPaMotivoReversion().isEmpty()) {
            String motivo = p.getPaMotivoReversion().replace(DELIMITADOR_META, " ").trim();
            sb.append(DELIMITADOR_META).append("REV:").append(motivo);
        }
        if (("PAG".equals(estado) || "CER".equals(estado)) && p.getPaFechaPago() != null) {
            String cuenta = p.getPaCuentaDestino().replace(DELIMITADOR_META, " ").trim();
            sb.append(DELIMITADOR_META).append("PAG:").append(p.getPaFechaPago()).append('@').append(cuenta);
        }

        String resultado = sb.toString();
        return resultado.length() > 150 ? resultado.substring(0, 150) : resultado;
    }

    private static void extraerDescripcionYMetadatos(Pago p, String rawDescripcion) {
        if (rawDescripcion == null) {
            p.setPaDescripcion("");
            return;
        }
        String[] partes = rawDescripcion.split(Pattern.quote(DELIMITADOR_META));
        p.setPaDescripcion(partes[0]);
        for (int i = 1; i < partes.length; i++) {
            String segmento = partes[i].trim();
            if (segmento.startsWith("APR:")) {
                String contenido = segmento.substring(4);
                int idx = contenido.lastIndexOf('@');
                if (idx >= 0) {
                    p.setPaUsuarioAprobacion(contenido.substring(0, idx));
                    p.setPaFechaAprobacion(parsearFechaSegura(contenido.substring(idx + 1)));
                } else {
                    p.setPaUsuarioAprobacion(contenido);
                }
            } else if (segmento.startsWith("REV:")) {
                p.setPaMotivoReversion(segmento.substring(4));
            } else if (segmento.startsWith("PAG:")) {
                String contenido = segmento.substring(4);
                int idx = contenido.indexOf('@');
                if (idx >= 0) {
                    p.setPaFechaPago(parsearFechaSegura(contenido.substring(0, idx)));
                    p.setPaCuentaDestino(contenido.substring(idx + 1));
                } else {
                    p.setPaFechaPago(parsearFechaSegura(contenido));
                }
            }
        }
    }

    private static LocalDate parsearFechaSegura(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
