package MD;

import DP.BonificacionXEmpleado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class BonificacionXEmpleadoMD {

    private BonificacionXEmpleadoMD() {
    }

    public static boolean insertar(Connection conn, BonificacionXEmpleado item) throws SQLException {
        String sql = """
                INSERT INTO BONIFICACIONESXEMPLEADO
                    (IDPAGO, IDEMPLEADO, IDBONIFICACION, BECANTIDAD, BEVALOR, BEESTADO)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (IDPAGO, IDEMPLEADO, IDBONIFICACION) DO NOTHING
                """;
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            fijarClave(sentencia, item.getIdPago(), item.getIdEmpleado(), item.getIdBonificacion());
            sentencia.setBigDecimal(4, item.getBeCantidad());
            sentencia.setBigDecimal(5, item.getBeValor());
            sentencia.setString(6, item.getBeEstado());
            return sentencia.executeUpdate() == 1;
        }
    }

    public static boolean eliminar(Connection conn, String idBonificacion, String idPago, String idEmpleado)
            throws SQLException {
        String sql = "DELETE FROM BONIFICACIONESXEMPLEADO WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(IDEMPLEADO) = TRIM(?) AND TRIM(IDBONIFICACION) = TRIM(?)";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            fijarClave(sentencia, idPago, idEmpleado, idBonificacion);
            return sentencia.executeUpdate() == 1;
        }
    }

    public static boolean existeAsignacion(Connection conn, String idBonificacion, String idPago, String idEmpleado)
            throws SQLException {
        String sql = "SELECT 1 FROM BONIFICACIONESXEMPLEADO WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(IDEMPLEADO) = TRIM(?) AND TRIM(IDBONIFICACION) = TRIM(?)";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            fijarClave(sentencia, idPago, idEmpleado, idBonificacion);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public static List<BonificacionXEmpleado> consultarPorEmpleadoYPago(Connection conn, String idPago,
                                                                     String idEmpleado) throws SQLException {
        String sql = """
                SELECT ajuste.IDPAGO, ajuste.IDEMPLEADO, ajuste.IDBONIFICACION, ajuste.BECANTIDAD,
                       ajuste.BEVALOR, ajuste.BEESTADO, concepto.BONDESCRIPCION
                  FROM BONIFICACIONESXEMPLEADO ajuste
                  INNER JOIN BONIFICACIONES concepto ON TRIM(ajuste.IDBONIFICACION) = TRIM(concepto.IDBONIFICACION)
                 WHERE TRIM(ajuste.IDPAGO) = TRIM(?) AND TRIM(ajuste.IDEMPLEADO) = TRIM(?)
                 ORDER BY ajuste.IDBONIFICACION
                """;
        List<BonificacionXEmpleado> ajustes = new ArrayList<>();
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            sentencia.setString(1, idPago != null ? idPago.trim() : "");
            sentencia.setString(2, idEmpleado != null ? idEmpleado.trim() : "");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    ajustes.add(mapear(resultado));
                }
            }
        }
        return ajustes;
    }

    private static void fijarClave(PreparedStatement sentencia, String idPago, String idEmpleado,
                                  String codigoConcepto) throws SQLException {
        sentencia.setString(1, idPago != null ? idPago.trim() : "");
        sentencia.setString(2, idEmpleado != null ? idEmpleado.trim() : "");
        sentencia.setString(3, codigoConcepto != null ? codigoConcepto.trim() : "");
    }

    private static BonificacionXEmpleado mapear(ResultSet resultado) throws SQLException {
        BonificacionXEmpleado ajuste = new BonificacionXEmpleado();
        ajuste.setIdPago(resultado.getString("IDPAGO"));
        ajuste.setIdEmpleado(resultado.getString("IDEMPLEADO"));
        ajuste.setIdBonificacion(resultado.getString("IDBONIFICACION"));
        ajuste.setBeCantidad(resultado.getBigDecimal("BECANTIDAD"));
        ajuste.setBeValor(resultado.getBigDecimal("BEVALOR"));
        ajuste.setBeEstado(resultado.getString("BEESTADO"));
        ajuste.setBonDescripcion(resultado.getString("BONDESCRIPCION"));
        return ajuste;
    }
}
