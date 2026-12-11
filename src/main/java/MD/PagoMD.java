package MD;

import DP.Pago;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos para la cabecera de roles de pago (PAGOS). */
public final class PagoMD {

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

    public static Pago consultarPorId(Connection conn, String idPago) throws SQLException {
        String sql = "SELECT p.IDPAGO, p.PADESCRIPCION, p.PAANIO, p.PAMES, "
                + "p.PAFECHAINICIO, p.PAFECHAFIN, p.PAESTADO, "
                + "COUNT(ep.IDEMPLEADO) AS CANTIDAD_EMPLEADOS, "
                + "COALESCE(SUM(ep.EPSUELDO), 0) AS TOTAL_SUELDOS, "
                + "COALESCE(SUM(ep.EPBONIFICACIONES), 0) AS TOTAL_BONIFICACIONES, "
                + "COALESCE(SUM(ep.EPDESCUENTOS), 0) AS TOTAL_DESCUENTOS, "
                + "COALESCE(SUM(ep.EPVALORNETO), 0) AS TOTAL_NETO "
                + "FROM PAGOS p "
                + "LEFT JOIN EMPLEADOXPAGOS ep ON TRIM(p.IDPAGO) = TRIM(ep.IDPAGO) "
                + "WHERE TRIM(p.IDPAGO) = TRIM(?) "
                + "GROUP BY p.IDPAGO, p.PADESCRIPCION, p.PAANIO, p.PAMES, "
                + "p.PAFECHAINICIO, p.PAFECHAFIN, p.PAESTADO";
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

    public static boolean bloquearParaAjustes(Connection conn, String idPago) throws SQLException {
        String sql = "SELECT 1 FROM PAGOS WHERE IDPAGO = ? FOR SHARE";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, idPago);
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
        String sql = "SELECT p.IDPAGO, p.PADESCRIPCION, p.PAANIO, p.PAMES, "
                + "p.PAFECHAINICIO, p.PAFECHAFIN, p.PAESTADO, "
                + "COUNT(ep.IDEMPLEADO) AS CANTIDAD_EMPLEADOS, "
                + "COALESCE(SUM(ep.EPSUELDO), 0) AS TOTAL_SUELDOS, "
                + "COALESCE(SUM(ep.EPBONIFICACIONES), 0) AS TOTAL_BONIFICACIONES, "
                + "COALESCE(SUM(ep.EPDESCUENTOS), 0) AS TOTAL_DESCUENTOS, "
                + "COALESCE(SUM(ep.EPVALORNETO), 0) AS TOTAL_NETO "
                + "FROM PAGOS p "
                + "LEFT JOIN EMPLEADOXPAGOS ep ON TRIM(p.IDPAGO) = TRIM(ep.IDPAGO) "
                + "GROUP BY p.IDPAGO, p.PADESCRIPCION, p.PAANIO, p.PAMES, "
                + "p.PAFECHAINICIO, p.PAFECHAFIN, p.PAESTADO "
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
        p.setPaDescripcion(rs.getString("PADESCRIPCION"));
        p.setPaAnio(rs.getInt("PAANIO"));
        p.setPaMes(rs.getString("PAMES"));
        Date inicio = rs.getDate("PAFECHAINICIO");
        Date fin = rs.getDate("PAFECHAFIN");
        p.setPaFechaInicio(inicio != null ? inicio.toLocalDate() : null);
        p.setPaFechaFin(fin != null ? fin.toLocalDate() : null);
        p.setPaEstado(rs.getString("PAESTADO"));
        p.setCantidadEmpleados(rs.getInt("CANTIDAD_EMPLEADOS"));
        p.setTotalSueldos(rs.getDouble("TOTAL_SUELDOS"));
        p.setTotalBonificaciones(rs.getDouble("TOTAL_BONIFICACIONES"));
        p.setTotalDescuentos(rs.getDouble("TOTAL_DESCUENTOS"));
        p.setTotalNeto(rs.getDouble("TOTAL_NETO"));
        return p;
    }
}
