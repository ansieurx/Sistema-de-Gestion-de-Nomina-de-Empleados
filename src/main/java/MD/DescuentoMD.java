package MD;

import DP.Descuento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos para el catálogo de conceptos de descuento (DESCUENTOS). */
public class DescuentoMD {

    private DescuentoMD() {
    }

    public static boolean insertar(Connection conn, Descuento d) throws SQLException {
        String sql = "INSERT INTO DESCUENTOS (IDDESCUENTOS, DESDESCRIPCION, DESVALOR, DESESTADO) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getIdDescuento());
            ps.setString(2, d.getDesDescripcion());
            ps.setDouble(3, d.getDesValor());
            ps.setString(4, d.getDesEstado());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean actualizar(Connection conn, Descuento d) throws SQLException {
        String sql = "UPDATE DESCUENTOS SET DESDESCRIPCION = ?, DESVALOR = ?, DESESTADO = ? "
                + "WHERE IDDESCUENTOS = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getDesDescripcion());
            ps.setDouble(2, d.getDesValor());
            ps.setString(3, d.getDesEstado());
            ps.setString(4, d.getIdDescuento());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean cambiarEstado(Connection conn, String idDescuento, String nuevoEstado) throws SQLException {
        String sql = "UPDATE DESCUENTOS SET DESESTADO = ? WHERE IDDESCUENTOS = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado != null ? nuevoEstado.trim() : "");
            ps.setString(2, idDescuento != null ? idDescuento.trim() : "");
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean existeCodigo(Connection conn, String idDescuento) throws SQLException {
        String sql = "SELECT 1 FROM DESCUENTOS WHERE IDDESCUENTOS = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idDescuento != null ? idDescuento.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static List<Descuento> consultarTodos(Connection conn) throws SQLException {
        String sql = "SELECT IDDESCUENTOS, DESDESCRIPCION, DESVALOR, DESESTADO "
                + "FROM DESCUENTOS ORDER BY IDDESCUENTOS";
        return ejecutarConsulta(conn, sql);
    }

    public static boolean existeActivo(Connection conn, String idDescuento) throws SQLException {
        String sql = "SELECT 1 FROM DESCUENTOS WHERE TRIM(IDDESCUENTOS) = TRIM(?) AND TRIM(DESESTADO) = 'ACT'";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, idDescuento != null ? idDescuento.trim() : "");
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public static List<Descuento> consultarActivos(Connection conn) throws SQLException {
        String sql = "SELECT IDDESCUENTOS, DESDESCRIPCION, DESVALOR, DESESTADO "
                + "FROM DESCUENTOS WHERE TRIM(DESESTADO) = 'ACT' ORDER BY IDDESCUENTOS";
        return ejecutarConsulta(conn, sql);
    }

    public static String generarSiguienteCodigo(Connection conn) throws SQLException {
        int max = 0;
        try (PreparedStatement ps = conn.prepareStatement("SELECT IDDESCUENTOS FROM DESCUENTOS");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString(1);
                if (codigo != null) {
                    String limpio = codigo.trim().toUpperCase();
                    if (limpio.matches("DES-\\d+")) {
                        int numero = Integer.parseInt(limpio.substring(4));
                        if (numero > max) {
                            max = numero;
                        }
                    }
                }
            }
        }
        return String.format("DES-%03d", max + 1);
    }

    private static List<Descuento> ejecutarConsulta(Connection conn, String sql) throws SQLException {
        List<Descuento> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Descuento d = new Descuento();
                d.setIdDescuento(rs.getString("IDDESCUENTOS"));
                d.setDesDescripcion(rs.getString("DESDESCRIPCION"));
                d.setDesValor(rs.getDouble("DESVALOR"));
                d.setDesEstado(rs.getString("DESESTADO"));
                lista.add(d);
            }
        }
        return lista;
    }
}
