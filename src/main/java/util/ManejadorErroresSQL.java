package util;

import java.awt.Component;
import java.sql.SQLException;
import java.util.Locale;
import javax.swing.JOptionPane;

public class ManejadorErroresSQL {

    private ManejadorErroresSQL() {
    }

    public static String obtenerMensajeAmigable(SQLException ex) {
        if (ex == null) {
            return "Ocurrió un error inesperado al procesar la operación en la base de datos.";
        }

        String estadoSql = ex.getSQLState() != null ? ex.getSQLState().trim() : "";
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "";
        String mensajeMayus = mensaje.toUpperCase(Locale.ROOT);

        switch (estadoSql) {
            case "23505":
                return traducirUnicidad(mensajeMayus);
            case "23514":
                return traducirReglaNegocio(mensajeMayus);
            case "23503":
                return traducirIntegridadReferencial(mensajeMayus);
            case "P0001":
                return limpiarMensajeTrigger(mensaje);
            case "42501":
                return "No tiene permisos para esta operación";
            case "28P01":
                return "Credenciales inválidas";
            default:
                if (estadoSql.startsWith("08")) {
                    return "No se pudo establecer conexión con el servidor de base de datos. Verifique su conexión a internet.";
                }
                System.err.println("Error SQL no controlado [" + estadoSql + "]: " + mensaje);
                return "Ocurrió un error inesperado al procesar la operación en la base de datos.";
        }
    }

    public static void mostrarError(Component padre, SQLException ex) {
        JOptionPane.showMessageDialog(
                padre,
                obtenerMensajeAmigable(ex),
                "Error de Validación / Base de Datos",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private static String traducirUnicidad(String mensajeMayus) {
        if (mensajeMayus.contains("UQ_EMPLEADOS_CEDULA")) {
            return "Ya existe un colaborador registrado con ese número de cédula.";
        }
        if (mensajeMayus.contains("UQ_CARGAS_CEDULA")
                || mensajeMayus.contains("UQ_CAR_EMP_CEDULA")
                || mensajeMayus.contains("CARCEDULA")) {
            return "La carga ya está registrada";
        }
        if (mensajeMayus.contains("UQ_EMPLEADOS_MAIL")) {
            return "El correo ya está registrado";
        }
        if (mensajeMayus.contains("DEPMAIL")) {
            return "El correo electrónico ingresado ya está registrado en el sistema.";
        }
        if (mensajeMayus.contains("UQ_DEP_NOMBRE")) {
            return "Ya existe un departamento registrado con ese nombre.";
        }
        if (mensajeMayus.contains("UQ_ROLES_DESCRIPCION")) {
            return "El cargo ya existe";
        }
        if (mensajeMayus.contains("BONIFICACIONES") || mensajeMayus.contains("IDBONIFICACION")) {
            return "El código o descripción del concepto de ingreso ya existe en el catálogo.";
        }
        if (mensajeMayus.contains("DESCUENTOS") || mensajeMayus.contains("IDDESCUENTOS")) {
            return "El código o descripción del concepto de descuento ya existe en el catálogo.";
        }
        if (mensajeMayus.contains("PK_")) {
            return "El código identificador ingresado ya existe. Ingrese uno diferente.";
        }
        return "El registro ya existe en el sistema (dato duplicado).";
    }

    private static String traducirReglaNegocio(String mensajeMayus) {
        if (mensajeMayus.contains("CHK_EMP_CEDULA")) {
            return "La cédula debe tener exactamente 10 dígitos numéricos.";
        }
        if (mensajeMayus.contains("CHK_DEP_TELEFONO")
                || mensajeMayus.contains("CHK_EMP_TELEFONO")
                || mensajeMayus.contains("CHK_EMP_CELULAR")) {
            return "El número de teléfono o celular debe contener exactamente 10 dígitos numéricos.";
        }
        if (mensajeMayus.contains("CHK_DEP_MAIL") || mensajeMayus.contains("CHK_EMP_MAIL")) {
            return "El formato del correo electrónico no es válido (ejemplo: usuario@empresa.com).";
        }
        if (mensajeMayus.contains("CHK_EMP_MAYOR_EDAD")) {
            return "El colaborador debe tener al menos 18 años cumplidos a la fecha de ingreso.";
        }
        if (mensajeMayus.contains("CHK_EMP_SUELDO")) {
            return "El sueldo base debe ser un valor numérico mayor o igual a 0.";
        }
        if (mensajeMayus.contains("CHK_")) {
            return "Uno de los campos obligatorios está vacío o tiene un valor no permitido.";
        }
        return "Uno de los campos obligatorios está vacío o tiene un valor no permitido.";
    }

    private static String traducirIntegridadReferencial(String mensajeMayus) {
        if (mensajeMayus.contains("FK_EMPLEADO_OCUPA_ROLES")) {
            return "No se puede eliminar este cargo porque tiene colaboradores asignados. Cámbielo a estado Inactivo (INA).";
        }
        if (mensajeMayus.contains("DEPARTAMENTOS") || mensajeMayus.contains("FK_EMPLEADO_PERTENECE")) {
            return "No se puede eliminar este departamento porque tiene colaboradores asignados.";
        }
        if (mensajeMayus.contains("BONIFICACIONES") || mensajeMayus.contains("IDBONIFICACION")) {
            return "No se puede eliminar este concepto de ingreso porque está vinculado a otros registros del sistema. Cámbielo a estado Inactivo (INA).";
        }
        if (mensajeMayus.contains("DESCUENTOS") || mensajeMayus.contains("IDDESCUENTOS")) {
            return "No se puede eliminar este concepto de descuento porque está vinculado a otros registros del sistema. Cámbielo a estado Inactivo (INA).";
        }
        return "No se puede completar la operación porque el registro está vinculado a otros datos del sistema.";
    }

    private static String limpiarMensajeTrigger(String mensaje) {
        String mensajeMayus = mensaje.toUpperCase(Locale.ROOT);
        if (mensajeMayus.contains("DEPARTAMENTO")
                && (mensajeMayus.contains("COLABORADOR") || mensajeMayus.contains("EMPLEADO"))) {
            return "No se puede eliminar este departamento porque tiene colaboradores asignados.";
        }
        String primeraLinea = mensaje.split("\\R", 2)[0].trim();
        if (primeraLinea.startsWith("ERROR:")) {
            primeraLinea = primeraLinea.substring("ERROR:".length()).trim();
        }
        if (primeraLinea.isEmpty()) {
            return "No se pudo completar la operación por una regla de validación del sistema.";
        }
        return primeraLinea;
    }
}
