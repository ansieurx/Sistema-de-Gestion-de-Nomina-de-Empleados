package MD;

import DP.Departamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DepartamentoMD {

    private DepartamentoMD() {
    }

    public static boolean insertar(Connection conexion, Departamento departamento) throws SQLException {
        validarEmpleadoUnicoDepartamento(conexion, departamento);
        String sql = "INSERT INTO DEPARTAMENTOS "
                + "(IDDEPARTAMENTOS, DEPNOMBRE, DEPCENTROCOSTOS, IDEMPLEADO_RESPONSABLE, DEPTELEFONO, DEPMAIL, DEPESTADO) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, departamento.getIdDepartamentos());
            sentencia.setString(2, departamento.getDepNombre());
            asignarTextoOpcional(sentencia, 3, departamento.getDepCentroCostos());
            asignarTextoOpcional(sentencia, 4, departamento.getIdEmpleadoResponsable());
            sentencia.setString(5, departamento.getDepTelefono());
            sentencia.setString(6, departamento.getDepMail());
            sentencia.setString(7, departamento.getDepEstado());
            return sentencia.executeUpdate() > 0;
        }
    }

    public static boolean actualizar(Connection conexion, Departamento departamento) throws SQLException {
        validarEmpleadoUnicoDepartamento(conexion, departamento);
        String sql = "UPDATE DEPARTAMENTOS SET DEPNOMBRE = ?, DEPCENTROCOSTOS = ?, "
                + "IDEMPLEADO_RESPONSABLE = ?, DEPTELEFONO = ?, DEPMAIL = ?, DEPESTADO = ? "
                + "WHERE IDDEPARTAMENTOS = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, departamento.getDepNombre());
            asignarTextoOpcional(sentencia, 2, departamento.getDepCentroCostos());
            asignarTextoOpcional(sentencia, 3, departamento.getIdEmpleadoResponsable());
            sentencia.setString(4, departamento.getDepTelefono());
            sentencia.setString(5, departamento.getDepMail());
            sentencia.setString(6, departamento.getDepEstado());
            sentencia.setString(7, departamento.getIdDepartamentos());
            return sentencia.executeUpdate() > 0;
        }
    }

    public static boolean eliminar(Connection conexion, String idDepartamentos) throws SQLException {
        String sql = "DELETE FROM DEPARTAMENTOS WHERE IDDEPARTAMENTOS = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, idDepartamentos);
            return sentencia.executeUpdate() > 0;
        }
    }

    public static List<Departamento> consultarTodos(Connection conexion) throws SQLException {
        List<Departamento> lista = new ArrayList<>();
        String sql = "SELECT d.IDDEPARTAMENTOS, d.DEPNOMBRE, d.DEPCENTROCOSTOS, "
                + "d.IDEMPLEADO_RESPONSABLE, d.DEPTELEFONO, d.DEPMAIL, d.DEPESTADO, "
                + "TRIM(COALESCE(e.EMPNOMBRE1, '') || ' ' || COALESCE(e.EMPAPELLIDO1, '')) AS NOMBRE_RESPONSABLE "
                + "FROM DEPARTAMENTOS d "
                + "LEFT JOIN EMPLEADOS e ON d.IDEMPLEADO_RESPONSABLE = e.IDEMPLEADO "
                + "ORDER BY d.IDDEPARTAMENTOS";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Departamento departamento = new Departamento();
                departamento.setIdDepartamentos(resultado.getString("IDDEPARTAMENTOS"));
                departamento.setDepNombre(resultado.getString("DEPNOMBRE"));
                departamento.setDepCentroCostos(resultado.getString("DEPCENTROCOSTOS"));
                departamento.setIdEmpleadoResponsable(resultado.getString("IDEMPLEADO_RESPONSABLE"));
                departamento.setNombreResponsable(resultado.getString("NOMBRE_RESPONSABLE"));
                departamento.setDepTelefono(resultado.getString("DEPTELEFONO"));
                departamento.setDepMail(resultado.getString("DEPMAIL"));
                departamento.setDepEstado(resultado.getString("DEPESTADO"));
                lista.add(departamento);
            }
        }
        return lista;
    }

    public static String generarSiguienteCodigo(Connection conexion) throws SQLException {
        int max = 0;
        try (PreparedStatement sentencia = conexion.prepareStatement("SELECT IDDEPARTAMENTOS FROM DEPARTAMENTOS");
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                String codigo = resultado.getString(1);
                if (codigo != null) {
                    String limpio = codigo.trim().toUpperCase();
                    if (limpio.matches("DEP-\\d+")) {
                        int numero = Integer.parseInt(limpio.substring(4));
                        if (numero > max) {
                            max = numero;
                        }
                    }
                }
            }
        }
        return String.format("DEP-%03d", max + 1);
    }

    private static void validarEmpleadoUnicoDepartamento(Connection conexion, Departamento departamento)
            throws SQLException {
        String idResponsable = departamento.getIdEmpleadoResponsable();
        if (idResponsable == null || idResponsable.trim().isEmpty()) {
            return;
        }
        String idDepartamento = departamento.getIdDepartamentos();
        String sql = "SELECT 1 FROM EMPLEADOS "
                + "WHERE IDEMPLEADO = ? AND IDDEPARTAMENTOS IS NOT NULL AND IDDEPARTAMENTOS <> ? "
                + "UNION ALL "
                + "SELECT 1 FROM DEPARTAMENTOS "
                + "WHERE IDEMPLEADO_RESPONSABLE = ? AND IDDEPARTAMENTOS <> ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, idResponsable.trim());
            sentencia.setString(2, idDepartamento);
            sentencia.setString(3, idResponsable.trim());
            sentencia.setString(4, idDepartamento);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    throw new IllegalArgumentException("El empleado ya pertenece a un departamento");
                }
            }
        }
    }

    private static void asignarTextoOpcional(PreparedStatement sentencia, int indice, String valor)
            throws SQLException {
        if (valor == null || valor.trim().isEmpty()) {
            sentencia.setNull(indice, Types.VARCHAR);
        } else {
            sentencia.setString(indice, valor.trim());
        }
    }
}
