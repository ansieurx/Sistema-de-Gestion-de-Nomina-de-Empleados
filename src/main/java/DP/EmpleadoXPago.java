package DP;

import MD.EmpleadoXPagoMD;
import MD.PagoMD;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Savepoint;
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
    private String cargoEmpleado;
    private String departamentoEmpleado;
    private String bancoEmpleado;
    private String cuentaEmpleado;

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

    public static boolean recalcularMontosDP(Connection conn, String idPago, String idEmpleado)
            throws SQLException {
        String codigoPago = limpiarTexto(idPago);
        String codigoEmpleado = limpiarTexto(idEmpleado);
        return ejecutarEnRolAbierto(conn, codigoPago, codigoEmpleado,
                () -> EmpleadoXPagoMD.recalcularMontosEmpleado(conn, codigoPago, codigoEmpleado));
    }

    @FunctionalInterface
    interface OperacionAjuste {
        boolean ejecutar() throws SQLException;
    }

    static boolean registrarCambioDeAjuste(Connection conn, String idPago, String idEmpleado,
                                           OperacionAjuste cambio) throws SQLException {
        return ejecutarEnRolAbierto(conn, idPago, idEmpleado, () -> {
            if (!cambio.ejecutar()) {
                return false;
            }
            if (!EmpleadoXPagoMD.recalcularMontosEmpleado(conn, idPago, idEmpleado)) {
                throw new SQLException("No se pudieron recalcular los montos del colaborador.");
            }
            return true;
        });
    }

    static void validarReferenciaAjuste(Connection conn, String idPago, String idEmpleado)
            throws SQLException {
        if (conn == null || conn.isClosed()) {
            throw new IllegalArgumentException("La conexión a la base de datos no está disponible.");
        }
        if (idPago.isEmpty() || idEmpleado.isEmpty()) {
            throw new IllegalArgumentException("El código del rol de pagos y del empleado son obligatorios.");
        }
    }

    static void validarConceptoActivo(boolean activo) {
        if (!activo) {
            throw new IllegalArgumentException("El concepto seleccionado no existe en el catálogo o se encuentra inactivo.");
        }
    }

    static void validarValorAjuste(BigDecimal valor) {
        if (valor == null || valor.setScale(2, RoundingMode.HALF_UP).signum() <= 0) {
            throw new IllegalArgumentException("El valor del ajuste debe ser mayor a cero.");
        }
    }

    private static boolean ejecutarEnRolAbierto(Connection conn, String idPago, String idEmpleado,
                                                OperacionAjuste operacion) throws SQLException {
        validarReferenciaAjuste(conn, idPago, idEmpleado);
        boolean transaccionPropia = conn.getAutoCommit();
        Savepoint puntoDeRetorno = null;
        if (transaccionPropia) {
            conn.setAutoCommit(false);
        } else {
            puntoDeRetorno = conn.setSavepoint();
        }

        try {
            validarYBloquearDetalle(conn, idPago, idEmpleado);
            boolean resultado = operacion.ejecutar();
            if (transaccionPropia) {
                conn.commit();
            } else {
                conn.releaseSavepoint(puntoDeRetorno);
            }
            return resultado;
        } catch (SQLException | RuntimeException error) {
            try {
                if (transaccionPropia) {
                    conn.rollback();
                } else {
                    conn.rollback(puntoDeRetorno);
                    conn.releaseSavepoint(puntoDeRetorno);
                }
            } catch (SQLException errorRollback) {
                // Restaurar el autocommit tras un rollback fallido podría confirmar cambios parciales.
                transaccionPropia = false;
                error.addSuppressed(errorRollback);
            }
            throw error;
        } finally {
            if (transaccionPropia) {
                conn.setAutoCommit(true);
            }
        }
    }

    private static void validarYBloquearDetalle(Connection conn, String idPago, String idEmpleado)
            throws SQLException {
        if (!PagoMD.bloquearParaAjustes(conn, idPago)) {
            throw new IllegalArgumentException("El rol de pagos seleccionado no existe.");
        }
        Pago pago = PagoMD.consultarPorId(conn, idPago);
        if (pago.isPaCerrado() || "CER".equals(pago.getPaEstado().trim())) {
            throw new IllegalArgumentException(
                    "El periodo del rol de pagos se encuentra cerrado y no permite modificaciones.");
        }
        if (!"ABI".equals(pago.getPaEstado().trim())) {
            throw new IllegalArgumentException(
                    "No se pueden registrar ni modificar ajustes en un rol de pagos que no esté abierto (ABI).");
        }
        if (!EmpleadoXPagoMD.existeEmpleadoEnPago(conn, idPago, idEmpleado)
                || !EmpleadoXPagoMD.bloquearEmpleadoEnPago(conn, idPago, idEmpleado)) {
            throw new IllegalArgumentException("El colaborador no está registrado en este rol de pagos.");
        }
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

    static String limpiarTexto(String texto) {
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

    public String getCargoEmpleado() {
        return limpiarTexto(cargoEmpleado);
    }

    public void setCargoEmpleado(String cargoEmpleado) {
        this.cargoEmpleado = limpiarTexto(cargoEmpleado);
    }

    public String getDepartamentoEmpleado() {
        return limpiarTexto(departamentoEmpleado);
    }

    public void setDepartamentoEmpleado(String departamentoEmpleado) {
        this.departamentoEmpleado = limpiarTexto(departamentoEmpleado);
    }

    public String getBancoEmpleado() {
        return limpiarTexto(bancoEmpleado);
    }

    public void setBancoEmpleado(String bancoEmpleado) {
        this.bancoEmpleado = limpiarTexto(bancoEmpleado);
    }

    public String getCuentaEmpleado() {
        return limpiarTexto(cuentaEmpleado);
    }

    public void setCuentaEmpleado(String cuentaEmpleado) {
        this.cuentaEmpleado = limpiarTexto(cuentaEmpleado);
    }
}
