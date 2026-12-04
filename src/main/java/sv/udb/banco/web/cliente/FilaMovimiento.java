package sv.udb.banco.web.cliente;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import sv.udb.banco.modelo.Movimiento;

/**
 * JavaBean de presentación: una fila de la tabla "Mis movimientos".
 *
 * <p>Toma un {@link Movimiento} del modelo (el mismo de la Fase 2) y lo deja listo para la JSP:
 * fecha ya formateada y monto con signo (negativo si resta saldo). Así la JSP no tiene
 * lógica, solo muestra datos.</p>
 */
public class FilaMovimiento {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String fecha;
    private final String tipo;
    private final String descripcion;
    private final String referencia;
    private final String cuentaRelacionada;
    private final BigDecimal montoConSigno;
    private final BigDecimal saldoResultante;

    public FilaMovimiento(Movimiento m) {
        this.fecha = m.getFecha().format(FORMATO_FECHA);
        this.tipo = m.getTipo().toString();
        this.descripcion = m.getDescripcion() == null ? "" : m.getDescripcion();
        this.referencia = m.getReferencia() == null ? "" : m.getReferencia();
        this.cuentaRelacionada = m.getCuentaRelacionada() == null ? "" : m.getCuentaRelacionada();
        this.montoConSigno = m.esCargo() ? m.getMonto().negate() : m.getMonto();
        this.saldoResultante = m.getSaldoResultante();
    }

    public String getFecha() { return fecha; }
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
