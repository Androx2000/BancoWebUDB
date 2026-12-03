package sv.udb.banco.servicio;

import sv.udb.banco.modelo.Cuenta;

/**
 * Regla de negocio: "La cuenta debe estar activa".
 * Se lanza cuando la cuenta está bloqueada o cerrada.
 */
public class CuentaNoOperableException extends BancoException {
    public CuentaNoOperableException(Cuenta cuenta) {
        super("La cuenta " + cuenta.getNumero() + " está "
                + cuenta.getEstado().toString().toLowerCase() + "; no admite transacciones.");
    }
}
