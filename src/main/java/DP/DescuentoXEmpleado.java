package DP;

import MD.DescuentoMD;
import MD.DescuentoXEmpleadoMD;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class DescuentoXEmpleado {

    private String idPago;
    private String idEmpleado;
    private String idDescuento;
    private BigDecimal deCantidad = BigDecimal.ONE;
    private BigDecimal deValor;
    private String deEstado = "APL";
    private String desDescripcion;

    public boolean registrarDP(Connection conn) throws SQLException {
        String codigoPago = getIdPago();
        String codigoEmpleado = getIdEmpleado();
        return EmpleadoXPago.registrarCambioDeAjuste(conn, codigoPago, codigoEmpleado, () -> {
            EmpleadoXPago.validarConceptoActivo(DescuentoMD.existeActivo(conn, getIdDescuento()));
            EmpleadoXPago.validarValorAjuste(getDeValor());
            return DescuentoXEmpleadoMD.insertar(conn, this);
        });
    }

    public static boolean eliminarDP(Connection conn, String idDescuento, String idPago, String idEmpleado)
            throws SQLException {
        String codigoConcepto = EmpleadoXPago.limpiarTexto(idDescuento);
        String codigoPago = EmpleadoXPago.limpiarTexto(idPago);
        String codigoEmpleado = EmpleadoXPago.limpiarTexto(idEmpleado);
        return EmpleadoXPago.registrarCambioDeAjuste(conn, codigoPago, codigoEmpleado,
                () -> DescuentoXEmpleadoMD.eliminar(conn, codigoConcepto, codigoPago, codigoEmpleado));
    }

    public static List<DescuentoXEmpleado> consultarPorEmpleadoYPagoDP(Connection conn, String idPago,
                                                                       String idEmpleado) throws SQLException {
        String codigoPago = EmpleadoXPago.limpiarTexto(idPago);
        String codigoEmpleado = EmpleadoXPago.limpiarTexto(idEmpleado);
        EmpleadoXPago.validarReferenciaAjuste(conn, codigoPago, codigoEmpleado);
        return DescuentoXEmpleadoMD.consultarPorEmpleadoYPago(conn, codigoPago, codigoEmpleado);
    }

    public String getIdPago() {
        return EmpleadoXPago.limpiarTexto(idPago);
    }

    public void setIdPago(String idPago) {
        this.idPago = idPago;
    }

    public String getIdEmpleado() {
        return EmpleadoXPago.limpiarTexto(idEmpleado);
    }

    public void setIdEmpleado(String idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getIdDescuento() {
        return EmpleadoXPago.limpiarTexto(idDescuento);
    }

    public void setIdDescuento(String idDescuento) {
        this.idDescuento = idDescuento;
    }

    public BigDecimal getDeCantidad() {
        return deCantidad;
    }

    public void setDeCantidad(BigDecimal deCantidad) {
        this.deCantidad = deCantidad;
    }

    public BigDecimal getDeValor() {
        return deValor;
    }

    public void setDeValor(BigDecimal deValor) {
        this.deValor = deValor;
    }

    public String getDeEstado() {
        return EmpleadoXPago.limpiarTexto(deEstado);
    }

    public void setDeEstado(String deEstado) {
        this.deEstado = deEstado;
    }

    public String getDesDescripcion() {
        return EmpleadoXPago.limpiarTexto(desDescripcion);
    }

    public void setDesDescripcion(String desDescripcion) {
        this.desDescripcion = desDescripcion;
    }
}
