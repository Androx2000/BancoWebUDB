package sv.udb.banco.modelo;

import java.math.BigDecimal;

/**
 * Tipos de cuenta que ofrece el banco, con su prefijo y monto mínimo de apertura.
 */
public enum TipoCuenta {

    AHORRO("Cuenta de Ahorro", "AH", "Ahorro", new BigDecimal("25.00")),
    CORRIENTE("Cuenta Corriente", "CC", "Corriente", new BigDecimal("100.00"));

    private final String descripcion;
    private final String prefijo;
    private final String valorBD;
    private final BigDecimal montoMinimo;

    TipoCuenta(String descripcion, String prefijo, String valorBD, BigDecimal montoMinimo) {
        this.descripcion = descripcion;
        this.prefijo = prefijo;
        this.valorBD = valorBD;
        this.montoMinimo = montoMinimo;
    }

    public String getDescripcion() { return descripcion; }
    public String getPrefijo() { return prefijo; }
    public String getValorBD() { return valorBD; }
    public BigDecimal getMontoMinimo() { return montoMinimo; }

    public static TipoCuenta desdeBD(String valor) {
        for (TipoCuenta t : values()) {
            if (t.valorBD.equals(valor)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de cuenta desconocido: " + valor);
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
