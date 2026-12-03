package sv.udb.banco.modelo;

/**
 * Estado de un cliente. Solo un cliente Activo puede abrir cuentas nuevas.
 */
public enum EstadoCliente {
    ACTIVO("Activo"),
    INACTIVO("Inactivo"),
    BLOQUEADO("Bloqueado");

    /** Texto tal como se guarda en la columna ENUM de MySQL. */
    private final String valorBD;

    EstadoCliente(String valorBD) {
        this.valorBD = valorBD;
    }

    public String getValorBD() {
        return valorBD;
    }

    public static EstadoCliente desdeBD(String valor) {
        for (EstadoCliente e : values()) {
            if (e.valorBD.equals(valor)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de cliente desconocido: " + valor);
    }

    @Override
    public String toString() {
        return valorBD;
    }
}
