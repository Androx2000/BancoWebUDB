package sv.udb.banco.modelo;

/**
 * Rol de un usuario del sistema web. Decide qué páginas puede abrir.
 */
public enum Rol {
    ADMINISTRADOR("Administrador", "/admin"),
    CAJERO("Cajero", "/cajero"),
    CLIENTE("Cliente", "/cliente");

    /** Texto tal como se guarda en la columna ENUM de MySQL. */
    private final String valorBD;
    /** Carpeta de páginas del rol; el filtro de seguridad la protege. */
    private final String carpeta;

    Rol(String valorBD, String carpeta) {
        this.valorBD = valorBD;
        this.carpeta = carpeta;
    }

    public String getValorBD() {
        return valorBD;
    }

    public String getCarpeta() {
        return carpeta;
    }

    public static Rol desdeBD(String valor) {
        for (Rol r : values()) {
            if (r.valorBD.equals(valor)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rol desconocido: " + valor);
    }

    @Override
    public String toString() {
        return valorBD;
    }
}
