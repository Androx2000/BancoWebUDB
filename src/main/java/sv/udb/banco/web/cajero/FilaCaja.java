package sv.udb.banco.web.cajero;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import sv.udb.banco.modelo.Movimiento;

/**
 * JavaBean de presentación: una fila de las tablas de movimientos del Cajero.
 *
 * <p>Toma un {@link Movimiento} del modelo de la Fase 2 y lo deja listo para la JSP
 * (fecha formateada y monto con signo: negativo si resta saldo). La JSP solo muestra.</p>
 */
public class FilaCaja {

    static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int id;
    private final String fecha;
    private final String numeroCuenta;
    private final String titular;
    private final String tipo;
    private final String descripcion;
    private final String referencia;
    private final String cuentaRelacionada;
    private final BigDecimal montoConSigno;
    private final BigDecimal saldoResultante;

    public FilaCaja(Movimiento m) {
        this.id = m.getId();
        this.fecha = m.getFecha() == null ? "" : m.getFecha().format(FORMATO_FECHA);
        this.numeroCuenta = vacioSiNulo(m.getNumeroCuenta());
        this.titular = vacioSiNulo(m.getTitular());
        this.tipo = m.getTipo().toString();
        this.descripcion = vacioSiNulo(m.getDescripcion());
        this.referencia = vacioSiNulo(m.getReferencia());
        this.cuentaRelacionada = vacioSiNulo(m.getCuentaRelacionada());
        this.montoConSigno = m.esCargo() ? m.getMonto().negate() : m.getMonto();
        this.saldoResultante = m.getSaldoResultante();
    }

    private static String vacioSiNulo(String s) {
        return s == null ? "" : s;
    }

    public int getId() { return id; }
    public String getFecha() { return fecha; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public String getTitular() { return titular; }
    public String getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public String getReferencia() { return referencia; }
    public String getCuentaRelacionada() { return cuentaRelacionada; }
    public BigDecimal getMontoConSigno() { return montoConSigno; }
    public BigDecimal getSaldoResultante() { return saldoResultante; }

    /** true si el movimiento resta saldo (la JSP lo pinta en rojo). */
    public boolean isCargo() {
        return montoConSigno.signum() < 0;
    }
}
