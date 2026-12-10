package DP;

import MD.EmpleadoXPagoMD;
import MD.PagoMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Entidad de negocio para la cabecera del rol de pagos mensual (PAGOS). */
public class Pago {

    private static final List<String> MESES_VALIDOS = Arrays.asList(
            "ENERO", "FEBRERO", "MARZO", "ABRIL", "MAYO", "JUNIO",
            "JULIO", "AGOSTO", "SEPTIEMBRE", "OCTUBRE", "NOVIEMBRE", "DICIEMBRE"
    );

    private static final List<String> ESTADOS_VALIDOS = Arrays.asList(
            "ABI", "APR", "PAG", "CER", "ANU"
    );

    private String idPago;
    private String paDescripcion;
    private int paAnio;
    private String paMes;
    private LocalDate paFechaInicio;
    private LocalDate paFechaFin;
    private String paEstado;

    private int cantidadEmpleados;
    private double totalSueldos;
    private double totalBonificaciones;
    private double totalDescuentos;
    private double totalNeto;

    public Pago() {
        this.paEstado = "ABI";
    }

    public Pago(String idPago, String paDescripcion, int paAnio, String paMes,
                LocalDate paFechaInicio, LocalDate paFechaFin, String paEstado) {
        setIdPago(idPago);
        setPaDescripcion(paDescripcion);
        setPaAnio(paAnio);
        setPaMes(paMes);
        setPaFechaInicio(paFechaInicio);
        setPaFechaFin(paFechaFin);
        setPaEstado(paEstado);
    }

    /** Genera el rol de pagos mensual en estado abierto ('ABI') para todos los colaboradores activos. */
    public static Pago generarRolMensualDP(Connection conn, int anio, int mes) throws SQLException {
        validarConexion(conn);
        validarAnioYMes(anio, mes);

        if (PagoMD.existePeriodoActivo(conn, anio, mes)) {
            throw new IllegalArgumentException("Ya existe un rol de pagos generado para el periodo seleccionado.");
        }

        List<Empleado> activos = Empleado.consultarActivosDP(conn);
        if (activos == null || activos.isEmpty()) {
            throw new IllegalArgumentException("No existen colaboradores activos para generar el rol de pagos.");
        }

        String nombreMes = obtenerNombreMes(mes);
        YearMonth periodo = YearMonth.of(anio, mes);
        Pago nuevoPago = new Pago();
        nuevoPago.setIdPago(PagoMD.generarSiguienteCodigo(conn));
        nuevoPago.setPaDescripcion("Rol de pagos - " + nombreMes + " " + anio);
        nuevoPago.setPaAnio(anio);
        nuevoPago.setPaMes(nombreMes);
        nuevoPago.setPaFechaInicio(periodo.atDay(1));
        nuevoPago.setPaFechaFin(periodo.atEndOfMonth());
        nuevoPago.setPaEstado("ABI");
        nuevoPago.validarDatos();

        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            PagoMD.insertar(conn, nuevoPago);

            for (Empleado emp : activos) {
                if (!emp.estaActivo()) {
                    continue;
                }
                EmpleadoXPago detalle = crearDetalleInicial(nuevoPago.getIdPago(), emp);
                EmpleadoXPagoMD.insertar(conn, detalle);
            }

            PagoMD.actualizarTotales(conn, nuevoPago.getIdPago());
            conn.commit();
            return PagoMD.consultarPorId(conn, nuevoPago.getIdPago());
        } catch (SQLException | RuntimeException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
    }

    /** Agrega un colaborador activo específico a un rol de pagos en estado abierto ('ABI'). */
    public static boolean generarRolIndividualDP(Connection conn, String idPago, String idEmpleado)
            throws SQLException {
        validarConexion(conn);
        String codigoPago = limpiarTexto(idPago);
        String codigoEmp = limpiarTexto(idEmpleado);

        if (codigoPago.isEmpty() || codigoEmp.isEmpty()) {
            throw new IllegalArgumentException("El código del rol de pagos y del empleado son obligatorios.");
        }

        Pago pago = PagoMD.consultarPorId(conn, codigoPago);
        if (pago == null) {
            throw new IllegalArgumentException("El rol de pagos seleccionado no existe.");
        }
        if (!"ABI".equals(pago.getPaEstado())) {
            throw new IllegalArgumentException("Solo se pueden agregar colaboradores a un rol de pagos en estado abierto (ABI).");
        }

        Empleado empleadoActivo = buscarEmpleadoActivo(conn, codigoEmp);
        if (empleadoActivo == null) {
            throw new IllegalArgumentException("El colaborador no existe o se encuentra inactivo (INA).");
        }

        if (EmpleadoXPagoMD.existeEmpleadoEnPago(conn, codigoPago, codigoEmp)) {
            throw new IllegalArgumentException("El colaborador ya se encuentra registrado en este rol de pagos.");
        }

        EmpleadoXPago detalle = crearDetalleInicial(codigoPago, empleadoActivo);

        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            boolean insertado = EmpleadoXPagoMD.insertar(conn, detalle);
            PagoMD.actualizarTotales(conn, codigoPago);
            conn.commit();
            return insertado;
        } catch (SQLException | RuntimeException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
    }

    public static List<Pago> consultarTodosDP(Connection conn) throws SQLException {
        validarConexion(conn);
        return PagoMD.consultarTodos(conn);
    }

    public static String obtenerNombreMes(int mes) {
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("El mes debe estar comprendido entre 1 y 12.");
        }
        return MESES_VALIDOS.get(mes - 1);
    }

    public void validarDatos() {
        if (limpiarTexto(idPago).isEmpty() || idPago.length() > 7) {
            throw new IllegalArgumentException("El código del rol de pagos es obligatorio y no debe superar 7 caracteres.");
        }
        if (limpiarTexto(paDescripcion).isEmpty()) {
            throw new IllegalArgumentException("La descripción del rol de pagos es obligatoria.");
        }
        if (paAnio < 2000 || paAnio > 2100) {
            throw new IllegalArgumentException("El año del rol de pagos debe estar entre 2000 y 2100.");
        }
        if (!MESES_VALIDOS.contains(getPaMes().toUpperCase(Locale.ROOT))) {
            throw new IllegalArgumentException("El mes del rol de pagos no es válido.");
        }
        if (paFechaInicio == null || paFechaFin == null || paFechaFin.isBefore(paFechaInicio)) {
            throw new IllegalArgumentException("El rango de fechas del rol de pagos no es válido.");
        }
        if (!ESTADOS_VALIDOS.contains(getPaEstado())) {
            throw new IllegalArgumentException("El estado del rol de pagos no es válido.");
        }
    }

    private static EmpleadoXPago crearDetalleInicial(String idPago, Empleado emp) {
        EmpleadoXPago detalle = new EmpleadoXPago();
        detalle.setIdPago(idPago);
        detalle.setIdEmpleado(emp.getIdEmpleado());
        detalle.setEpSueldo(emp.getEmpSueldoBase());
        detalle.setEpBonificaciones(0.0);
        detalle.setEpDescuentos(0.0);
        detalle.setEpEstado("PEND");
        detalle.recalcularNeto();
        detalle.validarDatos();
        return detalle;
    }

    private static Empleado buscarEmpleadoActivo(Connection conn, String idEmpleado) throws SQLException {
        List<Empleado> activos = Empleado.consultarActivosDP(conn);
        for (Empleado emp : activos) {
            if (idEmpleado.equalsIgnoreCase(emp.getIdEmpleado()) && emp.estaActivo()) {
                return emp;
            }
        }
        return null;
    }

    private static void validarAnioYMes(int anio, int mes) {
        if (anio < 2000 || anio > 2100) {
            throw new IllegalArgumentException("El año debe estar comprendido entre 2000 y 2100.");
        }
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("El mes debe estar comprendido entre 1 y 12.");
        }
    }

    private static void validarConexion(Connection conn) {
        if (conn == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no está disponible.");
        }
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

    public String getPaDescripcion() {
        return limpiarTexto(paDescripcion);
    }

    public void setPaDescripcion(String paDescripcion) {
        this.paDescripcion = limpiarTexto(paDescripcion);
    }

    public int getPaAnio() {
        return paAnio;
    }

    public void setPaAnio(int paAnio) {
        this.paAnio = paAnio;
    }

    public String getPaMes() {
        return limpiarTexto(paMes).toUpperCase(Locale.ROOT);
    }

    public void setPaMes(String paMes) {
        this.paMes = limpiarTexto(paMes).toUpperCase(Locale.ROOT);
    }

    public LocalDate getPaFechaInicio() {
        return paFechaInicio;
    }

    public void setPaFechaInicio(LocalDate paFechaInicio) {
        this.paFechaInicio = paFechaInicio;
    }

    public LocalDate getPaFechaFin() {
        return paFechaFin;
    }

    public void setPaFechaFin(LocalDate paFechaFin) {
        this.paFechaFin = paFechaFin;
    }

    public String getPaEstado() {
        return limpiarTexto(paEstado).toUpperCase(Locale.ROOT);
    }

    public void setPaEstado(String paEstado) {
        String limpio = limpiarTexto(paEstado).toUpperCase(Locale.ROOT);
        this.paEstado = limpio.isEmpty() ? "ABI" : limpio;
    }

    public int getCantidadEmpleados() {
        return cantidadEmpleados;
    }

    public void setCantidadEmpleados(int cantidadEmpleados) {
        this.cantidadEmpleados = cantidadEmpleados;
    }

    public double getTotalSueldos() {
        return totalSueldos;
    }

    public void setTotalSueldos(double totalSueldos) {
        this.totalSueldos = totalSueldos;
    }

    public double getTotalBonificaciones() {
        return totalBonificaciones;
    }

    public void setTotalBonificaciones(double totalBonificaciones) {
        this.totalBonificaciones = totalBonificaciones;
    }

    public double getTotalDescuentos() {
        return totalDescuentos;
    }

    public void setTotalDescuentos(double totalDescuentos) {
        this.totalDescuentos = totalDescuentos;
    }

    public double getTotalNeto() {
        return totalNeto;
    }

    public void setTotalNeto(double totalNeto) {
        this.totalNeto = totalNeto;
    }
}
