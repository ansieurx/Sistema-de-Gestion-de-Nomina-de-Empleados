package DP;

import MD.BonificacionMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/** Entidad de negocio para los conceptos de ingreso (bonificaciones). */
public class Bonificacion {

    private String idBonificacion;
    private String bonDescripcion;
    private double bonValor;
    private String bonEstado;

    public Bonificacion() {
        this.bonEstado = "ACT";
    }

    public Bonificacion(String idBonificacion, String bonDescripcion, double bonValor, String bonEstado) {
        setIdBonificacion(idBonificacion);
        setBonDescripcion(bonDescripcion);
        setBonValor(bonValor);
        setBonEstado(bonEstado);
    }

    public boolean registrarDP(Connection conn) throws SQLException {
        this.bonEstado = "ACT";
        if (esVacio(this.idBonificacion)) {
            setIdBonificacion(BonificacionMD.generarSiguienteCodigo(conn));
        }
        validarDatos();
        if (BonificacionMD.existeCodigo(conn, this.idBonificacion)) {
            throw new IllegalArgumentException("El código de ingreso ya existe en el catálogo.");
        }
        return BonificacionMD.insertar(conn, this);
    }

    public boolean actualizarDP(Connection conn) throws SQLException {
        validarDatos();
        return BonificacionMD.actualizar(conn, this);
    }

    public boolean cambiarEstadoDP(Connection conn, String nuevoEstado) throws SQLException {
        setBonEstado(nuevoEstado);
        validarCodigoYEstado();
        return BonificacionMD.cambiarEstado(conn, getIdBonificacion(), getBonEstado());
    }

    public static List<Bonificacion> consultarTodosDP(Connection conn) throws SQLException {
        return BonificacionMD.consultarTodos(conn);
    }

    public static List<Bonificacion> consultarActivosDP(Connection conn) throws SQLException {
        return BonificacionMD.consultarActivos(conn);
    }

    public static String generarSiguienteCodigoDP(Connection conn) throws SQLException {
        return BonificacionMD.generarSiguienteCodigo(conn);
    }

    public void validarDatos() {
        validarCodigoYEstado();
        if (esVacio(this.bonDescripcion)) {
            throw new IllegalArgumentException("La descripción del concepto de ingreso es obligatoria.");
        }
        if (Double.isNaN(this.bonValor) || Double.isInfinite(this.bonValor) || this.bonValor < 0) {
            throw new IllegalArgumentException("El valor del concepto de ingreso debe ser mayor o igual a 0.");
        }
    }

    private void validarCodigoYEstado() {
        if (esVacio(this.idBonificacion)) {
            throw new IllegalArgumentException("El código del concepto de ingreso es obligatorio.");
        }
        if (this.idBonificacion.length() > 7) {
            throw new IllegalArgumentException("El código del concepto de ingreso no puede superar los 7 caracteres.");
        }
        String estado = getBonEstado();
        if (!"ACT".equals(estado) && !"INA".equals(estado)) {
            throw new IllegalArgumentException("El estado del concepto de ingreso debe ser 'ACT' o 'INA'.");
        }
    }

    public String getIdBonificacion() {
        return limpiarTexto(idBonificacion);
    }

    public void setIdBonificacion(String idBonificacion) {
        this.idBonificacion = limpiarTexto(idBonificacion);
    }

    public String getBonDescripcion() {
        return limpiarTexto(bonDescripcion);
    }

    public void setBonDescripcion(String bonDescripcion) {
        this.bonDescripcion = limpiarTexto(bonDescripcion);
    }

    public double getBonValor() {
        return bonValor;
    }

    public void setBonValor(double bonValor) {
        this.bonValor = bonValor;
    }

    public String getBonEstado() {
        return limpiarTexto(bonEstado);
    }

    public void setBonEstado(String bonEstado) {
        this.bonEstado = limpiarTexto(bonEstado);
    }

    public boolean estaActivo() {
        return "ACT".equalsIgnoreCase(getBonEstado());
    }

    @Override
    public String toString() {
        return bonDescripcion != null ? bonDescripcion : "";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Bonificacion otro)) {
            return false;
        }
        return Objects.equals(getIdBonificacion(), otro.getIdBonificacion());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getIdBonificacion());
    }

    private String limpiarTexto(String valor) {
        return valor != null ? valor.trim() : null;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
