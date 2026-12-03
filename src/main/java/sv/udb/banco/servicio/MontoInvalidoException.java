package sv.udb.banco.servicio;

/**
 * El monto ingresado no es válido: vacío, no numérico, menor o igual a cero
 * o con más de dos decimales.
 */
public class MontoInvalidoException extends BancoException {
    public MontoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
