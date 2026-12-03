package sv.udb.banco.servicio;

/**
 * Error de regla de negocio (dato inválido o regla del banco no cumplida).
 * Su mensaje se muestra tal cual al usuario y se registra en el log como WARN.
 *
 * Jerarquía de excepciones del sistema:
 * <pre>
 * RuntimeException
 *  ├── BancoException                  (reglas de negocio → diálogo de advertencia)
 *  │    ├── MontoInvalidoException      monto vacío, no numérico, ≤ 0 o con más de 2 decimales
 *  │    ├── CuentaNoEncontradaException la cuenta no existe
 *  │    ├── CuentaNoOperableException   la cuenta no está activa (bloqueada o cerrada)
 *  │    └── SaldoInsuficienteException  retiro/transferencia mayor que el saldo
 *  └── DatosException                  (errores de MySQL/JDBC → diálogo de error + log ERROR)
 * </pre>
 */
public class BancoException extends RuntimeException {
    public BancoException(String mensaje) {
        super(mensaje);
    }
}
