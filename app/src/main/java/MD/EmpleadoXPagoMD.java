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
                + "e.EMPCEDULA, e.EMPNOMBRE1, e.EMPNOMBRE2, e.EMPAPELLIDO1, e.EMPAPELLIDO2, "
                + "e.EMPBANCO, e.EMPCUENTA, r.ROLDESCRIPCION AS NOMBRE_CARGO, d.DEPNOMBRE AS NOMBRE_DEPARTAMENTO "
                + "FROM EMPLEADOXPAGOS ep "
                + "INNER JOIN EMPLEADOS e ON TRIM(ep.IDEMPLEADO) = TRIM(e.IDEMPLEADO) "
                + "LEFT JOIN ROLES r ON TRIM(e.IDROL) = TRIM(r.IDROL) "
                + "LEFT JOIN DEPARTAMENTOS d ON TRIM(e.IDDEPARTAMENTOS) = TRIM(d.IDDEPARTAMENTOS) "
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
        String sql = "SELECT 1 FROM EMPLEADOXPAGOS WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(IDEMPLEADO) = TRIM(?) FOR UPDATE";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, idPago != null ? idPago.trim() : "");
            sentencia.setString(2, idEmpleado != null ? idEmpleado.trim() : "");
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
                                  WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(IDEMPLEADO) = TRIM(?)), 0) AS bonificaciones,
                        COALESCE((SELECT SUM(DEVALOR) FROM DESCUENTOSXEMPLEADOS
                                  WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(IDEMPLEADO) = TRIM(?)), 0) AS descuentos
                )
                UPDATE EMPLEADOXPAGOS AS detalle
                   SET EPBONIFICACIONES = montos.bonificaciones,
                       EPDESCUENTOS = montos.descuentos,
                       EPVALORNETO = detalle.EPSUELDO + montos.bonificaciones - montos.descuentos
                  FROM montos
                 WHERE TRIM(detalle.IDPAGO) = TRIM(?) AND TRIM(detalle.IDEMPLEADO) = TRIM(?)
                """;
        String pagoLimpio = idPago != null ? idPago.trim() : "";
        String empLimpio = idEmpleado != null ? idEmpleado.trim() : "";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, pagoLimpio);
            sentencia.setString(2, empLimpio);
            sentencia.setString(3, pagoLimpio);
            sentencia.setString(4, empLimpio);
            sentencia.setString(5, pagoLimpio);
            sentencia.setString(6, empLimpio);
            return sentencia.executeUpdate() == 1;
        }
    }

    public static boolean actualizarEstadoPorPago(Connection conn, String idPago, String nuevoEstado)
            throws SQLException {
        String sql = "UPDATE EMPLEADOXPAGOS SET EPESTADO = ? "
                + "WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(EPESTADO) <> 'ANU'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado != null ? nuevoEstado.trim() : "PEND");
            ps.setString(2, idPago != null ? idPago.trim() : "");
            return ps.executeUpdate() >= 0;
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
        detalle.setBancoEmpleado(rs.getString("EMPBANCO"));
        detalle.setCuentaEmpleado(rs.getString("EMPCUENTA"));
        detalle.setCargoEmpleado(rs.getString("NOMBRE_CARGO"));
        detalle.setDepartamentoEmpleado(rs.getString("NOMBRE_DEPARTAMENTO"));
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
