package MD;

import DP.Bonificacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos para el catálogo de conceptos de ingreso (BONIFICACIONES). */
public class BonificacionMD {

    private BonificacionMD() {
    }

    public static boolean insertar(Connection conn, Bonificacion b) throws SQLException {
        String sql = "INSERT INTO BONIFICACIONES (IDBONIFICACION, BONDESCRIPCION, BONVALOR, BONESTADO) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getIdBonificacion());
            ps.setString(2, b.getBonDescripcion());
            ps.setDouble(3, b.getBonValor());
            ps.setString(4, b.getBonEstado());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean actualizar(Connection conn, Bonificacion b) throws SQLException {
        String sql = "UPDATE BONIFICACIONES SET BONDESCRIPCION = ?, BONVALOR = ?, BONESTADO = ? "
                + "WHERE IDBONIFICACION = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getBonDescripcion());
            ps.setDouble(2, b.getBonValor());
            ps.setString(3, b.getBonEstado());
            ps.setString(4, b.getIdBonificacion());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean cambiarEstado(Connection conn, String idBonificacion, String nuevoEstado) throws SQLException {
        String sql = "UPDATE BONIFICACIONES SET BONESTADO = ? WHERE IDBONIFICACION = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado != null ? nuevoEstado.trim() : "");
            ps.setString(2, idBonificacion != null ? idBonificacion.trim() : "");
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean existeCodigo(Connection conn, String idBonificacion) throws SQLException {
        String sql = "SELECT 1 FROM BONIFICACIONES WHERE IDBONIFICACION = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBonificacion != null ? idBonificacion.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static List<Bonificacion> consultarTodos(Connection conn) throws SQLException {
        String sql = "SELECT IDBONIFICACION, BONDESCRIPCION, BONVALOR, BONESTADO "
                + "FROM BONIFICACIONES ORDER BY IDBONIFICACION";
        return ejecutarConsulta(conn, sql);
    }

    public static boolean existeActivo(Connection conn, String idBonificacion) throws SQLException {
        String sql = "SELECT 1 FROM BONIFICACIONES WHERE TRIM(IDBONIFICACION) = TRIM(?) AND TRIM(BONESTADO) = 'ACT'";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, idBonificacion != null ? idBonificacion.trim() : "");
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public static List<Bonificacion> consultarActivos(Connection conn) throws SQLException {
        String sql = "SELECT IDBONIFICACION, BONDESCRIPCION, BONVALOR, BONESTADO "
                + "FROM BONIFICACIONES WHERE TRIM(BONESTADO) = 'ACT' ORDER BY IDBONIFICACION";
        return ejecutarConsulta(conn, sql);
    }

    public static String generarSiguienteCodigo(Connection conn) throws SQLException {
        int max = 0;
        try (PreparedStatement ps = conn.prepareStatement("SELECT IDBONIFICACION FROM BONIFICACIONES");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString(1);
                if (codigo != null) {
                    String limpio = codigo.trim().toUpperCase();
                    if (limpio.matches("BON-\\d+")) {
                        int numero = Integer.parseInt(limpio.substring(4));
                        if (numero > max) {
                            max = numero;
                        }
                    }
                }
            }
        }
        return String.format("BON-%03d", max + 1);
    }

    private static List<Bonificacion> ejecutarConsulta(Connection conn, String sql) throws SQLException {
        List<Bonificacion> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Bonificacion b = new Bonificacion();
                b.setIdBonificacion(rs.getString("IDBONIFICACION"));
                b.setBonDescripcion(rs.getString("BONDESCRIPCION"));
                b.setBonValor(rs.getDouble("BONVALOR"));
                b.setBonEstado(rs.getString("BONESTADO"));
                lista.add(b);
            }
        }
        return lista;
    }
}
