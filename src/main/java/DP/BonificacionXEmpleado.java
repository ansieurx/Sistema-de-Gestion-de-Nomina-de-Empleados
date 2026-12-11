package DP;

import MD.BonificacionMD;
import MD.BonificacionXEmpleadoMD;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class BonificacionXEmpleado {

    private String idPago;
    private String idEmpleado;
    private String idBonificacion;
    private BigDecimal beCantidad = BigDecimal.ONE;
    private BigDecimal beValor;
    private String beEstado = "APL";
    private String bonDescripcion;

    public boolean registrarDP(Connection conn) throws SQLException {
        String codigoPago = getIdPago();
        String codigoEmpleado = getIdEmpleado();
        return EmpleadoXPago.registrarCambioDeAjuste(conn, codigoPago, codigoEmpleado, () -> {
            EmpleadoXPago.validarConceptoActivo(BonificacionMD.existeActivo(conn, getIdBonificacion()));
            EmpleadoXPago.validarValorAjuste(getBeValor());
            return BonificacionXEmpleadoMD.insertar(conn, this);
        });
    }

    public static boolean eliminarDP(Connection conn, String idBonificacion, String idPago, String idEmpleado)
            throws SQLException {
        String codigoConcepto = EmpleadoXPago.limpiarTexto(idBonificacion);
        String codigoPago = EmpleadoXPago.limpiarTexto(idPago);
        String codigoEmpleado = EmpleadoXPago.limpiarTexto(idEmpleado);
        return EmpleadoXPago.registrarCambioDeAjuste(conn, codigoPago, codigoEmpleado,
                () -> BonificacionXEmpleadoMD.eliminar(conn, codigoConcepto, codigoPago, codigoEmpleado));
    }

    public static List<BonificacionXEmpleado> consultarPorEmpleadoYPagoDP(Connection conn, String idPago,
                                                                       String idEmpleado) throws SQLException {
        String codigoPago = EmpleadoXPago.limpiarTexto(idPago);
        String codigoEmpleado = EmpleadoXPago.limpiarTexto(idEmpleado);
        EmpleadoXPago.validarReferenciaAjuste(conn, codigoPago, codigoEmpleado);
        return BonificacionXEmpleadoMD.consultarPorEmpleadoYPago(conn, codigoPago, codigoEmpleado);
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

    public String getIdBonificacion() {
        return EmpleadoXPago.limpiarTexto(idBonificacion);
    }

    public void setIdBonificacion(String idBonificacion) {
        this.idBonificacion = idBonificacion;
    }

    public BigDecimal getBeCantidad() {
        return beCantidad;
    }

    public void setBeCantidad(BigDecimal beCantidad) {
        this.beCantidad = beCantidad;
    }

    public BigDecimal getBeValor() {
        return beValor;
    }

    public void setBeValor(BigDecimal beValor) {
        this.beValor = beValor;
    }

    public String getBeEstado() {
        return EmpleadoXPago.limpiarTexto(beEstado);
    }

    public void setBeEstado(String beEstado) {
        this.beEstado = beEstado;
    }

    public String getBonDescripcion() {
        return EmpleadoXPago.limpiarTexto(bonDescripcion);
    }

    public void setBonDescripcion(String bonDescripcion) {
        this.bonDescripcion = bonDescripcion;
    }
}
