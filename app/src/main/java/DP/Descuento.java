package DP;

import MD.DescuentoMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/** Entidad de negocio para los conceptos de descuento. */
public class Descuento {

    private String idDescuento;
    private String desDescripcion;
    private double desValor;
    private String desEstado;

    public Descuento() {
        this.desEstado = "ACT";
    }

    public Descuento(String idDescuento, String desDescripcion, double desValor, String desEstado) {
        setIdDescuento(idDescuento);
        setDesDescripcion(desDescripcion);
        setDesValor(desValor);
        setDesEstado(desEstado);
    }

    public boolean registrarDP(Connection conn) throws SQLException {
        this.desEstado = "ACT";
        if (esVacio(this.idDescuento)) {
            setIdDescuento(DescuentoMD.generarSiguienteCodigo(conn));
        }
        validarDatos();
        if (DescuentoMD.existeCodigo(conn, this.idDescuento)) {
            throw new IllegalArgumentException("El código de descuento ya existe en el catálogo.");
        }
        return DescuentoMD.insertar(conn, this);
    }

    public boolean actualizarDP(Connection conn) throws SQLException {
        validarDatos();
        return DescuentoMD.actualizar(conn, this);
    }

    public boolean cambiarEstadoDP(Connection conn, String nuevoEstado) throws SQLException {
        setDesEstado(nuevoEstado);
        validarCodigoYEstado();
        return DescuentoMD.cambiarEstado(conn, getIdDescuento(), getDesEstado());
    }

    public static List<Descuento> consultarTodosDP(Connection conn) throws SQLException {
        return DescuentoMD.consultarTodos(conn);
    }

    public static List<Descuento> consultarActivosDP(Connection conn) throws SQLException {
        return DescuentoMD.consultarActivos(conn);
    }

    public static String generarSiguienteCodigoDP(Connection conn) throws SQLException {
        return DescuentoMD.generarSiguienteCodigo(conn);
    }

    public void validarDatos() {
        validarCodigoYEstado();
        if (esVacio(this.desDescripcion)) {
            throw new IllegalArgumentException("La descripción del concepto de descuento es obligatoria.");
        }
        if (Double.isNaN(this.desValor) || Double.isInfinite(this.desValor) || this.desValor < 0) {
            throw new IllegalArgumentException("El valor del concepto de descuento debe ser mayor o igual a 0.");
        }
    }

    private void validarCodigoYEstado() {
        if (esVacio(this.idDescuento)) {
            throw new IllegalArgumentException("El código del concepto de descuento es obligatorio.");
        }
        if (this.idDescuento.length() > 7) {
            throw new IllegalArgumentException("El código del concepto de descuento no puede superar los 7 caracteres.");
        }
        String estado = getDesEstado();
        if (!"ACT".equals(estado) && !"INA".equals(estado)) {
            throw new IllegalArgumentException("El estado del concepto de descuento debe ser 'ACT' o 'INA'.");
        }
    }

    public String getIdDescuento() {
        return limpiarTexto(idDescuento);
    }

    public void setIdDescuento(String idDescuento) {
        this.idDescuento = limpiarTexto(idDescuento);
    }

    public String getDesDescripcion() {
        return limpiarTexto(desDescripcion);
    }

    public void setDesDescripcion(String desDescripcion) {
        this.desDescripcion = limpiarTexto(desDescripcion);
    }

    public double getDesValor() {
        return desValor;
    }

    public void setDesValor(double desValor) {
        this.desValor = desValor;
    }

    public String getDesEstado() {
        return limpiarTexto(desEstado);
    }

    public void setDesEstado(String desEstado) {
        this.desEstado = limpiarTexto(desEstado);
    }

    public boolean estaActivo() {
        return "ACT".equalsIgnoreCase(getDesEstado());
    }

    @Override
    public String toString() {
        return desDescripcion != null ? desDescripcion : "";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Descuento otro)) {
            return false;
        }
        return Objects.equals(getIdDescuento(), otro.getIdDescuento());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getIdDescuento());
    }

    private String limpiarTexto(String valor) {
        return valor != null ? valor.trim() : null;
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
