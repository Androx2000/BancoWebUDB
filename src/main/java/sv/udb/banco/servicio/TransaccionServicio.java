package sv.udb.banco.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.datos.BaseDatos;
import sv.udb.banco.datos.CuentaDAO;
import sv.udb.banco.datos.MovimientoDAO;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.modelo.TipoMovimiento;

/**
 * Transacciones bancarias simuladas: depósito, retiro y transferencia.
 *
 * Cada operación corre dentro de una transacción JDBC (BaseDatos.transaccion):
 * se bloquea la fila de la cuenta (SELECT ... FOR UPDATE), se validan las reglas
 * de negocio, se actualiza el saldo y se registra el movimiento. Si cualquier
 * paso falla se hace ROLLBACK y ningún saldo cambia.
 */
public class TransaccionServicio {

    private static final Logger LOG = LogManager.getLogger(TransaccionServicio.class);

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    /**
     * Depósito. Reglas: la cuenta debe existir, debe estar activa, el monto debe ser
     * mayor que cero; el saldo aumenta.
     */
    public Movimiento depositar(String numeroCuenta, BigDecimal monto, String descripcion) {
        BigDecimal m = validarMonto(monto);
        return BaseDatos.transaccion("Depósito", con -> {
            Cuenta cuenta = obtenerOperable(con, numeroCuenta);
            BigDecimal nuevoSaldo = cuenta.getSaldo().add(m);
            cuentaDAO.actualizarSaldo(con, cuenta.getId(), nuevoSaldo);

            Movimiento mov = nuevo(cuenta, TipoMovimiento.DEPOSITO, m, nuevoSaldo,
                    textoODefecto(descripcion, "Depósito en ventanilla"));
            movimientoDAO.insertar(con, mov);
            LOG.info("Depósito #{} OK: cuenta={} monto=${} saldo ${} -> ${}",
                    mov.getId(), cuenta.getNumero(), m, cuenta.getSaldo(), nuevoSaldo);
            return mov;
        });
    }

    /**
     * Retiro. Reglas: la cuenta debe existir, debe estar activa, el monto debe ser
     * mayor que cero y el saldo debe ser suficiente; el saldo disminuye.
     */
    public Movimiento retirar(String numeroCuenta, BigDecimal monto, String descripcion) {
        BigDecimal m = validarMonto(monto);
        return BaseDatos.transaccion("Retiro", con -> {
            Cuenta cuenta = obtenerOperable(con, numeroCuenta);
            if (m.compareTo(cuenta.getSaldo()) > 0) {
                throw new SaldoInsuficienteException(cuenta, m);
            }
            BigDecimal nuevoSaldo = cuenta.getSaldo().subtract(m);
            cuentaDAO.actualizarSaldo(con, cuenta.getId(), nuevoSaldo);

            Movimiento mov = nuevo(cuenta, TipoMovimiento.RETIRO, m, nuevoSaldo,
                    textoODefecto(descripcion, "Retiro en ventanilla"));
            movimientoDAO.insertar(con, mov);
            LOG.info("Retiro #{} OK: cuenta={} monto=${} saldo ${} -> ${}",
                    mov.getId(), cuenta.getNumero(), m, cuenta.getSaldo(), nuevoSaldo);
            return mov;
        });
    }

    /**
     * Transferencia. Reglas: ambas cuentas deben existir y estar activas, el monto
     * debe ser mayor que cero y la cuenta origen debe tener saldo suficiente.
     * Se descuenta del origen y se suma al destino en la MISMA transacción:
     * o se aplican los dos cambios o ninguno.
     *
     * @return el movimiento de la cuenta origen (transferencia enviada)
     */
    public Movimiento transferir(String numeroOrigen, String numeroDestino, BigDecimal monto, String descripcion) {
        BigDecimal m = validarMonto(monto);
        return BaseDatos.transaccion("Transferencia", con -> {
            if (numeroOrigen == null || numeroDestino == null) {
                throw new BancoException("Seleccione la cuenta origen y la cuenta destino.");
            }
            if (numeroOrigen.trim().equalsIgnoreCase(numeroDestino.trim())) {
                throw new BancoException("La cuenta origen y la cuenta destino deben ser diferentes.");
            }
            // Se bloquean las dos filas siempre en el mismo orden (alfabético) para evitar interbloqueos.
            boolean origenPrimero = numeroOrigen.compareToIgnoreCase(numeroDestino) < 0;
            Cuenta primera = obtener(con, origenPrimero ? numeroOrigen : numeroDestino);
            Cuenta segunda = obtener(con, origenPrimero ? numeroDestino : numeroOrigen);
            Cuenta origen = origenPrimero ? primera : segunda;
            Cuenta destino = origenPrimero ? segunda : primera;

            if (!origen.estaActiva()) {
                throw new CuentaNoOperableException(origen);
            }
            if (!destino.estaActiva()) {
                throw new CuentaNoOperableException(destino);
            }
            if (m.compareTo(origen.getSaldo()) > 0) {
                throw new SaldoInsuficienteException(origen, m);
            }

            BigDecimal saldoOrigen = origen.getSaldo().subtract(m);
            BigDecimal saldoDestino = destino.getSaldo().add(m);
            cuentaDAO.actualizarSaldo(con, origen.getId(), saldoOrigen);
            cuentaDAO.actualizarSaldo(con, destino.getId(), saldoDestino);

            String referencia = movimientoDAO.siguienteReferencia(con);
            String desc = textoODefecto(descripcion, "Transferencia entre cuentas");
            LocalDateTime ahora = LocalDateTime.now();

            Movimiento enviada = nuevo(origen, TipoMovimiento.TRANSFERENCIA_ENVIADA, m, saldoOrigen, desc);
            enviada.setIdCuentaRelacionada(destino.getId());
            enviada.setCuentaRelacionada(destino.getNumero());
            enviada.setReferencia(referencia);
            enviada.setFecha(ahora);
            movimientoDAO.insertar(con, enviada);

            Movimiento recibida = nuevo(destino, TipoMovimiento.TRANSFERENCIA_RECIBIDA, m, saldoDestino, desc);
            recibida.setIdCuentaRelacionada(origen.getId());
            recibida.setCuentaRelacionada(origen.getNumero());
            recibida.setReferencia(referencia);
            recibida.setFecha(ahora);
            movimientoDAO.insertar(con, recibida);

            LOG.info("Transferencia {} OK: {} -> {} monto=${} | saldo origen ${} -> ${} | saldo destino ${} -> ${}",
                    referencia, origen.getNumero(), destino.getNumero(), m,
                    origen.getSaldo(), saldoOrigen, destino.getSaldo(), saldoDestino);
            return enviada;
        });
    }

    /** Todos los movimientos de una cuenta (historial / estado de cuenta). */
    public List<Movimiento> historialCuenta(Cuenta cuenta) {
        return BaseDatos.leer("Historial de cuenta", con -> movimientoDAO.listarPorCuenta(con, cuenta.getId()));
    }

    /** Historial general con filtros opcionales. */
    public List<Movimiento> buscarMovimientos(String texto, TipoMovimiento tipo, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new BancoException("La fecha \"desde\" no puede ser posterior a la fecha \"hasta\".");
        }
        return BaseDatos.leer("Consulta de movimientos",
                con -> movimientoDAO.buscar(con, texto, tipo, desde, hasta));
    }

    /** Consulta de un movimiento por su número. */
    public Optional<Movimiento> consultarMovimiento(int id) {
        Optional<Movimiento> m = BaseDatos.leer("Consulta de movimiento", con -> movimientoDAO.buscarPorId(con, id));
        LOG.info("Consulta de movimiento #{}: {}", id, m.isPresent() ? "encontrado" : "no existe");
        return m;
    }

    // ---------------------------------------------------------------- privados

    private Cuenta obtener(java.sql.Connection con, String numero) throws java.sql.SQLException {
        String n = numero == null ? "" : numero.trim().toUpperCase();
        if (n.isEmpty()) {
            throw new BancoException("Seleccione una cuenta.");
        }
        return cuentaDAO.buscarParaActualizar(con, n).orElseThrow(() -> new CuentaNoEncontradaException(n));
    }

    private Cuenta obtenerOperable(java.sql.Connection con, String numero) throws java.sql.SQLException {
        Cuenta c = obtener(con, numero);
        if (!c.estaActiva()) {
            throw new CuentaNoOperableException(c);
        }
        return c;
    }

    private BigDecimal validarMonto(BigDecimal monto) {
        BigDecimal m;
        try {
            m = CuentaServicio.normalizar(monto);
            if (m.signum() <= 0) {
                throw new MontoInvalidoException("El monto debe ser mayor que cero.");
            }
            if (m.compareTo(new BigDecimal("9999999999.99")) > 0) {
                throw new MontoInvalidoException("El monto excede el máximo permitido.");
            }
        } catch (MontoInvalidoException e) {
            LOG.warn("Monto rechazado ({}): {}", monto, e.getMessage());
            throw e;
        }
        return m;
    }

    private Movimiento nuevo(Cuenta c, TipoMovimiento tipo, BigDecimal monto, BigDecimal saldo, String desc) {
        Movimiento mov = new Movimiento(c.getId(), tipo, monto, saldo, desc);
        mov.setNumeroCuenta(c.getNumero());
        mov.setTitular(c.getCliente().getNombreCompleto());
        return mov;
    }

    private static String textoODefecto(String s, String defecto) {
        if (s == null || s.isBlank()) {
            return defecto;
        }
        String t = s.trim();
        return t.length() > 150 ? t.substring(0, 150) : t;
    }
}
