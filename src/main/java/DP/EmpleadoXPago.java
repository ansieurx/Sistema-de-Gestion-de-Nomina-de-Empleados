package DP;

import MD.EmpleadoXPagoMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Entidad de negocio para el detalle de rol de pagos por colaborador (EMPLEADOXPAGOS). */
public class EmpleadoXPago {

    private static final List<String> ESTADOS_VALIDOS = Arrays.asList(
            "PEND", "APR", "PAG", "ANU"
    );

    private String idPago;
    private String idEmpleado;
    private double epSueldo;
    private double epBonificaciones;
    private double epDescuentos;
    private double epValorNeto;
    private String epEstado;

    private String cedulaEmpleado;
    private String nombreCompletoEmpleado;

    public EmpleadoXPago() {
        this.epEstado = "PEND";
    }

    public EmpleadoXPago(String idPago, String idEmpleado, double epSueldo,
                         double epBonificaciones, double epDescuentos, String epEstado) {
        setIdPago(idPago);
        setIdEmpleado(idEmpleado);
        setEpSueldo(epSueldo);
        setEpBonificaciones(epBonificaciones);
        setEpDescuentos(epDescuentos);
        setEpEstado(epEstado);
        recalcularNeto();
    }

    public static List<EmpleadoXPago> consultarPorPagoDP(Connection conn, String idPago) throws SQLException {
        if (conn == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no está disponible.");
        }
        String codigoPago = limpiarTexto(idPago);
        if (codigoPago.isEmpty()) {
            throw new IllegalArgumentException("El código del rol de pagos es obligatorio.");
        }
        return EmpleadoXPagoMD.consultarPorPago(conn, codigoPago);
    }

    /** Recalcula el valor neto a depositar: (sueldo base + bonificaciones) - descuentos. */
    public final void recalcularNeto() {
        double totalIngresos = getTotalIngresos();
        this.epValorNeto = redondearDosDecimales(totalIngresos - this.epDescuentos);
    }

    public double getTotalIngresos() {
        return redondearDosDecimales(this.epSueldo + this.epBonificaciones);
    }

    /** Indica si el total de descuentos supera al total de ingresos (neto negativo). */
    public boolean esDescuentoMayorAIngresos() {
        return this.epValorNeto < 0;
    }

    public void validarDatos() {
        if (limpiarTexto(idPago).isEmpty() || idPago.length() > 7) {
            throw new IllegalArgumentException("El código del rol de pagos es obligatorio.");
        }
        if (limpiarTexto(idEmpleado).isEmpty() || idEmpleado.length() > 7) {
            throw new IllegalArgumentException("El código del colaborador es obligatorio.");
        }
        if (!esNumeroValido(epSueldo) || epSueldo < 0) {
            throw new IllegalArgumentException("El sueldo base debe ser mayor o igual a 0.");
        }
        if (!esNumeroValido(epBonificaciones) || epBonificaciones < 0) {
            throw new IllegalArgumentException("El total de bonificaciones debe ser mayor o igual a 0.");
        }
        if (!esNumeroValido(epDescuentos) || epDescuentos < 0) {
            throw new IllegalArgumentException("El total de descuentos debe ser mayor o igual a 0.");
        }
        if (!ESTADOS_VALIDOS.contains(getEpEstado())) {
            throw new IllegalArgumentException("El estado del detalle de pago no es válido.");
        }
    }

    private static boolean esNumeroValido(double valor) {
        return !Double.isNaN(valor) && !Double.isInfinite(valor);
    }

    private static double redondearDosDecimales(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private static String limpiarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }

    public String getIdPago() {
        return limpiarTexto(idPago);
    }

    public void setIdPago(String idPago) {
        this.idPago = limpiarTexto(idPago);
    }

    public String getIdEmpleado() {
        return limpiarTexto(idEmpleado);
    }

    public void setIdEmpleado(String idEmpleado) {
        this.idEmpleado = limpiarTexto(idEmpleado);
    }

    public double getEpSueldo() {
        return epSueldo;
    }

    public void setEpSueldo(double epSueldo) {
        this.epSueldo = epSueldo;
    }

    public double getEpBonificaciones() {
        return epBonificaciones;
    }

    public void setEpBonificaciones(double epBonificaciones) {
        this.epBonificaciones = epBonificaciones;
    }

    public double getEpDescuentos() {
        return epDescuentos;
    }

    public void setEpDescuentos(double epDescuentos) {
        this.epDescuentos = epDescuentos;
    }

    public double getEpValorNeto() {
        return epValorNeto;
    }

    public void setEpValorNeto(double epValorNeto) {
        this.epValorNeto = epValorNeto;
    }

    public String getEpEstado() {
        return limpiarTexto(epEstado).toUpperCase(Locale.ROOT);
    }

    public void setEpEstado(String epEstado) {
        String limpio = limpiarTexto(epEstado).toUpperCase(Locale.ROOT);
        this.epEstado = limpio.isEmpty() ? "PEND" : limpio;
    }

    public String getCedulaEmpleado() {
        return limpiarTexto(cedulaEmpleado);
    }

    public void setCedulaEmpleado(String cedulaEmpleado) {
        this.cedulaEmpleado = limpiarTexto(cedulaEmpleado);
    }

    public String getNombreCompletoEmpleado() {
        return limpiarTexto(nombreCompletoEmpleado);
    }

    public void setNombreCompletoEmpleado(String nombreCompletoEmpleado) {
        this.nombreCompletoEmpleado = limpiarTexto(nombreCompletoEmpleado);
    }
}
