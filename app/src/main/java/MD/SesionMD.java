package MD;

import DP.Sesion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SesionMD {

    private SesionMD() {
    }

    public static Sesion iniciarSesion(String usuario, String contrasena) throws SQLException {
        Connection conexion = Conexion.conectar(usuario, contrasena);
        try {
            String rol = consultarRolUsuario(conexion);
            return new Sesion(usuario, rol, conexion);
        } catch (SQLException ex) {
            Conexion.cerrarConexion(conexion);
            throw ex;
        }
    }

    private static String consultarRolUsuario(Connection conexion) throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            return null;
        }

        String sql = "SELECT r.rolname "
                + "FROM pg_roles r "
                + "JOIN pg_auth_members m ON r.oid = m.roleid "
                + "JOIN pg_roles u ON u.oid = m.member "
                + "WHERE u.rolname = current_user "
                + "AND r.rolname IN ('rol_gerente', 'rol_jefe', 'rol_auxiliar')";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            if (resultado.next()) {
                return resultado.getString("rolname");
            }
        }
        return null;
    }
}
