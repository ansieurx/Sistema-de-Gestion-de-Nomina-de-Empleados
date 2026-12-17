package MD;

import DP.Empleado;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import util.TextoUtil;

/** Acceso a datos para el catálogo de empleados. */
public final class EmpleadoMD {

    private static final String COLUMNAS = "IDEMPLEADO, IDROL, IDDEPARTAMENTOS, EMPCEDULA, "
            + "EMPNOMBRE1, EMPNOMBRE2, EMPAPELLIDO1, EMPAPELLIDO2, EMPSEXO, EMPFECHANACIMIENTO, "
            + "EMPTIPOSANGRE, EMPTIPOCONTRATO, EMPMAIL, EMPCIUDAD, EMPDIRECCION, EMPTELEFONO, "
            + "EMPCELULAR, EMPSUELDOBASE, EMPBANCO, EMPCUENTA, EMPFECHAINGRESO, EMPESTADO";

    private static final String SELECT_BASE = "SELECT e.IDEMPLEADO, e.IDROL, e.IDDEPARTAMENTOS, e.EMPCEDULA, "
            + "e.EMPNOMBRE1, e.EMPNOMBRE2, e.EMPAPELLIDO1, e.EMPAPELLIDO2, e.EMPSEXO, e.EMPFECHANACIMIENTO, "
            + "e.EMPTIPOSANGRE, e.EMPTIPOCONTRATO, e.EMPMAIL, e.EMPCIUDAD, e.EMPDIRECCION, e.EMPTELEFONO, "
            + "e.EMPCELULAR, e.EMPSUELDOBASE, e.EMPBANCO, e.EMPCUENTA, e.EMPFECHAINGRESO, e.EMPESTADO, "
            + "r.ROLDESCRIPCION AS NOMBRE_ROL, d.DEPNOMBRE AS NOMBRE_DEPARTAMENTO "
            + "FROM EMPLEADOS e "
            + "LEFT JOIN ROLES r ON e.IDROL = r.IDROL "
            + "LEFT JOIN DEPARTAMENTOS d ON e.IDDEPARTAMENTOS = d.IDDEPARTAMENTOS ";

    private EmpleadoMD() { }

    public static List<Empleado> consultarTodos(Connection conexion) throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY e.EMPAPELLIDO1, e.EMPNOMBRE1";
        try (PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public static ArrayList<Empleado> buscarPorCriterio(Connection conn, String criterio) throws SQLException {
        ArrayList<Empleado> lista = new ArrayList<>();
        String patron = "%" + TextoUtil.normalizarTexto(criterio) + "%";
        String origen = "áéíóúàèìòùäëïöüâêîôûñ";
        String destino = "aeiouaeiouaeiouaeioun";
        String sql = SELECT_BASE
                + "WHERE translate(LOWER(e.IDEMPLEADO), '" + origen + "', '" + destino + "') LIKE ? "
                + "OR translate(LOWER(e.EMPAPELLIDO1), '" + origen + "', '" + destino + "') LIKE ? "
                + "OR translate(LOWER(COALESCE(e.EMPAPELLIDO2, '')), '" + origen + "', '" + destino + "') LIKE ? "
                + "OR translate(LOWER(e.EMPNOMBRE1), '" + origen + "', '" + destino + "') LIKE ? "
                + "ORDER BY e.EMPAPELLIDO1, e.EMPNOMBRE1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            ps.setString(4, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public static Double consultarSueldoBase(Connection conn, String idEmpleado) throws SQLException {
        String sql = "SELECT EMPSUELDOBASE FROM EMPLEADOS WHERE TRIM(IDEMPLEADO) = TRIM(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idEmpleado != null ? idEmpleado.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("EMPSUELDOBASE") : null;
            }
        }
    }

    public static List<String[]> consultarRoles(Connection conexion) throws SQLException {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT IDROL, ROLDESCRIPCION FROM ROLES WHERE ROLESTADO = 'ACT' ORDER BY ROLDESCRIPCION";
        try (PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new String[]{rs.getString(1), rs.getString(2)});
        }
        return lista;
    }

    public static boolean insertar(Connection conexion, Empleado e) throws SQLException {
        validarDepartamentoUnico(conexion, e);
        String sql = "INSERT INTO EMPLEADOS (" + COLUMNAS + ") VALUES (" + "?,".repeat(21) + "? )";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            asignar(ps, e, false);
            return ps.executeUpdate() > 0;
        }
    }

    private static void validarDepartamentoUnico(Connection conexion, Empleado e) throws SQLException {
        String sql = "SELECT 1 FROM EMPLEADOS WHERE (IDEMPLEADO = ? OR EMPCEDULA = ?) "
                + "AND IDDEPARTAMENTOS IS NOT NULL AND IDDEPARTAMENTOS <> ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, e.getIdEmpleado());
            ps.setString(2, e.getEmpCedula());
            ps.setString(3, e.getIdDepartamentos());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new IllegalArgumentException("El empleado ya pertenece a un departamento");
                }
            }
        }
    }

    public static boolean actualizar(Connection conexion, Empleado e) throws SQLException {
        String sql = "UPDATE EMPLEADOS SET IDROL=?, IDDEPARTAMENTOS=?, EMPCEDULA=?, EMPNOMBRE1=?, "
                + "EMPNOMBRE2=?, EMPAPELLIDO1=?, EMPAPELLIDO2=?, EMPSEXO=?, EMPFECHANACIMIENTO=?, "
                + "EMPTIPOSANGRE=?, EMPTIPOCONTRATO=?, EMPMAIL=?, EMPCIUDAD=?, EMPDIRECCION=?, "
                + "EMPTELEFONO=?, EMPCELULAR=?, EMPSUELDOBASE=?, EMPBANCO=?, EMPCUENTA=?, "
                + "EMPFECHAINGRESO=? WHERE IDEMPLEADO=?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            asignar(ps, e, true);
            ps.setString(21, e.getIdEmpleado());
            return ps.executeUpdate() > 0;
        }
    }

    public static String generarSiguienteCodigo(Connection conexion) throws SQLException {
        int max = 0;
        try (PreparedStatement ps = conexion.prepareStatement("SELECT IDEMPLEADO FROM EMPLEADOS");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString(1);
                if (codigo != null && codigo.matches("EMP-\\d+")) {
                    int numero = Integer.parseInt(codigo.substring(4));
                    if (numero > max) {
                        max = numero;
                    }
                }
            }
        }
        return String.format("EMP-%03d", max + 1);
    }

    public static ArrayList<Empleado> consultarActivos(Connection conn) throws SQLException {
        ArrayList<Empleado> lista = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE TRIM(e.EMPESTADO) = 'ACT' ORDER BY e.IDEMPLEADO";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public static boolean tieneRolAbierto(Connection conn, String idEmpleado) throws SQLException {
        String sql = "SELECT COUNT(*) FROM EMPLEADOXPAGOS ep "
                + "INNER JOIN PAGOS p ON ep.IDPAGO = p.IDPAGO "
                + "WHERE ep.IDEMPLEADO = ? AND TRIM(p.PAESTADO) = 'ABI'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idEmpleado != null ? idEmpleado.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public static boolean cambiarEstado(Connection conn, String idEmpleado, String nuevoEstado) throws SQLException {
        String sql = "UPDATE EMPLEADOS SET EMPESTADO = ? WHERE IDEMPLEADO = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, idEmpleado != null ? idEmpleado.trim() : "");
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean eliminar(Connection conexion, String id) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement("DELETE FROM EMPLEADOS WHERE IDEMPLEADO=?")) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static void asignar(PreparedStatement ps, Empleado e, boolean edicion) throws SQLException {
        int i = 1;
        if (!edicion) ps.setString(i++, e.getIdEmpleado());
        ps.setString(i++, e.getIdRol()); ps.setString(i++, e.getIdDepartamentos());
        ps.setString(i++, e.getEmpCedula()); ps.setString(i++, e.getEmpNombre1());
        asignarOpcional(ps, i++, e.getEmpNombre2()); ps.setString(i++, e.getEmpApellido1());
        asignarOpcional(ps, i++, e.getEmpApellido2()); ps.setString(i++, e.getEmpSexo());
        ps.setDate(i++, Date.valueOf(e.getEmpFechaNacimiento())); ps.setString(i++, e.getEmpTipoSangre());
        ps.setString(i++, e.getEmpTipoContrato()); ps.setString(i++, e.getEmpMail());
        ps.setString(i++, e.getEmpCiudad()); ps.setString(i++, e.getEmpDireccion());
        asignarOpcional(ps, i++, e.getEmpTelefono()); ps.setString(i++, e.getEmpCelular());
        ps.setDouble(i++, e.getEmpSueldoBase()); ps.setString(i++, e.getEmpBanco());
        ps.setString(i++, e.getEmpCuenta()); ps.setDate(i++, Date.valueOf(e.getEmpFechaIngreso()));
        if (!edicion) ps.setString(i, e.getEmpEstado());
    }

    private static void asignarOpcional(PreparedStatement ps, int indice, String valor) throws SQLException {
        if (valor == null || valor.trim().isEmpty()) {
            ps.setNull(indice, Types.VARCHAR);
        } else {
            ps.setString(indice, valor.trim());
        }
    }

    private static Empleado mapear(ResultSet rs) throws SQLException {
        Empleado e = new Empleado();
        e.setIdEmpleado(rs.getString("IDEMPLEADO")); e.setIdRol(rs.getString("IDROL"));
        e.setIdDepartamentos(rs.getString("IDDEPARTAMENTOS")); e.setEmpCedula(rs.getString("EMPCEDULA"));
        e.setEmpNombre1(rs.getString("EMPNOMBRE1")); e.setEmpNombre2(rs.getString("EMPNOMBRE2"));
        e.setEmpApellido1(rs.getString("EMPAPELLIDO1")); e.setEmpApellido2(rs.getString("EMPAPELLIDO2"));
        e.setEmpSexo(rs.getString("EMPSEXO")); e.setEmpFechaNacimiento(rs.getDate("EMPFECHANACIMIENTO").toLocalDate());
        e.setEmpTipoSangre(rs.getString("EMPTIPOSANGRE")); e.setEmpTipoContrato(rs.getString("EMPTIPOCONTRATO"));
        e.setEmpMail(rs.getString("EMPMAIL")); e.setEmpCiudad(rs.getString("EMPCIUDAD"));
        e.setEmpDireccion(rs.getString("EMPDIRECCION")); e.setEmpTelefono(rs.getString("EMPTELEFONO"));
        e.setEmpCelular(rs.getString("EMPCELULAR")); e.setEmpSueldoBase(rs.getDouble("EMPSUELDOBASE"));
        e.setEmpBanco(rs.getString("EMPBANCO")); e.setEmpCuenta(rs.getString("EMPCUENTA"));
        e.setEmpFechaIngreso(rs.getDate("EMPFECHAINGRESO").toLocalDate()); e.setEmpEstado(rs.getString("EMPESTADO"));
        e.setNombreRol(rs.getString("NOMBRE_ROL")); e.setNombreDepartamento(rs.getString("NOMBRE_DEPARTAMENTO"));
        return e;
    }
}
