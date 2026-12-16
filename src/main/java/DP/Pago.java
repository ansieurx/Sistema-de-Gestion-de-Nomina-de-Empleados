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
    private String paUsuarioAprobacion;
    private LocalDate paFechaAprobacion;
    private String paMotivoReversion;
    private LocalDate paFechaPago;
    private String paCuentaDestino;
    private boolean paCerrado;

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

        if (PagoMD.existePeriodoCerrado(conn, anio, mes)) {
            throw new IllegalArgumentException("El periodo seleccionado ya se encuentra cerrado y no permite cambios.");
        }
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
        if (pago.isPaCerrado() || "CER".equals(pago.getPaEstado())) {
            throw new IllegalArgumentException("El periodo del rol de pagos se encuentra cerrado y no permite modificaciones.");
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

    /** Aprueba un rol de pagos en estado 'ABI' registrando usuario y fecha de aprobación (HU-11). */
    public static Pago aprobarRolDP(Connection conn, String idPago, String usuarioAprobacion) throws SQLException {
        String usuario = limpiarTexto(usuarioAprobacion);
        if (usuario.isEmpty()) {
            throw new IllegalArgumentException("El usuario que aprueba el rol es obligatorio.");
        }
        return ejecutarCambioEstado(conn, idPago, pago -> {
            if (!"ABI".equals(pago.getPaEstado())) {
                throw new IllegalArgumentException("Solo se pueden aprobar roles en estado abierto (ABI).");
            }
            PagoMD.aprobar(conn, pago, usuario, LocalDate.now());
            EmpleadoXPagoMD.actualizarEstadoPorPago(conn, pago.getIdPago(), "APR");
        });
    }

    /** Revierte un rol aprobado ('APR') sin pago registrado a estado 'ABI' indicando un motivo (HU-11). */
    public static Pago revertirRolDP(Connection conn, String idPago, String motivoReversion) throws SQLException {
        String motivo = limpiarTexto(motivoReversion);
        if (motivo.isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el motivo de reversión.");
        }
        if (motivo.length() > 110) {
            motivo = motivo.substring(0, 110);
        }
        final String motivoFinal = motivo;
        return ejecutarCambioEstado(conn, idPago, pago -> {
            if ("PAG".equals(pago.getPaEstado()) || pago.getPaFechaPago() != null) {
                throw new IllegalArgumentException("No se puede revertir un rol que ya tiene un pago registrado.");
            }
            if (!"APR".equals(pago.getPaEstado())) {
                throw new IllegalArgumentException("Solo se pueden revertir roles en estado aprobado (APR).");
            }
            PagoMD.revertir(conn, pago, motivoFinal);
            EmpleadoXPagoMD.actualizarEstadoPorPago(conn, pago.getIdPago(), "PEND");
        });
    }

    /** Anula un rol de pagos en estado 'ABI', impidiendo modificaciones posteriores (HU-11). */
    public static Pago anularRolDP(Connection conn, String idPago) throws SQLException {
        return ejecutarCambioEstado(conn, idPago, pago -> {
            if (!"ABI".equals(pago.getPaEstado())) {
                throw new IllegalArgumentException("Solo se pueden anular roles en estado abierto (ABI).");
            }
            EmpleadoXPagoMD.actualizarEstadoPorPago(conn, pago.getIdPago(), "ANU");
            PagoMD.anular(conn, pago);
        });
    }

    /** Registra el pago de un rol aprobado ('APR') con fecha y cuenta destino (HU-12). */
    public static Pago registrarPagoDP(Connection conn, String idPago, LocalDate fechaPago,
                                       String cuentaDestino) throws SQLException {
        if (fechaPago == null) {
            throw new IllegalArgumentException("La fecha de pago es obligatoria.");
        }
        String cuenta = limpiarTexto(cuentaDestino);
        if (cuenta.isEmpty()) {
            throw new IllegalArgumentException("La cuenta de destino es obligatoria.");
        }
        if (cuenta.length() > 50) {
            throw new IllegalArgumentException("La cuenta de destino no debe superar los 50 caracteres.");
        }
        return ejecutarCambioEstado(conn, idPago, pago -> {
            if ("ABI".equals(pago.getPaEstado())) {
                throw new IllegalArgumentException("El rol debe estar aprobado");
            }
            if (!"APR".equals(pago.getPaEstado())) {
                throw new IllegalArgumentException("Solo se puede registrar el pago de roles en estado aprobado (APR).");
            }
            PagoMD.registrarPago(conn, pago, fechaPago, cuenta);
            EmpleadoXPagoMD.actualizarEstadoPorPago(conn, pago.getIdPago(), "PAG");
        });
    }

    /** Cierra un período mensual si todos sus roles están pagados o anulados (HU-12). */
    public static void cerrarPeriodoDP(Connection conn, int anio, int mes) throws SQLException {
        validarConexion(conn);
        validarAnioYMes(anio, mes);

        List<Pago> rolesPeriodo = PagoMD.consultarPorPeriodo(conn, anio, mes);
        if (rolesPeriodo.isEmpty()) {
            throw new IllegalArgumentException("No existen roles de pago generados para el periodo seleccionado.");
        }
        if (PagoMD.existePeriodoCerrado(conn, anio, mes)) {
            throw new IllegalArgumentException("El periodo seleccionado ya se encuentra cerrado.");
        }

        List<String> pendientes = new java.util.ArrayList<>();
        int rolesPagados = 0;
        for (Pago rol : rolesPeriodo) {
            String estado = rol.getPaEstado();
            if ("PAG".equals(estado)) {
                rolesPagados++;
            } else if (!"ANU".equals(estado)) {
                pendientes.add("- " + rol.getIdPago() + " (" + rol.getPaDescripcion() + ") - Estado: " + estado);
            }
        }
        if (!pendientes.isEmpty()) {
            throw new IllegalArgumentException(
                    "No se puede cerrar el periodo. Roles pendientes por resolver:\n"
                    + String.join("\n", pendientes)
            );
        }
        if (rolesPagados == 0) {
            throw new IllegalArgumentException(
                    "No existen roles pagados (PAG) para cerrar en el periodo seleccionado."
            );
        }

        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            PagoMD.cerrarPeriodo(conn, anio, mes);
            conn.commit();
        } catch (SQLException | RuntimeException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
    }

    @FunctionalInterface
    private interface AccionPago {
        void ejecutar(Pago pago) throws SQLException;
    }

    private static Pago ejecutarCambioEstado(Connection conn, String idPago, AccionPago accion) throws SQLException {
        validarConexion(conn);
        String codigoPago = limpiarTexto(idPago);
        if (codigoPago.isEmpty()) {
            throw new IllegalArgumentException("El código del rol de pagos es obligatorio.");
        }

        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            if (!PagoMD.bloquearParaCambioEstado(conn, codigoPago)) {
                throw new IllegalArgumentException("El rol de pagos seleccionado no existe.");
            }
            Pago pago = PagoMD.consultarPorId(conn, codigoPago);
            if (pago.isPaCerrado() || "CER".equals(pago.getPaEstado())) {
                throw new IllegalArgumentException("El periodo del rol ya se encuentra cerrado y no permite cambios.");
            }
            accion.ejecutar(pago);
            conn.commit();
            return PagoMD.consultarPorId(conn, codigoPago);
        } catch (SQLException | RuntimeException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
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

    public String getPaUsuarioAprobacion() {
        return limpiarTexto(paUsuarioAprobacion);
    }

    public void setPaUsuarioAprobacion(String paUsuarioAprobacion) {
        this.paUsuarioAprobacion = limpiarTexto(paUsuarioAprobacion);
    }

    public LocalDate getPaFechaAprobacion() {
        return paFechaAprobacion;
    }

    public void setPaFechaAprobacion(LocalDate paFechaAprobacion) {
        this.paFechaAprobacion = paFechaAprobacion;
    }

    public String getPaMotivoReversion() {
        return limpiarTexto(paMotivoReversion);
    }

    public void setPaMotivoReversion(String paMotivoReversion) {
        this.paMotivoReversion = limpiarTexto(paMotivoReversion);
    }

    public LocalDate getPaFechaPago() {
        return paFechaPago;
    }

    public void setPaFechaPago(LocalDate paFechaPago) {
        this.paFechaPago = paFechaPago;
    }

    public String getPaCuentaDestino() {
        return limpiarTexto(paCuentaDestino);
    }

    public void setPaCuentaDestino(String paCuentaDestino) {
        this.paCuentaDestino = limpiarTexto(paCuentaDestino);
    }

    public boolean isPaCerrado() {
        return paCerrado;
    }

    public void setPaCerrado(boolean paCerrado) {
        this.paCerrado = paCerrado;
    }
}
