package GUI;

import DP.Sesion;
import MD.Conexion;
import java.sql.SQLException;
import util.ManejadorErroresSQL;

public class Principal {

    private static final long LIMITE_TIEMPO_MS = 4000;

    public static void main(String[] args) {
        System.out.println("=== Prueba de Conexion Supabase PostgreSQL (RNF01 < 4000 ms) ===");
        System.out.println("Archivo config.properties: " + Conexion.resolverRutaConfiguracion());
        System.out.println("URL JDBC: " + Conexion.construirUrlJdbc());

        long inicio = System.currentTimeMillis();
        Sesion sesion = null;

        try {
            sesion = Sesion.iniciarSesionDP("usr_gerente", "Gerente2026*");
            long duracionMs = System.currentTimeMillis() - inicio;

            String estadoTiempo = (duracionMs < LIMITE_TIEMPO_MS)
                    ? "CUMPLE RNF01 (< 4000 ms)"
                    : "EXCEDE RNF01 (>= 4000 ms)";

            String rolDetectado = sesion.getRolActivo() != null
                    ? sesion.getRolActivo()
                    : "sin rol asignado";

            System.out.println("Estado de conexion: EXITOSA");
            System.out.println("Usuario: " + sesion.getUsuario());
            System.out.println("Rol detectado: " + rolDetectado);
            System.out.println("Puede administrar estructura: " + sesion.puedeAdministrarEstructura());
            System.out.println("Es solo consulta: " + sesion.esSoloConsulta());
            System.out.println("Tiempo total: " + duracionMs + " ms (" + estadoTiempo + ")");
        } catch (SQLException ex) {
            long duracionMs = System.currentTimeMillis() - inicio;
            System.err.println("Estado de conexion: FALLIDA en " + duracionMs + " ms");
            System.err.println("Mensaje: " + ManejadorErroresSQL.obtenerMensajeAmigable(ex));
            System.err.println("Codigo SQL: " + ex.getSQLState() + " | Detalle: " + ex.getMessage());
        } finally {
            if (sesion != null) {
                sesion.cerrarSesionDP();
            }
        }
    }
}
