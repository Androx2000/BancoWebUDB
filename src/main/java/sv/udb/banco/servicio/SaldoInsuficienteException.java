package sv.udb.banco.servicio;

import java.math.BigDecimal;
import sv.udb.banco.modelo.Cuenta;

/**
 * Regla de negocio: "El saldo debe ser suficiente" (retiros y transferencias).
 */
public class SaldoInsuficienteException extends BancoException {

    private final BigDecimal saldoDisponible;
    private final BigDecimal montoSolicitado;

    public SaldoInsuficienteException(Cuenta cuenta, BigDecimal montoSolicitado) {
        super("Fondos insuficientes en la cuenta " + cuenta.getNumero()
                + ". Saldo disponible: $" + cuenta.getSaldo()
                + ", monto solicitado: $" + montoSolicitado + ".");
        this.saldoDisponible = cuenta.getSaldo();
        this.montoSolicitado = montoSolicitado;
    }

    public BigDecimal getSaldoDisponible() { return saldoDisponible; }
    public BigDecimal getMontoSolicitado() { return montoSolicitado; }
}
