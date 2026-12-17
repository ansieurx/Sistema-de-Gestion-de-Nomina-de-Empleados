package DP;

import MD.HistorialSalarioMD;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

/** Representa un registro en el historial salarial de un colaborador. */
public class HistorialSalario {

    private String idHistSalario;
    private String idEmpleado;
    private double hsSueldo;
    private LocalDate hsFechaCambio;
    private String hsMotivo;

    public HistorialSalario() {
    }

    public HistorialSalario(String idHistSalario, String idEmpleado, double hsSueldo,
                            LocalDate hsFechaCambio, String hsMotivo) {
        this.idHistSalario = idHistSalario;
        this.idEmpleado = idEmpleado;
        this.hsSueldo = hsSueldo;
        this.hsFechaCambio = hsFechaCambio;
        this.hsMotivo = hsMotivo;
    }

    public static ArrayList<HistorialSalario> consultarPorEmpleadoDP(Connection conexion, String idEmpleado)
            throws SQLException {
        return HistorialSalarioMD.consultarPorEmpleado(conexion, idEmpleado);
    }

    public String getIdHistSalario() {
        return idHistSalario;
    }

    public void setIdHistSalario(String idHistSalario) {
        this.idHistSalario = idHistSalario != null ? idHistSalario.trim() : null;
    }

    public String getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(String idEmpleado) {
        this.idEmpleado = idEmpleado != null ? idEmpleado.trim() : null;
    }

    public double getHsSueldo() {
        return hsSueldo;
    }

    public void setHsSueldo(double hsSueldo) {
        this.hsSueldo = hsSueldo;
    }

    public LocalDate getHsFechaCambio() {
        return hsFechaCambio;
    }

    public void setHsFechaCambio(LocalDate hsFechaCambio) {
        this.hsFechaCambio = hsFechaCambio;
    }

    public String getHsMotivo() {
        return hsMotivo;
    }

    public void setHsMotivo(String hsMotivo) {
        this.hsMotivo = hsMotivo != null ? hsMotivo.trim() : null;
    }
}
