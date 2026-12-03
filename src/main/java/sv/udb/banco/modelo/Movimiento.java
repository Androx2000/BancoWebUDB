package sv.udb.banco.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transacción registrada en una cuenta (tabla transaccion).
 * Guarda el saldo resultante para poder armar el estado de cuenta.
 */
public class Movimiento implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int idCuenta;
    private String numeroCuenta;
    private String titular;
    private TipoMovimiento tipo;
    private BigDecimal monto;
    private BigDecimal saldoResultante;
    private String descripcion;
    private Integer idCuentaRelacionada;
    private String cuentaRelacionada;
    private String referencia;
    private LocalDateTime fecha = LocalDateTime.now();

    public Movimiento() { }

    public Movimiento(int idCuenta, TipoMovimiento tipo, BigDecimal monto,
                      BigDecimal saldoResultante, String descripcion) {
        this.idCuenta = idCuenta;
        this.tipo = tipo;
        this.monto = monto;
        this.saldoResultante = saldoResultante;
        this.descripcion = descripcion;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdCuenta() { return idCuenta; }
    public void setIdCuenta(int idCuenta) { this.idCuenta = idCuenta; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public void setNumeroCuenta(String numeroCuenta) { this.numeroCuenta = numeroCuenta; }
    public String getTitular() { return titular; }
    public void setTitular(String titular) { this.titular = titular; }
    public TipoMovimiento getTipo() { return tipo; }
    public void setTipo(TipoMovimiento tipo) { this.tipo = tipo; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public BigDecimal getSaldoResultante() { return saldoResultante; }
    public void setSaldoResultante(BigDecimal saldoResultante) { this.saldoResultante = saldoResultante; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getIdCuentaRelacionada() { return idCuentaRelacionada; }
    public void setIdCuentaRelacionada(Integer idCuentaRelacionada) { this.idCuentaRelacionada = idCuentaRelacionada; }
    public String getCuentaRelacionada() { return cuentaRelacionada; }
    public void setCuentaRelacionada(String cuentaRelacionada) { this.cuentaRelacionada = cuentaRelacionada; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    /** Los retiros y transferencias enviadas restan saldo; el resto suma. */
    public boolean esCargo() {
        return tipo.esCargo();
    }
}
