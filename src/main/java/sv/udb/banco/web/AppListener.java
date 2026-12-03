package sv.udb.banco.web;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.datos.Conexion;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;

/**
 * Se ejecuta cuando Tomcat inicia y detiene la aplicación.
 * Al iniciar comprueba que MySQL responde; al detenerse libera el driver JDBC
 * para que Tomcat no reporte fugas de memoria al redesplegar.
 */
@WebListener
public class AppListener implements ServletContextListener {

    private static final Logger LOG = LogManager.getLogger(AppListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            Conexion.probar();
            LOG.info("Banco Académico UDB (web) iniciado");
        } catch (SQLException e) {
            // La app sigue arriba para poder mostrar el error, pero sin base de datos no opera.
            LOG.fatal("No hay conexión con MySQL ({}): {}", Conexion.getUrl(), e.getMessage());
        } catch (ExceptionInInitializerError e) {
            // Conexion no pudo leer db.properties o no encontró el driver.
            LOG.fatal("Configuración de base de datos inválida: {}", e.getCause().getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ClassLoader app = Thread.currentThread().getContextClassLoader();
        for (Driver driver : Collections.list(DriverManager.getDrivers())) {
            if (driver.getClass().getClassLoader() == app) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    LOG.warn("No se pudo liberar el driver {}", driver, e);
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
        // Aquí ya no se registra nada: log4j-jakarta-web apaga Log4J antes que este método.
    }
}
