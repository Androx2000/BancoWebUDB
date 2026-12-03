package sv.udb.banco.datos;

/**
 * Error técnico al acceder a MySQL (conexión caída, SQL inválido, restricción violada...).
 * Envuelve la SQLException original para que la vista no dependa de JDBC.
 * Se registra en el log como ERROR con el detalle completo.
 */
public class DatosException extends RuntimeException {
    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
