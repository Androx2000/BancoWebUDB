package sv.udb.banco.modelo;

/**
 * Tipos de transacción que se registran en una cuenta.
 * Una transferencia genera dos movimientos: ENVIADA (origen) y RECIBIDA (destino).
 */
public enum TipoMovimiento {
    APERTURA("Apertura", "Apertura", false),
    DEPOSITO("Depósito", "Deposito", false),
    RETIRO("Retiro", "Retiro", true),
    TRANSFERENCIA_ENVIADA("Transferencia enviada", "Transferencia enviada", true),
    TRANSFERENCIA_RECIBIDA("Transferencia recibida", "Transferencia recibida", false);

    private final String texto;
    private final String valorBD;
    private final boolean cargo;

    TipoMovimiento(String texto, String valorBD, boolean cargo) {
        this.texto = texto;
        this.valorBD = valorBD;
        this.cargo = cargo;
    }

    public String getValorBD() { return valorBD; }

    /** true si el movimiento resta saldo (retiro o transferencia enviada). */
    public boolean esCargo() { return cargo; }

    public static TipoMovimiento desdeBD(String valor) {
        for (TipoMovimiento t : values()) {
            if (t.valorBD.equals(valor)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de movimiento desconocido: " + valor);
    }

    @Override
    public String toString() {
        return texto;
    }
}
