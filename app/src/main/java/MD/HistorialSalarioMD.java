package MD;

import DP.HistorialSalario;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/** Acceso a datos para la tabla HISTORIAL_SALARIO. */
public final class HistorialSalarioMD {

    private HistorialSalarioMD() {
    }

    public static boolean registrarCambioSueldo(Connection conn, String idEmpleado,
                                                double sueldoAnterior, String usuario) throws SQLException {
        String siguienteCodigo = generarSiguienteCodigo(conn);
        String usuarioTexto = (usuario == null || usuario.trim().isEmpty()) ? "sistema" : usuario.trim();
        String motivo = "Cambio de sueldo registrado por usuario: " + usuarioTexto;
        if (motivo.length() > 150) {
            motivo = motivo.substring(0, 150);
        }

        String sql = "INSERT INTO HISTORIAL_SALARIO "
                + "(IDHISTSALARIO, IDEMPLEADO, HSSUELDO, HSFECHACAMBIO, HSMOTIVO) "
                + "VALUES (?, ?, ?, CURRENT_DATE, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, siguienteCodigo);
            ps.setString(2, idEmpleado != null ? idEmpleado.trim() : null);
            ps.setDouble(3, sueldoAnterior);
            ps.setString(4, motivo);
            return ps.executeUpdate() > 0;
        }
    }

    public static int contarPorEmpleado(Connection conn, String idEmpleado) throws SQLException {
        String sql = "SELECT COUNT(*) FROM HISTORIAL_SALARIO WHERE TRIM(IDEMPLEADO) = TRIM(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idEmpleado != null ? idEmpleado.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public static ArrayList<HistorialSalario> consultarPorEmpleado(Connection conn, String idEmpleado)
            throws SQLException {
        ArrayList<HistorialSalario> lista = new ArrayList<>();
        String sql = "SELECT IDHISTSALARIO, IDEMPLEADO, HSSUELDO, HSFECHACAMBIO, HSMOTIVO "
                + "FROM HISTORIAL_SALARIO WHERE TRIM(IDEMPLEADO) = TRIM(?) "
                + "ORDER BY HSFECHACAMBIO DESC, IDHISTSALARIO DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idEmpleado != null ? idEmpleado.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date fecha = rs.getDate("HSFECHACAMBIO");
                    HistorialSalario hs = new HistorialSalario(
                            rs.getString("IDHISTSALARIO"),
                            rs.getString("IDEMPLEADO"),
                            rs.getDouble("HSSUELDO"),
                            fecha != null ? fecha.toLocalDate() : null,
                            rs.getString("HSMOTIVO")
                    );
                    lista.add(hs);
                }
            }
        }
        return lista;
    }

    public static String generarSiguienteCodigo(Connection conn) throws SQLException {
        int max = 0;
        String sql = "SELECT IDHISTSALARIO FROM HISTORIAL_SALARIO";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString(1);
                if (codigo != null) {
                    String limpio = codigo.trim();
                    if (limpio.matches("HS-\\d+")) {
                        int numero = Integer.parseInt(limpio.substring(3));
                        if (numero > max) {
                            max = numero;
                        }
                    }
                }
            }
        }
        return String.format("HS-%04d", max + 1);
    }
}
