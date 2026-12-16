package MD;

import DP.CargaFamiliar;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos para la tabla CARGAS_FAMILIARES (HU-14). */
public final class CargaFamiliarMD {

    private static final String SELECT_BASE = "SELECT c.IDCARGA, c.IDEMPLEADO, c.CARCEDULA, "
            + "c.CARNOMBRE1, c.CARNOMBRE2, c.CARAPELLIDO1, c.CARAPELLIDO2, "
            + "c.CARSEXO, c.CARFECHANACIMIENTO, c.CARPARENTESCO, c.CARESTADOCIVIL, "
            + "c.CARCONDICIONDEPENDENCIA, c.CARESTADO, "
            + "TRIM(COALESCE(e.EMPAPELLIDO1, '') || ' ' || COALESCE(e.EMPNOMBRE1, '')) AS NOMBRE_EMPLEADO "
            + "FROM CARGAS_FAMILIARES c "
            + "INNER JOIN EMPLEADOS e ON TRIM(c.IDEMPLEADO) = TRIM(e.IDEMPLEADO) ";

    private CargaFamiliarMD() {
    }

    public static boolean insertar(Connection conn, CargaFamiliar c) throws SQLException {
        String sql = "INSERT INTO CARGAS_FAMILIARES "
                + "(IDCARGA, IDEMPLEADO, CARCEDULA, CARNOMBRE1, CARNOMBRE2, CARAPELLIDO1, CARAPELLIDO2, "
                + "CARSEXO, CARFECHANACIMIENTO, CARPARENTESCO, CARESTADOCIVIL, CARCONDICIONDEPENDENCIA, CARESTADO) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getIdCarga());
            ps.setString(2, c.getIdEmpleado());
            ps.setString(3, c.getCarCedula());
            ps.setString(4, c.getCarNombre1());
            asignarOpcional(ps, 5, c.getCarNombre2());
            ps.setString(6, c.getCarApellido1());
            asignarOpcional(ps, 7, c.getCarApellido2());
            ps.setString(8, c.getCarSexo());
            ps.setDate(9, Date.valueOf(c.getCarFechaNacimiento()));
            ps.setString(10, c.getCarParentesco());
            ps.setString(11, c.getCarEstadoCivil());
            ps.setString(12, c.getCarCondicionDependencia());
            ps.setString(13, c.getCarEstado());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean actualizar(Connection conn, CargaFamiliar c) throws SQLException {
        String sql = "UPDATE CARGAS_FAMILIARES SET IDEMPLEADO = ?, CARCEDULA = ?, "
                + "CARNOMBRE1 = ?, CARNOMBRE2 = ?, CARAPELLIDO1 = ?, CARAPELLIDO2 = ?, "
                + "CARSEXO = ?, CARFECHANACIMIENTO = ?, CARPARENTESCO = ?, CARESTADOCIVIL = ?, "
                + "CARCONDICIONDEPENDENCIA = ? "
                + "WHERE TRIM(IDCARGA) = TRIM(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getIdEmpleado());
            ps.setString(2, c.getCarCedula());
            ps.setString(3, c.getCarNombre1());
            asignarOpcional(ps, 4, c.getCarNombre2());
            ps.setString(5, c.getCarApellido1());
            asignarOpcional(ps, 6, c.getCarApellido2());
            ps.setString(7, c.getCarSexo());
            ps.setDate(8, Date.valueOf(c.getCarFechaNacimiento()));
            ps.setString(9, c.getCarParentesco());
            ps.setString(10, c.getCarEstadoCivil());
            ps.setString(11, c.getCarCondicionDependencia());
            ps.setString(12, c.getIdCarga());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean cambiarEstado(Connection conn, String idCarga, String nuevoEstado)
            throws SQLException {
        String sql = "UPDATE CARGAS_FAMILIARES SET CARESTADO = ? WHERE TRIM(IDCARGA) = TRIM(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado != null ? nuevoEstado.trim() : "ACT");
            ps.setString(2, idCarga != null ? idCarga.trim() : "");
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean existeCedula(Connection conn, String cedula, String idCargaExcluir)
            throws SQLException {
        boolean tieneExclusion = idCargaExcluir != null && !idCargaExcluir.trim().isEmpty();
        String sql = tieneExclusion
                ? "SELECT 1 FROM CARGAS_FAMILIARES WHERE TRIM(CARCEDULA) = TRIM(?) AND TRIM(IDCARGA) <> TRIM(?) LIMIT 1"
                : "SELECT 1 FROM CARGAS_FAMILIARES WHERE TRIM(CARCEDULA) = TRIM(?) LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula != null ? cedula.trim() : "");
            if (tieneExclusion) {
                ps.setString(2, idCargaExcluir.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static boolean esEmpleadoActivo(Connection conn, String idEmpleado) throws SQLException {
        String sql = "SELECT 1 FROM EMPLEADOS WHERE TRIM(IDEMPLEADO) = TRIM(?) AND TRIM(EMPESTADO) = 'ACT' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idEmpleado != null ? idEmpleado.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static List<CargaFamiliar> consultarPorEmpleado(Connection conn, String idEmpleado)
            throws SQLException {
        List<CargaFamiliar> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + "WHERE TRIM(c.IDEMPLEADO) = TRIM(?) "
                + "ORDER BY c.CARAPELLIDO1, c.CARNOMBRE1, c.IDCARGA";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idEmpleado != null ? idEmpleado.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public static List<CargaFamiliar> consultarTodos(Connection conn) throws SQLException {
        List<CargaFamiliar> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY c.IDEMPLEADO, c.CARAPELLIDO1, c.CARNOMBRE1";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public static String generarSiguienteCodigo(Connection conn) throws SQLException {
        int max = 0;
        String sql = "SELECT IDCARGA FROM CARGAS_FAMILIARES";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString(1);
                if (codigo != null) {
                    String limpio = codigo.trim().toUpperCase();
                    if (limpio.matches("CAR-\\d+")) {
                        int numero = Integer.parseInt(limpio.substring(4));
                        if (numero > max) {
                            max = numero;
                        }
                    }
                }
            }
        }
        return String.format("CAR-%03d", max + 1);
    }

    private static void asignarOpcional(PreparedStatement ps, int indice, String valor) throws SQLException {
        if (valor == null || valor.trim().isEmpty()) {
            ps.setNull(indice, java.sql.Types.VARCHAR);
        } else {
            ps.setString(indice, valor.trim());
        }
    }

    private static CargaFamiliar mapear(ResultSet rs) throws SQLException {
        CargaFamiliar c = new CargaFamiliar();
        c.setIdCarga(rs.getString("IDCARGA"));
        c.setIdEmpleado(rs.getString("IDEMPLEADO"));
        c.setCarCedula(rs.getString("CARCEDULA"));
        c.setCarNombre1(rs.getString("CARNOMBRE1"));
        c.setCarNombre2(rs.getString("CARNOMBRE2"));
        c.setCarApellido1(rs.getString("CARAPELLIDO1"));
        c.setCarApellido2(rs.getString("CARAPELLIDO2"));
        c.setCarSexo(rs.getString("CARSEXO"));
        Date fechaNac = rs.getDate("CARFECHANACIMIENTO");
        c.setCarFechaNacimiento(fechaNac != null ? fechaNac.toLocalDate() : null);
        c.setCarParentesco(rs.getString("CARPARENTESCO"));
        c.setCarEstadoCivil(rs.getString("CARESTADOCIVIL"));
        c.setCarCondicionDependencia(rs.getString("CARCONDICIONDEPENDENCIA"));
        c.setCarEstado(rs.getString("CARESTADO"));
        c.setNombreEmpleado(rs.getString("NOMBRE_EMPLEADO"));
        return c;
    }
}
