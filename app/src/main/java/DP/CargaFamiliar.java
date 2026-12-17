package DP;

import MD.CargaFamiliarMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Entidad de negocio para las cargas familiares de cada colaborador (HU-14). */
public class CargaFamiliar {

    private static final List<String> ESTADOS_CIVILES_VALIDOS = Arrays.asList(
            "SOL", "CAS", "DIV", "VIU", "ULIB"
    );

    private String idCarga;
    private String idEmpleado;
    private String carCedula;
    private String carNombre1;
    private String carNombre2;
    private String carApellido1;
    private String carApellido2;
    private String carSexo;
    private LocalDate carFechaNacimiento;
    private String carParentesco;
    private String carEstadoCivil;
    private String carCondicionDependencia;
    private String carEstado;

    private String nombreEmpleado;

    public CargaFamiliar() {
        this.carEstado = "ACT";
    }

    public CargaFamiliar(String idCarga, String idEmpleado, String carCedula,
                         String carNombre1, String carNombre2, String carApellido1, String carApellido2,
                         String carSexo, LocalDate carFechaNacimiento, String carParentesco,
                         String carEstadoCivil, String carCondicionDependencia, String carEstado) {
        setIdCarga(idCarga);
        setIdEmpleado(idEmpleado);
        setCarCedula(carCedula);
        setCarNombre1(carNombre1);
        setCarNombre2(carNombre2);
        setCarApellido1(carApellido1);
        setCarApellido2(carApellido2);
        setCarSexo(carSexo);
        setCarFechaNacimiento(carFechaNacimiento);
        setCarParentesco(carParentesco);
        setCarEstadoCivil(carEstadoCivil);
        setCarCondicionDependencia(carCondicionDependencia);
        setCarEstado(carEstado);
    }

    public boolean registrarDP(Connection conn) throws SQLException {
        validarConexion(conn);
        this.carEstado = "ACT";
        if (esVacio(this.idCarga)) {
            setIdCarga(CargaFamiliarMD.generarSiguienteCodigo(conn));
        }
        validarDatos();
        if (!CargaFamiliarMD.esEmpleadoActivo(conn, getIdEmpleado())) {
            throw new IllegalArgumentException("La carga familiar debe asociarse a un empleado activo.");
        }
        if (CargaFamiliarMD.existeCedula(conn, getCarCedula(), null)) {
            throw new IllegalArgumentException("La carga ya está registrada");
        }
        return CargaFamiliarMD.insertar(conn, this);
    }

    public boolean actualizarDP(Connection conn) throws SQLException {
        validarConexion(conn);
        validarDatos();
        if (!CargaFamiliarMD.esEmpleadoActivo(conn, getIdEmpleado())) {
            throw new IllegalArgumentException("La carga familiar debe asociarse a un empleado activo.");
        }
        if (CargaFamiliarMD.existeCedula(conn, getCarCedula(), getIdCarga())) {
            throw new IllegalArgumentException("La carga ya está registrada");
        }
        return CargaFamiliarMD.actualizar(conn, this);
    }

    public boolean cambiarEstadoDP(Connection conn, String nuevoEstado) throws SQLException {
        validarConexion(conn);
        setCarEstado(nuevoEstado);
        validarCodigoYEstado();
        return CargaFamiliarMD.cambiarEstado(conn, getIdCarga(), getCarEstado());
    }

    public static List<CargaFamiliar> consultarPorEmpleadoDP(Connection conn, String idEmpleado)
            throws SQLException {
        validarConexion(conn);
        String codigo = limpiarTexto(idEmpleado);
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("El código del empleado es obligatorio.");
        }
        return CargaFamiliarMD.consultarPorEmpleado(conn, codigo);
    }

    public static List<CargaFamiliar> consultarTodosDP(Connection conn) throws SQLException {
        validarConexion(conn);
        return CargaFamiliarMD.consultarTodos(conn);
    }

    public static String generarSiguienteCodigoDP(Connection conn) throws SQLException {
        validarConexion(conn);
        return CargaFamiliarMD.generarSiguienteCodigo(conn);
    }

    public void validarDatos() {
        validarCodigoYEstado();
        if (esVacio(idEmpleado) || idEmpleado.length() > 7) {
            throw new IllegalArgumentException("Debe seleccionar el empleado asociado a la carga familiar.");
        }
        if (!getCarCedula().matches("\\d{10}")) {
            throw new IllegalArgumentException("La cédula de la carga familiar debe tener exactamente 10 dígitos numéricos.");
        }
        if (esVacio(carNombre1) || carNombre1.length() > 20) {
            throw new IllegalArgumentException("El primer nombre de la carga familiar es obligatorio (máximo 20 caracteres).");
        }
        if (getCarNombre2().length() > 20) {
            throw new IllegalArgumentException("El segundo nombre de la carga familiar no puede superar 20 caracteres.");
        }
        if (esVacio(carApellido1) || carApellido1.length() > 20) {
            throw new IllegalArgumentException("El primer apellido de la carga familiar es obligatorio (máximo 20 caracteres).");
        }
        if (getCarApellido2().length() > 20) {
            throw new IllegalArgumentException("El segundo apellido de la carga familiar no puede superar 20 caracteres.");
        }
        String sexo = getCarSexo();
        if (!"M".equals(sexo) && !"F".equals(sexo)) {
            throw new IllegalArgumentException("El sexo debe ser 'M' o 'F'.");
        }
        if (carFechaNacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento de la carga familiar es obligatoria.");
        }
        if (carFechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        if (esVacio(carParentesco) || carParentesco.length() > 50) {
            throw new IllegalArgumentException("El parentesco de la carga familiar es obligatorio.");
        }
        if (!ESTADOS_CIVILES_VALIDOS.contains(getCarEstadoCivil())) {
            throw new IllegalArgumentException("El estado civil seleccionado no es válido.");
        }
        if (esVacio(carCondicionDependencia) || carCondicionDependencia.length() > 50) {
            throw new IllegalArgumentException("La condición de dependencia es obligatoria.");
        }
    }

    private void validarCodigoYEstado() {
        if (esVacio(idCarga) || idCarga.length() > 7) {
            throw new IllegalArgumentException("El código de la carga familiar es obligatorio (máximo 7 caracteres).");
        }
        String estado = getCarEstado();
        if (!"ACT".equals(estado) && !"INAC".equals(estado)) {
            throw new IllegalArgumentException("El estado de la carga familiar debe ser 'ACT' o 'INAC'.");
        }
    }

    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder();
        agregarParte(sb, carApellido1);
        agregarParte(sb, carApellido2);
        agregarParte(sb, carNombre1);
        agregarParte(sb, carNombre2);
        return sb.toString().trim();
    }

    private static void agregarParte(StringBuilder sb, String texto) {
        if (texto != null && !texto.trim().isEmpty()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(texto.trim());
        }
    }

    private static void validarConexion(Connection conn) {
        if (conn == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no está disponible.");
        }
    }

    private static String limpiarTexto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private static boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    public String getIdCarga() {
        return limpiarTexto(idCarga);
    }

    public void setIdCarga(String idCarga) {
        this.idCarga = limpiarTexto(idCarga);
    }

    public String getIdEmpleado() {
        return limpiarTexto(idEmpleado);
    }

    public void setIdEmpleado(String idEmpleado) {
        this.idEmpleado = limpiarTexto(idEmpleado);
    }

    public String getCarCedula() {
        return limpiarTexto(carCedula);
    }

    public void setCarCedula(String carCedula) {
        this.carCedula = limpiarTexto(carCedula);
    }

    public String getCarNombre1() {
        return limpiarTexto(carNombre1);
    }

    public void setCarNombre1(String carNombre1) {
        this.carNombre1 = limpiarTexto(carNombre1);
    }

    public String getCarNombre2() {
        return limpiarTexto(carNombre2);
    }

    public void setCarNombre2(String carNombre2) {
        this.carNombre2 = limpiarTexto(carNombre2);
    }

    public String getCarApellido1() {
        return limpiarTexto(carApellido1);
    }

    public void setCarApellido1(String carApellido1) {
        this.carApellido1 = limpiarTexto(carApellido1);
    }

    public String getCarApellido2() {
        return limpiarTexto(carApellido2);
    }

    public void setCarApellido2(String carApellido2) {
        this.carApellido2 = limpiarTexto(carApellido2);
    }

    public String getCarSexo() {
        return limpiarTexto(carSexo).toUpperCase(Locale.ROOT);
    }

    public void setCarSexo(String carSexo) {
        this.carSexo = limpiarTexto(carSexo).toUpperCase(Locale.ROOT);
    }

    public LocalDate getCarFechaNacimiento() {
        return carFechaNacimiento;
    }

    public void setCarFechaNacimiento(LocalDate carFechaNacimiento) {
        this.carFechaNacimiento = carFechaNacimiento;
    }

    public String getCarParentesco() {
        return limpiarTexto(carParentesco);
    }

    public void setCarParentesco(String carParentesco) {
        this.carParentesco = limpiarTexto(carParentesco);
    }

    public String getCarEstadoCivil() {
        return limpiarTexto(carEstadoCivil).toUpperCase(Locale.ROOT);
    }

    public void setCarEstadoCivil(String carEstadoCivil) {
        this.carEstadoCivil = limpiarTexto(carEstadoCivil).toUpperCase(Locale.ROOT);
    }

    public String getCarCondicionDependencia() {
        return limpiarTexto(carCondicionDependencia);
    }

    public void setCarCondicionDependencia(String carCondicionDependencia) {
        this.carCondicionDependencia = limpiarTexto(carCondicionDependencia);
    }

    public String getCarEstado() {
        return limpiarTexto(carEstado).toUpperCase(Locale.ROOT);
    }

    public void setCarEstado(String carEstado) {
        String limpio = limpiarTexto(carEstado).toUpperCase(Locale.ROOT);
        this.carEstado = limpio.isEmpty() ? "ACT" : limpio;
    }

    public String getNombreEmpleado() {
        return limpiarTexto(nombreEmpleado);
    }

    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = limpiarTexto(nombreEmpleado);
    }

    public boolean estaActivo() {
        return "ACT".equalsIgnoreCase(getCarEstado());
    }
}
