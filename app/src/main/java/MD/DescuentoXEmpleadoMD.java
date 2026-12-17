package MD;

import DP.DescuentoXEmpleado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class DescuentoXEmpleadoMD {

    private DescuentoXEmpleadoMD() {
    }

    public static boolean insertar(Connection conn, DescuentoXEmpleado item) throws SQLException {
        String sql = """
                INSERT INTO DESCUENTOSXEMPLEADOS
                    (IDPAGO, IDEMPLEADO, IDDESCUENTOS, DECANTIDAD, DEVALOR, DEESTADO)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (IDPAGO, IDEMPLEADO, IDDESCUENTOS) DO NOTHING
                """;
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            fijarClave(sentencia, item.getIdPago(), item.getIdEmpleado(), item.getIdDescuento());
            sentencia.setBigDecimal(4, item.getDeCantidad());
            sentencia.setBigDecimal(5, item.getDeValor());
            sentencia.setString(6, item.getDeEstado());
            return sentencia.executeUpdate() == 1;
        }
    }

    public static boolean eliminar(Connection conn, String idDescuento, String idPago, String idEmpleado)
            throws SQLException {
        String sql = "DELETE FROM DESCUENTOSXEMPLEADOS WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(IDEMPLEADO) = TRIM(?) AND TRIM(IDDESCUENTOS) = TRIM(?)";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            fijarClave(sentencia, idPago, idEmpleado, idDescuento);
            return sentencia.executeUpdate() == 1;
        }
    }

    public static boolean existeAsignacion(Connection conn, String idDescuento, String idPago, String idEmpleado)
            throws SQLException {
        String sql = "SELECT 1 FROM DESCUENTOSXEMPLEADOS WHERE TRIM(IDPAGO) = TRIM(?) AND TRIM(IDEMPLEADO) = TRIM(?) AND TRIM(IDDESCUENTOS) = TRIM(?)";
        try (PreparedStatement sentencia = conn.prepareStatement(sql)) {
            fijarClave(sentencia, idPago, idEmpleado, idDescuento);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public static List<DescuentoXEmpleado> consultarPorEmpleadoYPago(Connection conn, String idPago,
                                                                     String idEmpleado) throws SQLException {
        String sql = """
                SELECT ajuste.IDPAGO, ajuste.IDEMPLEADO, ajuste.IDDESCUENTOS, ajuste.DECANTIDAD,
                       ajuste.DEVALOR, ajuste.DEESTADO, concepto.DESDESCRIPCION
                  FROM DESCUENTOSXEMPLEADOS ajuste
                  INNER JOIN DESCUENTOS concepto ON TRIM(ajuste.IDDESCUENTOS) = TRIM(concepto.IDDESCUENTOS)
                 WHERE TRIM(ajuste.IDPAGO) = TRIM(?) AND TRIM(ajuste.IDEMPLEADO) = TRIM(?)
                 ORDER BY ajuste.IDDESCUENTOS
                """;
        List<DescuentoXEmpleado> ajustes = new ArrayList<>();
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

    private static DescuentoXEmpleado mapear(ResultSet resultado) throws SQLException {
        DescuentoXEmpleado ajuste = new DescuentoXEmpleado();
        ajuste.setIdPago(resultado.getString("IDPAGO"));
        ajuste.setIdEmpleado(resultado.getString("IDEMPLEADO"));
        ajuste.setIdDescuento(resultado.getString("IDDESCUENTOS"));
        ajuste.setDeCantidad(resultado.getBigDecimal("DECANTIDAD"));
        ajuste.setDeValor(resultado.getBigDecimal("DEVALOR"));
        ajuste.setDeEstado(resultado.getString("DEESTADO"));
        ajuste.setDesDescripcion(resultado.getString("DESDESCRIPCION"));
        return ajuste;
    }
}
