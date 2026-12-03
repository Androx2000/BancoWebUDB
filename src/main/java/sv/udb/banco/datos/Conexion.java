package sv.udb.banco.datos;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fábrica de conexiones JDBC a MySQL. Lee url, usuario y clave de db.properties.
 */
public final class Conexion {

    private static final Logger LOG = LogManager.getLogger(Conexion.class);

    /** Se lee una sola vez cuando la clase se usa por primera vez. */
    private static final Properties CONFIG = cargarConfiguracion();

    private Conexion() { }

    private static Properties cargarConfiguracion() {
        // En Tomcat el driver está en WEB-INF/lib y DriverManager no siempre lo encuentra
        // solo, así que se carga a mano antes de la primera conexión.
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Falta mysql-connector-j en el proyecto", e);
        }

        Properties props = new Properties();
        try (InputStream in = Conexion.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "Falta src/main/resources/db.properties con db.url, db.usuario y db.clave");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties", e);
        }
        return props;
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.usuario"),
                CONFIG.getProperty("db.clave"));
    }

    public static String getUrl() {
        return CONFIG.getProperty("db.url");
    }

    /** Verifica al iniciar que MySQL responde y que la base existe. */
    public static void probar() throws SQLException {
        try (Connection con = getConexion()) {
            LOG.info("Conexión a MySQL establecida: {} (MySQL {})",
                    con.getCatalog(), con.getMetaData().getDatabaseProductVersion());
        }
    }
}
