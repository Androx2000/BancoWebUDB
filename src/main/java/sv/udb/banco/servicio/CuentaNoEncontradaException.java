package sv.udb.banco.servicio;

/**
 * Regla de negocio: "La cuenta debe existir".
 */
public class CuentaNoEncontradaException extends BancoException {
    public CuentaNoEncontradaException(String numeroCuenta) {
        super("La cuenta " + numeroCuenta + " no existe.");
    }
}
