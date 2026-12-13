package DP;

import MD.DepartamentoMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class Departamento {

    private String idDepartamentos;
    private String depNombre;
    private String depCentroCostos;
    private String idEmpleadoResponsable;
    private String nombreResponsable;
    private String depTelefono;
    private String depMail;
    private String depEstado;

    public Departamento() {
        this.depEstado = "ACT";
    }

    public Departamento(String idDepartamentos, String depNombre, String depCentroCostos,
                        String idEmpleadoResponsable, String depTelefono, String depMail, String depEstado) {
        setIdDepartamentos(idDepartamentos);
        setDepNombre(depNombre);
        setDepCentroCostos(depCentroCostos);
        setIdEmpleadoResponsable(idEmpleadoResponsable);
        setDepTelefono(depTelefono);
        setDepMail(depMail);
        setDepEstado(depEstado);
    }

    public boolean registrarDP(Connection conexion) throws SQLException {
        if (esVacio(this.idDepartamentos)) {
            setIdDepartamentos(DepartamentoMD.generarSiguienteCodigo(conexion));
        }
        validarDatos();
        return DepartamentoMD.insertar(conexion, this);
    }

    public boolean actualizarDP(Connection conexion) throws SQLException {
        validarDatos();
        return DepartamentoMD.actualizar(conexion, this);
    }

    public boolean eliminarDP(Connection conexion) throws SQLException {
        if (esVacio(this.idDepartamentos)) {
            throw new IllegalArgumentException("El código del departamento es obligatorio.");
        }
        return DepartamentoMD.eliminar(conexion, getIdDepartamentos());
    }

    public static List<Departamento> consultarTodosDP(Connection conexion) throws SQLException {
        return DepartamentoMD.consultarTodos(conexion);
    }

    public static String generarSiguienteCodigoDP(Connection conexion) throws SQLException {
        return DepartamentoMD.generarSiguienteCodigo(conexion);
    }

    public void validarDatos() {
        if (esVacio(this.idDepartamentos)) {
            throw new IllegalArgumentException("El código del departamento es obligatorio.");
        }
        if (esVacio(this.depNombre)) {
            throw new IllegalArgumentException("El nombre del departamento es obligatorio.");
        }
        String telefono = getDepTelefono();
        if (esVacio(telefono) || !telefono.matches("\\d{10}")) {
            throw new IllegalArgumentException("El teléfono del departamento debe tener exactamente 10 dígitos numéricos.");
        }
        String correo = getDepMail() != null ? getDepMail().trim() : "";
        if (correo.isEmpty() || !correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("El formato del correo electrónico del departamento no es válido.");
        }
        String estado = getDepEstado();
        if (!"ACT".equals(estado) && !"INA".equals(estado)) {
            throw new IllegalArgumentException("El estado del departamento debe ser 'ACT' o 'INA'.");
        }
    }

    public String getIdDepartamentos() {
        return limpiarTexto(idDepartamentos);
    }

    public void setIdDepartamentos(String idDepartamentos) {
        this.idDepartamentos = limpiarTexto(idDepartamentos);
    }

    public String getDepNombre() {
        return depNombre;
    }

    public void setDepNombre(String depNombre) {
        this.depNombre = depNombre != null ? depNombre.trim() : null;
    }

    public String getDepCentroCostos() {
        return depCentroCostos;
    }

    public void setDepCentroCostos(String depCentroCostos) {
        this.depCentroCostos = normalizarOpcional(depCentroCostos);
    }

    public String getIdEmpleadoResponsable() {
        return normalizarOpcional(idEmpleadoResponsable);
    }

    public void setIdEmpleadoResponsable(String idEmpleadoResponsable) {
        this.idEmpleadoResponsable = normalizarOpcional(idEmpleadoResponsable);
    }

    public String getNombreResponsable() {
        return nombreResponsable;
    }

    public void setNombreResponsable(String nombreResponsable) {
        this.nombreResponsable = nombreResponsable;
    }

    public String getDepTelefono() {
        return limpiarTexto(depTelefono);
    }

    public void setDepTelefono(String depTelefono) {
        this.depTelefono = limpiarTexto(depTelefono);
    }

    public String getDepMail() {
        return depMail;
    }

    public void setDepMail(String depMail) {
        this.depMail = depMail != null ? depMail.trim() : null;
    }

    public String getDepEstado() {
        return limpiarTexto(depEstado);
    }

    public void setDepEstado(String depEstado) {
        this.depEstado = limpiarTexto(depEstado);
    }

    public boolean estaActivo() {
        return "ACT".equalsIgnoreCase(getDepEstado());
    }

    @Override
    public String toString() {
        return depNombre != null ? depNombre : "";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Departamento otro)) {
            return false;
        }
        return Objects.equals(getIdDepartamentos(), otro.getIdDepartamentos());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getIdDepartamentos());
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
