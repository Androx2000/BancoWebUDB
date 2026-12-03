package sv.udb.banco.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Cuenta bancaria asociada a un cliente (tabla cuenta).
 * El saldo solo cambia a través de TransaccionServicio, que registra cada movimiento.
 */
public class Cuenta implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String numero;
    private Cliente cliente;
    private TipoCuenta tipo;
    private LocalDate fechaApertura = LocalDate.now();
    private BigDecimal saldo = BigDecimal.ZERO;
    private EstadoCuenta estado = EstadoCuenta.ACTIVA;

    public Cuenta() { }

    public Cuenta(String numero, Cliente cliente, TipoCuenta tipo) {
        this.numero = numero;
        this.cliente = cliente;
        this.tipo = tipo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public TipoCuenta getTipo() { return tipo; }
    public void setTipo(TipoCuenta tipo) { this.tipo = tipo; }
    public LocalDate getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(LocalDate fechaApertura) { this.fechaApertura = fechaApertura; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public EstadoCuenta getEstado() { return estado; }
    public void setEstado(EstadoCuenta estado) { this.estado = estado; }

    public boolean estaActiva() {
        return estado == EstadoCuenta.ACTIVA;
    }

    /** Dos objetos Cuenta representan la misma cuenta si tienen el mismo número. */
    @Override
    public boolean equals(Object o) {
        return o instanceof Cuenta c && Objects.equals(c.numero, numero);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(numero);
    }

    @Override
    public String toString() {
        return numero + " - " + cliente.getNombreCompleto() + " (" + tipo.getPrefijo() + ")";
    }
}
