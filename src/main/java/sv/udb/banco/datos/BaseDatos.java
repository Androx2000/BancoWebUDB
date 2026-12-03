package sv.udb.banco.datos;

import java.sql.Connection;
import java.sql.SQLException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.servicio.BancoException;

/**
 * Ejecuta trabajo contra MySQL controlando conexión, transacción y errores en un solo lugar.
 *
 * <ul>
 *   <li>{@link #leer}: consultas de solo lectura.</li>
 *   <li>{@link #transaccion}: varias sentencias como una sola unidad (todo o nada).
 *       Si algo falla se hace ROLLBACK y la base queda como estaba.</li>
 * </ul>
 * Las SQLException se registran como ERROR y se convierten en DatosException;
 * las BancoException (reglas de negocio) se registran como WARN y se relanzan.
 */
public final class BaseDatos {

    private static final Logger LOG = LogManager.getLogger(BaseDatos.class);

    private BaseDatos() { }

    /** Trabajo que recibe una conexión abierta y puede lanzar SQLException. */
    @FunctionalInterface
    public interface Trabajo<T> {
        T ejecutar(Connection con) throws SQLException;
    }

    public static <T> T leer(String operacion, Trabajo<T> trabajo) {
        try (Connection con = Conexion.getConexion()) {
            return trabajo.ejecutar(con);
        } catch (SQLException e) {
            LOG.error("Error de base de datos en '{}': {}", operacion, e.getMessage(), e);
            throw new DatosException("No se pudo completar \"" + operacion
                    + "\" por un error de base de datos.\nDetalle: " + e.getMessage(), e);
        }
    }

    public static <T> T transaccion(String operacion, Trabajo<T> trabajo) {
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(con);
                con.commit();
                return resultado;
            } catch (BancoException e) {
                con.rollback();
                LOG.warn("Operación [{}] rechazada: {}", operacion, e.getMessage());
                throw e;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                LOG.error("Operación [{}] revertida (ROLLBACK) por error: {}", operacion, e.getMessage());
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Error de base de datos en '{}': {}", operacion, e.getMessage(), e);
            throw new DatosException("No se pudo completar \"" + operacion
                    + "\". No se aplicó ningún cambio.\nDetalle: " + e.getMessage(), e);
        }
    }
}
