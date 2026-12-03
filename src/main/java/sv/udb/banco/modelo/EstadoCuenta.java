package sv.udb.banco.modelo;

/**
 * Estado operativo de una cuenta bancaria. Solo una cuenta ACTIVA admite transacciones.
 */
public enum EstadoCuenta {
    ACTIVA("Activa"),
    BLOQUEADA("Bloqueada"),
    CERRADA("Cerrada");

    /** Texto tal como se guarda en la columna ENUM de MySQL. */
    private final String valorBD;

    EstadoCuenta(String valorBD) {
        this.valorBD = valorBD;
    }

    public String getValorBD() {
        return valorBD;
    }

    public static EstadoCuenta desdeBD(String valor) {
        for (EstadoCuenta e : values()) {
            if (e.valorBD.equals(valor)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de cuenta desconocido: " + valor);
    }

    @Override
    public String toString() {
        return valorBD;
    }
}
