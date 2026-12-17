package DP;

import MD.CargoMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class Cargo {

    private String idRol;
    private String rolDescripcion;
    private String rolEstado;

    public Cargo() {
        this.rolEstado = "ACT";
    }

    public Cargo(String idRol, String rolDescripcion, String rolEstado) {
        setIdRol(idRol);
        setRolDescripcion(rolDescripcion);
        setRolEstado(rolEstado);
    }

    public boolean registrarDP(Connection conexion) throws SQLException {
        if (esVacio(this.idRol)) {
            setIdRol(CargoMD.generarSiguienteCodigo(conexion));
        }
        validarDatos();
        return CargoMD.insertar(conexion, this);
    }

    public boolean actualizarDP(Connection conexion) throws SQLException {
        validarDatos();
        return CargoMD.actualizar(conexion, this);
    }

    public boolean cambiarEstadoDP(Connection conexion) throws SQLException {
        validarCodigoYEstado();
        return CargoMD.cambiarEstado(conexion, getIdRol(), getRolEstado());
    }

    public boolean cambiarEstadoDP(Connection conexion, String nuevoEstado) throws SQLException {
        setRolEstado(nuevoEstado);
        return cambiarEstadoDP(conexion);
    }

    public boolean eliminarDP(Connection conexion) throws SQLException {
        if (esVacio(this.idRol)) {
            throw new IllegalArgumentException("El código del cargo es obligatorio.");
        }
        return CargoMD.eliminar(conexion, getIdRol());
    }

    public static List<Cargo> consultarTodosDP(Connection conexion) throws SQLException {
        return CargoMD.consultarTodos(conexion);
    }

    public static String generarSiguienteCodigoDP(Connection conexion) throws SQLException {
        return CargoMD.generarSiguienteCodigo(conexion);
    }

    public void validarDatos() {
        validarCodigoYEstado();
        if (esVacio(this.rolDescripcion)) {
            throw new IllegalArgumentException("La descripción del cargo es obligatoria.");
        }
    }

    private void validarCodigoYEstado() {
        if (esVacio(this.idRol)) {
            throw new IllegalArgumentException("El código del cargo es obligatorio.");
        }
        String estado = getRolEstado();
        if (!"ACT".equals(estado) && !"INA".equals(estado)) {
            throw new IllegalArgumentException("El estado del cargo debe ser 'ACT' o 'INA'.");
        }
    }

    public String getIdRol() {
        return limpiarTexto(idRol);
    }

    public void setIdRol(String idRol) {
        this.idRol = limpiarTexto(idRol);
    }

    public String getRolDescripcion() {
        return rolDescripcion;
    }

    public void setRolDescripcion(String rolDescripcion) {
        this.rolDescripcion = rolDescripcion != null ? rolDescripcion.trim() : null;
    }

    public String getRolEstado() {
        return limpiarTexto(rolEstado);
    }

    public void setRolEstado(String rolEstado) {
        this.rolEstado = limpiarTexto(rolEstado);
    }

    public boolean estaActivo() {
        return "ACT".equalsIgnoreCase(getRolEstado());
    }

    @Override
    public String toString() {
        return rolDescripcion != null ? rolDescripcion : "";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Cargo otro)) {
            return false;
        }
        return Objects.equals(getIdRol(), otro.getIdRol());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getIdRol());
    }

    private String limpiarTexto(String valor) {
        return valor != null ? valor.trim() : null;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
