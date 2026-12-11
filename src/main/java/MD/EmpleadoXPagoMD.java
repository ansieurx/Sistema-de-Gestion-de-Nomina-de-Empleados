package MD;

import DP.EmpleadoXPago;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos para el detalle por empleado del rol de pagos (EMPLEADOXPAGOS). */
public final class EmpleadoXPagoMD {

    private EmpleadoXPagoMD() {
    }

    public static boolean insertar(Connection conn, EmpleadoXPago detalle) throws SQLException {
        String sql = "INSERT INTO EMPLEADOXPAGOS "
                + "(IDPAGO, IDEMPLEADO, EPSUELDO, EPBONIFICACIONES, EPDESCUENTOS, EPVALORNETO, EPESTADO) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, detalle.getIdPago());
            ps.setString(2, detalle.getIdEmpleado());
            ps.setDouble(3, detalle.getEpSueldo());
            ps.setDouble(4, detalle.getEpBonificaciones());
            ps.setDouble(5, detalle.getEpDescuentos());
            ps.setDouble(6, detalle.getEpValorNeto());
            ps.setString(7, detalle.getEpEstado());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean existeEmpleadoEnPago(Connection conn, String idPago, String idEmpleado)
            throws SQLException {
        String sql = "SELECT 1 FROM EMPLEADOXPAGOS "
                + "WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(IDEMPLEADO) = TRIM(?) LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPago != null ? idPago.trim() : "");
            ps.setString(2, idEmpleado != null ? idEmpleado.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static List<EmpleadoXPago> consultarPorPago(Connection conn, String idPago) throws SQLException {
        List<EmpleadoXPago> lista = new ArrayList<>();
        String sql = "SELECT ep.IDPAGO, ep.IDEMPLEADO, ep.EPSUELDO, ep.EPBONIFICACIONES, "
                + "ep.EPDESCUENTOS, ep.EPVALORNETO, ep.EPESTADO, "
                + "e.EMPCEDULA, e.EMPNOMBRE1, e.EMPNOMBRE2, e.EMPAPELLIDO1, e.EMPAPELLIDO2 "
                + "FROM EMPLEADOXPAGOS ep "
                + "INNER JOIN EMPLEADOS e ON TRIM(ep.IDEMPLEADO) = TRIM(e.IDEMPLEADO) "
                + "WHERE TRIM(ep.IDPAGO) = TRIM(?) "
                + "ORDER BY e.EMPAPELLIDO1, e.EMPNOMBRE1, ep.IDEMPLEADO";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPago != null ? idPago.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public static boolean bloquearEmpleadoEnPago(Connection conn, String idPago, String idEmpleado)
            throws SQLException {
        String sql = "SELECT 1 FROM EMPLEADOXPAGOS WHERE IDPAGO = ? AND IDEMPLEADO = ? FOR UPDATE";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, idPago);
            sentencia.setString(2, idEmpleado);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public static boolean recalcularMontosEmpleado(Connection conn, String idPago, String idEmpleado)
            throws SQLException {
        String sql = """
                WITH montos AS (
                    SELECT
                        COALESCE((SELECT SUM(BEVALOR) FROM BONIFICACIONESXEMPLEADO
                                  WHERE IDPAGO = ? AND IDEMPLEADO = ?), 0) AS bonificaciones,
                        COALESCE((SELECT SUM(DEVALOR) FROM DESCUENTOSXEMPLEADOS
                                  WHERE IDPAGO = ? AND IDEMPLEADO = ?), 0) AS descuentos
                )
                UPDATE EMPLEADOXPAGOS AS detalle
                   SET EPBONIFICACIONES = montos.bonificaciones,
                       EPDESCUENTOS = montos.descuentos,
                       EPVALORNETO = detalle.EPSUELDO + montos.bonificaciones - montos.descuentos
                  FROM montos
                 WHERE detalle.IDPAGO = ? AND detalle.IDEMPLEADO = ?
                """;
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, idPago);
            sentencia.setString(2, idEmpleado);
            sentencia.setString(3, idPago);
            sentencia.setString(4, idEmpleado);
            sentencia.setString(5, idPago);
            sentencia.setString(6, idEmpleado);
            return sentencia.executeUpdate() == 1;
        }
    }

    private static EmpleadoXPago mapear(ResultSet rs) throws SQLException {
        EmpleadoXPago detalle = new EmpleadoXPago();
        detalle.setIdPago(rs.getString("IDPAGO"));
        detalle.setIdEmpleado(rs.getString("IDEMPLEADO"));
        detalle.setEpSueldo(rs.getDouble("EPSUELDO"));
        detalle.setEpBonificaciones(rs.getDouble("EPBONIFICACIONES"));
        detalle.setEpDescuentos(rs.getDouble("EPDESCUENTOS"));
        detalle.setEpValorNeto(rs.getDouble("EPVALORNETO"));
        detalle.setEpEstado(rs.getString("EPESTADO"));
        detalle.setCedulaEmpleado(rs.getString("EMPCEDULA"));
        detalle.setNombreCompletoEmpleado(construirNombreCompleto(
                rs.getString("EMPNOMBRE1"),
                rs.getString("EMPNOMBRE2"),
                rs.getString("EMPAPELLIDO1"),
                rs.getString("EMPAPELLIDO2")
        ));
        return detalle;
    }

    private static String construirNombreCompleto(String nom1, String nom2, String ape1, String ape2) {
        StringBuilder sb = new StringBuilder();
        agregarParte(sb, ape1);
        agregarParte(sb, ape2);
        agregarParte(sb, nom1);
        agregarParte(sb, nom2);
        return sb.toString().trim();
    }

    private static void agregarParte(StringBuilder sb, String texto) {
        if (texto != null && !texto.trim().isEmpty()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(texto.trim());
        }
    }
}
