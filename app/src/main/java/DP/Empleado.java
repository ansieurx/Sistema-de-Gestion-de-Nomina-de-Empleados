package DP;

import MD.EmpleadoMD;
import MD.HistorialSalarioMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Empleado {

    private static final List<String> TIPOS_SANGRE_VALIDOS = Arrays.asList(
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );
    private static final List<String> TIPOS_CONTRATO_VALIDOS = Arrays.asList(
            "Temporal", "Permanente", "Tercerizado", "Servicios Profesionales"
    );

    private String idEmpleado;
    private String idRol;
    private String idDepartamentos;
    private String empCedula;
    private String empNombre1;
    private String empNombre2;
    private String empApellido1;
    private String empApellido2;
    private String empSexo;
    private LocalDate empFechaNacimiento;
    private String empTipoSangre;
    private String empTipoContrato;
    private String empMail;
    private String empCiudad;
    private String empDireccion;
    private String empTelefono;
    private String empCelular;
    private double empSueldoBase;
    private String empBanco;
    private String empCuenta;
    private LocalDate empFechaIngreso;
    private String empEstado;

    private String nombreRol;
    private String nombreDepartamento;

    public Empleado() {
        this.empEstado = "ACT";
    }

    public Empleado(String idEmpleado, String idRol, String idDepartamentos, String empCedula,
                    String empNombre1, String empNombre2, String empApellido1, String empApellido2,
                    String empSexo, LocalDate empFechaNacimiento, String empTipoSangre, String empTipoContrato,
                    String empMail, String empCiudad, String empDireccion, String empTelefono, String empCelular,
                    double empSueldoBase, String empBanco, String empCuenta, LocalDate empFechaIngreso, String empEstado) {
        setIdEmpleado(idEmpleado);
        setIdRol(idRol);
        setIdDepartamentos(idDepartamentos);
        setEmpCedula(empCedula);
        setEmpNombre1(empNombre1);
        setEmpNombre2(empNombre2);
        setEmpApellido1(empApellido1);
        setEmpApellido2(empApellido2);
        setEmpSexo(empSexo);
        setEmpFechaNacimiento(empFechaNacimiento);
        setEmpTipoSangre(empTipoSangre);
        setEmpTipoContrato(empTipoContrato);
        setEmpMail(empMail);
        setEmpCiudad(empCiudad);
        setEmpDireccion(empDireccion);
        setEmpTelefono(empTelefono);
        setEmpCelular(empCelular);
        setEmpSueldoBase(empSueldoBase);
        setEmpBanco(empBanco);
        setEmpCuenta(empCuenta);
        setEmpFechaIngreso(empFechaIngreso);
        setEmpEstado(empEstado);
    }

    public void validarDatos() {
        validarCamposObligatorios();
        validarTelefonosYCedula();
        validarCatalogosYCorreo();
        validarEdadYSueldo();
    }

    private void validarCamposObligatorios() {
        if (esVacio(idEmpleado) || esVacio(idRol) || esVacio(idDepartamentos)
                || esVacio(empCedula) || esVacio(empNombre1) || esVacio(empApellido1)
                || esVacio(empMail) || esVacio(empCiudad) || esVacio(empDireccion)
                || esVacio(empCelular) || esVacio(empBanco) || esVacio(empCuenta)) {
            throw new IllegalArgumentException("Todos los campos obligatorios del colaborador deben estar completos.");
        }
        if (empFechaNacimiento == null || empFechaIngreso == null) {
            throw new IllegalArgumentException("Las fechas de nacimiento e ingreso son obligatorias.");
        }
    }

    private void validarTelefonosYCedula() {
        if (!getIdEmpleado().matches("EMP-\\d+")) {
            throw new IllegalArgumentException("El código del empleado debe tener el formato EMP-n (ejemplo: EMP-001).");
        }
        if (!getEmpCedula().matches("\\d{10}")) {
            throw new IllegalArgumentException("La cédula debe tener exactamente 10 dígitos numéricos.");
        }
        if (!getEmpCelular().matches("\\d{10}")) {
            throw new IllegalArgumentException("El celular debe tener exactamente 10 dígitos numéricos.");
        }
        String telefono = getEmpTelefono();
        if (telefono != null && !telefono.isEmpty() && !telefono.matches("\\d{10}")) {
            throw new IllegalArgumentException("El teléfono fijo debe tener exactamente 10 dígitos numéricos.");
        }
    }

    private void validarCatalogosYCorreo() {
        String correo = getEmpMail();
        if (!correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("El formato del correo electrónico no es válido.");
        }
        String sexo = getEmpSexo();
        if (!"M".equals(sexo) && !"F".equals(sexo)) {
            throw new IllegalArgumentException("El sexo debe ser 'M' o 'F'.");
        }
        if (!TIPOS_SANGRE_VALIDOS.contains(getEmpTipoSangre())) {
            throw new IllegalArgumentException("El tipo de sangre ingresado no es válido.");
        }
        if (!TIPOS_CONTRATO_VALIDOS.contains(getEmpTipoContrato())) {
            throw new IllegalArgumentException("El tipo de contrato ingresado no es válido.");
        }
        String estado = getEmpEstado();
        if (!"ACT".equals(estado) && !"INA".equals(estado)) {
            throw new IllegalArgumentException("El estado del empleado debe ser 'ACT' o 'INA'.");
        }
    }

    private void validarEdadYSueldo() {
        int edadAlIngreso = Period.between(empFechaNacimiento, empFechaIngreso).getYears();
        if (edadAlIngreso < 18) {
            throw new IllegalArgumentException("El empleado no cumple la edad mínima legal");
        }
        if (empSueldoBase < 0) {
            throw new IllegalArgumentException("El sueldo base no puede ser negativo.");
        }
    }

    public boolean estaActivo() {
        return "ACT".equalsIgnoreCase(getEmpEstado());
    }

    public boolean registrarDP(Connection conexion) throws SQLException {
        this.empEstado = "ACT";
        if (esVacio(this.idEmpleado)) {
            setIdEmpleado(EmpleadoMD.generarSiguienteCodigo(conexion));
        }
        validarDatos();
        return EmpleadoMD.insertar(conexion, this);
    }

    public boolean actualizarDP(Connection conexion) throws SQLException {
        return actualizarDP(conexion, "sistema");
    }

    public boolean actualizarDP(Connection conexion, String usuarioEditor) throws SQLException {
        validarDatos();
        Double sueldoAnterior = EmpleadoMD.consultarSueldoBase(conexion, getIdEmpleado());
        boolean cambioSueldo = sueldoAnterior != null && Math.abs(this.empSueldoBase - sueldoAnterior) > 0.001;
        int historialAntes = cambioSueldo ? HistorialSalarioMD.contarPorEmpleado(conexion, getIdEmpleado()) : 0;

        boolean actualizado = EmpleadoMD.actualizar(conexion, this);
        if (actualizado && cambioSueldo) {
            int historialDespues = HistorialSalarioMD.contarPorEmpleado(conexion, getIdEmpleado());
            if (historialDespues == historialAntes) {
                HistorialSalarioMD.registrarCambioSueldo(conexion, getIdEmpleado(), sueldoAnterior, usuarioEditor);
            }
        }
        return actualizado;
    }

    public static ArrayList<Empleado> buscarPorCriterioDP(Connection conn, String criterio) throws SQLException {
        if (criterio == null || criterio.trim().isEmpty()) {
            return new ArrayList<>(consultarTodosDP(conn));
        }
        return EmpleadoMD.buscarPorCriterio(conn, criterio.trim());
    }

    public static void inactivarEmpleadoDP(Connection conn, String idEmpleado) throws SQLException {
        if (idEmpleado == null || idEmpleado.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del empleado es obligatorio.");
        }
        String idLimpio = idEmpleado.trim();
        if (EmpleadoMD.tieneRolAbierto(conn, idLimpio)) {
            throw new IllegalArgumentException(
                    "El empleado tiene un rol de pagos abierto (ABI). Debe resolverlo antes de inactivarlo."
            );
        }
        if (!EmpleadoMD.cambiarEstado(conn, idLimpio, "INA")) {
            throw new IllegalArgumentException("No se encontró el empleado seleccionado.");
        }
    }

    public static void reintegrarEmpleadoDP(Connection conn, String idEmpleado) throws SQLException {
        if (idEmpleado == null || idEmpleado.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del empleado es obligatorio.");
        }
        if (!EmpleadoMD.cambiarEstado(conn, idEmpleado.trim(), "ACT")) {
            throw new IllegalArgumentException("No se encontró el empleado seleccionado.");
        }
    }

    public static ArrayList<Empleado> consultarActivosDP(Connection conn) throws SQLException {
        return EmpleadoMD.consultarActivos(conn);
    }

    public boolean eliminarDP(Connection conexion) throws SQLException {
        if (esVacio(idEmpleado)) throw new IllegalArgumentException("El código del empleado es obligatorio.");
        return EmpleadoMD.eliminar(conexion, getIdEmpleado());
    }

    public static List<Empleado> consultarTodosDP(Connection conexion) throws SQLException {
        return EmpleadoMD.consultarTodos(conexion);
    }

    public static String generarSiguienteCodigoDP(Connection conexion) throws SQLException {
        return EmpleadoMD.generarSiguienteCodigo(conexion);
    }

    public String getIdEmpleado() {
        return limpiarTexto(idEmpleado);
    }

    public void setIdEmpleado(String idEmpleado) {
        this.idEmpleado = limpiarTexto(idEmpleado);
    }

    public String getIdRol() {
        return limpiarTexto(idRol);
    }

    public void setIdRol(String idRol) {
        this.idRol = limpiarTexto(idRol);
    }

    public String getIdDepartamentos() {
        return limpiarTexto(idDepartamentos);
    }

    public void setIdDepartamentos(String idDepartamentos) {
        this.idDepartamentos = limpiarTexto(idDepartamentos);
    }

    public String getEmpCedula() {
        return limpiarTexto(empCedula);
    }

    public void setEmpCedula(String empCedula) {
        this.empCedula = limpiarTexto(empCedula);
    }

    public String getEmpNombre1() {
        return empNombre1;
    }

    public void setEmpNombre1(String empNombre1) {
        this.empNombre1 = limpiarTexto(empNombre1);
    }

    public String getEmpNombre2() {
        return empNombre2;
    }

    public void setEmpNombre2(String empNombre2) {
        this.empNombre2 = normalizarOpcional(empNombre2);
    }

    public String getEmpApellido1() {
        return empApellido1;
    }

    public void setEmpApellido1(String empApellido1) {
        this.empApellido1 = limpiarTexto(empApellido1);
    }

    public String getEmpApellido2() {
        return empApellido2;
    }

    public void setEmpApellido2(String empApellido2) {
        this.empApellido2 = normalizarOpcional(empApellido2);
    }

    public String getEmpSexo() {
        return limpiarTexto(empSexo);
    }

    public void setEmpSexo(String empSexo) {
        this.empSexo = limpiarTexto(empSexo);
    }

    public LocalDate getEmpFechaNacimiento() {
        return empFechaNacimiento;
    }

    public void setEmpFechaNacimiento(LocalDate empFechaNacimiento) {
        this.empFechaNacimiento = empFechaNacimiento;
    }

    public String getEmpTipoSangre() {
        return limpiarTexto(empTipoSangre);
    }

    public void setEmpTipoSangre(String empTipoSangre) {
        this.empTipoSangre = limpiarTexto(empTipoSangre);
    }

    public String getEmpTipoContrato() {
        return empTipoContrato;
    }

    public void setEmpTipoContrato(String empTipoContrato) {
        this.empTipoContrato = limpiarTexto(empTipoContrato);
    }

    public String getEmpMail() {
        return empMail;
    }

    public void setEmpMail(String empMail) {
        this.empMail = limpiarTexto(empMail);
    }

    public String getEmpCiudad() {
        return empCiudad;
    }

    public void setEmpCiudad(String empCiudad) {
        this.empCiudad = limpiarTexto(empCiudad);
    }

    public String getEmpDireccion() {
        return empDireccion;
    }

    public void setEmpDireccion(String empDireccion) {
        this.empDireccion = limpiarTexto(empDireccion);
    }

    public String getEmpTelefono() {
        return normalizarOpcional(empTelefono);
    }

    public void setEmpTelefono(String empTelefono) {
        this.empTelefono = normalizarOpcional(empTelefono);
    }

    public String getEmpCelular() {
        return limpiarTexto(empCelular);
    }

    public void setEmpCelular(String empCelular) {
        this.empCelular = limpiarTexto(empCelular);
    }

    public double getEmpSueldoBase() {
        return empSueldoBase;
    }

    public void setEmpSueldoBase(double empSueldoBase) {
        this.empSueldoBase = empSueldoBase;
    }

    public String getEmpBanco() {
        return empBanco;
    }

    public void setEmpBanco(String empBanco) {
        this.empBanco = limpiarTexto(empBanco);
    }

    public String getEmpCuenta() {
        return limpiarTexto(empCuenta);
    }

    public void setEmpCuenta(String empCuenta) {
        this.empCuenta = limpiarTexto(empCuenta);
    }

    public LocalDate getEmpFechaIngreso() {
        return empFechaIngreso;
    }

    public void setEmpFechaIngreso(LocalDate empFechaIngreso) {
        this.empFechaIngreso = empFechaIngreso;
    }

    public String getEmpEstado() {
        return limpiarTexto(empEstado);
    }

    public void setEmpEstado(String empEstado) {
        this.empEstado = limpiarTexto(empEstado);
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }

    public String getNombreDepartamento() {
        return nombreDepartamento;
    }

    public void setNombreDepartamento(String nombreDepartamento) {
        this.nombreDepartamento = nombreDepartamento;
    }

    @Override
    public String toString() {
        return ((getEmpNombre1() == null ? "" : getEmpNombre1()) + " "
                + (getEmpApellido1() == null ? "" : getEmpApellido1()) + " ("
                + (getIdEmpleado() == null ? "" : getIdEmpleado()) + ")").trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Empleado otro)) {
            return false;
        }
        return Objects.equals(getIdEmpleado(), otro.getIdEmpleado());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getIdEmpleado());
    }

    private String limpiarTexto(String valor) {
        return valor != null ? valor.trim() : null;
    }

    private String normalizarOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
