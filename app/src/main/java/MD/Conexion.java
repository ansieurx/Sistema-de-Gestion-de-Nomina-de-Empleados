package MD;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {

    public static final String HOST_DEFECTO = "aws-0-us-west-2.pooler.supabase.com";
    public static final String PUERTO_DEFECTO = "5432";
    public static final String NOMBRE_BD_DEFECTO = "postgres";
    public static final String SUFIJO_DEFECTO = "wgupsxwqmalcudnisosx";

    private static final String ARCHIVO_CONFIG = "config.properties";

    private Conexion() {
    }

    public static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        Path rutaConfig = resolverRutaConfiguracion();

        if (!Files.exists(rutaConfig)) {
            propiedades.setProperty("db.host", HOST_DEFECTO);
            propiedades.setProperty("db.puerto", PUERTO_DEFECTO);
            propiedades.setProperty("db.nombre", NOMBRE_BD_DEFECTO);
            propiedades.setProperty("db.sufijo_proyecto", SUFIJO_DEFECTO);
            guardarConfiguracionPorDefecto(rutaConfig, propiedades);
            return propiedades;
        }

        try (InputStream entrada = Files.newInputStream(rutaConfig)) {
            propiedades.load(entrada);
        } catch (IOException ex) {
            System.err.println("No se pudo leer " + rutaConfig + ": " + ex.getMessage());
        }
        return propiedades;
    }

    public static Path resolverRutaConfiguracion() {
        Path rutaActual = Path.of(ARCHIVO_CONFIG).toAbsolutePath();
        if (Files.exists(rutaActual)) {
            return rutaActual;
        }

        try {
            Path ubicacion = Path.of(Conexion.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(ubicacion) && ubicacion.toString().endsWith(".jar")) {
                Path rutaJuntoAlJar = ubicacion.getParent().resolve(ARCHIVO_CONFIG);
                if (Files.exists(rutaJuntoAlJar)) {
                    return rutaJuntoAlJar;
                }
                return rutaJuntoAlJar;
            }
        } catch (URISyntaxException ex) {
            // Se usa el directorio actual si no es posible resolver la ruta del JAR.
        }
        return rutaActual;
    }

    private static void guardarConfiguracionPorDefecto(Path rutaConfig, Properties propiedades) {
        try (OutputStream salida = Files.newOutputStream(rutaConfig)) {
            propiedades.store(salida, "Configuracion de conexion JDBC a Supabase");
        } catch (IOException ex) {
            System.err.println("No se pudo crear " + rutaConfig + ": " + ex.getMessage());
        }
    }

    public static String construirUrlJdbc() {
        Properties config = cargarConfiguracion();
        String host = config.getProperty("db.host", HOST_DEFECTO).trim();
        String puerto = config.getProperty("db.puerto", PUERTO_DEFECTO).trim();
        String nombre = config.getProperty("db.nombre", NOMBRE_BD_DEFECTO).trim();

        return "jdbc:postgresql://" + host + ":" + puerto + "/" + nombre
                + "?connectTimeout=3&socketTimeout=4";
    }

    public static Connection conectar(String usuario, String contrasena) throws SQLException {
        Properties config = cargarConfiguracion();
        String sufijo = config.getProperty("db.sufijo_proyecto", SUFIJO_DEFECTO).trim();
        String usuarioFinal = (usuario == null) ? "" : usuario.trim();

        if (!sufijo.isEmpty() && !usuarioFinal.endsWith("." + sufijo)) {
            usuarioFinal = usuarioFinal + "." + sufijo;
        }

        DriverManager.setLoginTimeout(3);
        String url = construirUrlJdbc();
        return DriverManager.getConnection(url, usuarioFinal, contrasena);
    }

    public static String obtenerRolActual(Connection conn) throws SQLException {
        if (conn == null || conn.isClosed()) {
            return null;
        }

        String sql = "SELECT r.rolname "
                + "FROM pg_roles r "
                + "JOIN pg_auth_members m ON r.oid = m.roleid "
                + "JOIN pg_roles u ON u.oid = m.member "
                + "WHERE u.rolname = current_user "
                + "AND r.rolname IN ('rol_gerente', 'rol_jefe', 'rol_auxiliar')";

        try (PreparedStatement sentencia = conn.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            if (resultado.next()) {
                return resultado.getString("rolname");
            }
        }
        return null;
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                System.err.println("Error al cerrar la conexion: " + ex.getMessage());
            }
        }
    }
}
