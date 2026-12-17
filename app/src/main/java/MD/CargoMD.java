package MD;

import DP.Cargo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CargoMD {

    private CargoMD() {
    }

    public static boolean insertar(Connection conexion, Cargo cargo) throws SQLException {
        String sql = "INSERT INTO ROLES (IDROL, ROLDESCRIPCION, ROLESTADO) VALUES (?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cargo.getIdRol());
            sentencia.setString(2, cargo.getRolDescripcion());
            sentencia.setString(3, cargo.getRolEstado());
            return sentencia.executeUpdate() > 0;
        }
    }

    public static boolean actualizar(Connection conexion, Cargo cargo) throws SQLException {
        String sql = "UPDATE ROLES SET ROLDESCRIPCION = ?, ROLESTADO = ? WHERE IDROL = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cargo.getRolDescripcion());
            sentencia.setString(2, cargo.getRolEstado());
            sentencia.setString(3, cargo.getIdRol());
            return sentencia.executeUpdate() > 0;
        }
    }

    public static boolean cambiarEstado(Connection conexion, String idRol, String nuevoEstado) throws SQLException {
        String sql = "UPDATE ROLES SET ROLESTADO = ? WHERE IDROL = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, nuevoEstado);
            sentencia.setString(2, idRol);
            return sentencia.executeUpdate() > 0;
        }
    }

    public static boolean eliminar(Connection conexion, String idRol) throws SQLException {
        String sql = "DELETE FROM ROLES WHERE IDROL = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, idRol);
            return sentencia.executeUpdate() > 0;
        }
    }

    public static List<Cargo> consultarTodos(Connection conexion) throws SQLException {
        List<Cargo> lista = new ArrayList<>();
        String sql = "SELECT IDROL, ROLDESCRIPCION, ROLESTADO FROM ROLES ORDER BY IDROL";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Cargo cargo = new Cargo();
                cargo.setIdRol(resultado.getString("IDROL"));
                cargo.setRolDescripcion(resultado.getString("ROLDESCRIPCION"));
                cargo.setRolEstado(resultado.getString("ROLESTADO"));
                lista.add(cargo);
            }
        }
        return lista;
    }

    public static String generarSiguienteCodigo(Connection conexion) throws SQLException {
        int max = 0;
        try (PreparedStatement sentencia = conexion.prepareStatement("SELECT IDROL FROM ROLES");
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                String codigo = resultado.getString(1);
                if (codigo != null) {
                    String limpio = codigo.trim().toUpperCase();
                    if (limpio.matches("ROL-\\d+")) {
                        int numero = Integer.parseInt(limpio.substring(4));
                        if (numero > max) {
                            max = numero;
                        }
                    }
                }
            }
        }
        return String.format("ROL-%03d", max + 1);
    }
}
