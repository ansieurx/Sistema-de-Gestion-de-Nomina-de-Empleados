package DP;

import MD.Conexion;
import MD.SesionMD;
import java.sql.Connection;
import java.sql.SQLException;

public class Sesion {

    private String usuario;
    private String rolActivo;
    private Connection conexionActiva;

    public Sesion(String usuario, String rolActivo, Connection conexionActiva) {
        this.usuario = usuario;
        this.rolActivo = rolActivo;
        this.conexionActiva = conexionActiva;
    }

    public static Sesion iniciarSesionDP(String usuario, String contrasena) throws SQLException {
        return SesionMD.iniciarSesion(usuario, contrasena);
    }

    public void cerrarSesionDP() {
        Conexion.cerrarConexion(this.conexionActiva);
        this.conexionActiva = null;
    }

    public boolean puedeAdministrarEstructura() {
        return "rol_gerente".equals(this.rolActivo);
    }

    public boolean esSoloConsulta() {
        return "rol_jefe".equals(this.rolActivo) || "rol_auxiliar".equals(this.rolActivo);
    }

    public boolean puedeGenerarRolPagos() {
        return "rol_auxiliar".equalsIgnoreCase(this.rolActivo);
    }

    public boolean puedeAdministrarConceptos() {
        return "rol_jefe".equalsIgnoreCase(this.rolActivo);
    }

    public boolean esJefe() {
        return "rol_jefe".equalsIgnoreCase(this.rolActivo);
    }

    public boolean puedeAprobarRolPagos() {
        return "rol_jefe".equalsIgnoreCase(this.rolActivo);
    }

    public boolean puedeRegistrarPagoYCerrar() {
        return "rol_jefe".equalsIgnoreCase(this.rolActivo);
    }

    public boolean puedeConsultarRolPagos() {
        return "rol_auxiliar".equalsIgnoreCase(this.rolActivo)
                || "rol_jefe".equalsIgnoreCase(this.rolActivo)
                || "rol_gerente".equalsIgnoreCase(this.rolActivo);
    }

    public boolean puedeAdministrarCargas() {
        return "rol_gerente".equalsIgnoreCase(this.rolActivo);
    }

    public String getUsuario() {
        return usuario;
    }

    public String getRolActivo() {
        return rolActivo;
    }

    public Connection getConexionActiva() {
        return conexionActiva;
    }
}
