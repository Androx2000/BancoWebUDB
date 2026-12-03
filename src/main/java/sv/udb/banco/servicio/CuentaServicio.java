package sv.udb.banco.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.datos.BaseDatos;
import sv.udb.banco.datos.CuentaDAO;
import sv.udb.banco.datos.MovimientoDAO;
import sv.udb.banco.modelo.Cliente;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.EstadoCliente;
import sv.udb.banco.modelo.EstadoCuenta;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.modelo.TipoCuenta;
import sv.udb.banco.modelo.TipoMovimiento;

/**
 * Reglas de negocio de cuentas bancarias (apertura, estados y consultas).
 *
 * - Número de cuenta único y generado automáticamente (AH-2026-000001).
 * - Solo un cliente Activo puede abrir cuentas.
 * - Un cliente no puede tener dos cuentas abiertas del mismo tipo (evita duplicidad).
 * - El depósito de apertura debe cubrir el mínimo del tipo de cuenta.
 * - Solo se cierra una cuenta con saldo $0.00.
 */
public class CuentaServicio {

    private static final Logger LOG = LogManager.getLogger(CuentaServicio.class);

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    public Cuenta abrirCuenta(Cliente cliente, TipoCuenta tipo, BigDecimal montoInicial) {
        if (cliente == null) {
            throw new BancoException("Seleccione un cliente.");
        }
        if (tipo == null) {
            throw new BancoException("Seleccione el tipo de cuenta.");
        }
        BigDecimal monto = normalizar(montoInicial);
        return BaseDatos.transaccion("Apertura de cuenta", con -> {
            if (cliente.getEstado() != EstadoCliente.ACTIVO) {
                throw new BancoException("El cliente " + cliente.getNombreCompleto() + " está "
                        + cliente.getEstado().toString().toLowerCase() + "; no puede abrir cuentas.");
            }
            if (monto.compareTo(tipo.getMontoMinimo()) < 0) {
                throw new MontoInvalidoException("El monto mínimo de apertura para " + tipo.getDescripcion()
                        + " es $" + tipo.getMontoMinimo() + ".");
            }
            if (cuentaDAO.existeAbiertaDelTipo(con, cliente.getId(), tipo)) {
                throw new BancoException(cliente.getNombreCompleto() + " ya tiene una "
                        + tipo.getDescripcion() + " abierta.");
            }
            String numero = String.format("%s-%d-%06d", tipo.getPrefijo(),
                    Year.now().getValue(), cuentaDAO.siguienteCorrelativo(con));
            Cuenta cuenta = new Cuenta(numero, cliente, tipo);
            cuenta.setSaldo(monto);
            cuentaDAO.insertar(con, cuenta);

            Movimiento apertura = new Movimiento(cuenta.getId(), TipoMovimiento.APERTURA,
                    monto, monto, "Depósito de apertura");
            apertura.setFecha(LocalDateTime.now());
            movimientoDAO.insertar(con, apertura);

            LOG.info("Cuenta abierta: {} titular={} tipo={} saldo inicial=${}",
                    numero, cliente.getCodigo(), tipo.getValorBD(), monto);
            return cuenta;
        });
    }

    public void cambiarEstado(Cuenta cuenta, EstadoCuenta nuevo) {
        if (cuenta == null || nuevo == null) {
            throw new BancoException("Seleccione una cuenta.");
        }
        BaseDatos.transaccion("Cambio de estado de cuenta", con -> {
            Cuenta actual = cuentaDAO.buscarParaActualizar(con, cuenta.getNumero())
                    .orElseThrow(() -> new CuentaNoEncontradaException(cuenta.getNumero()));
            if (actual.getEstado() == EstadoCuenta.CERRADA) {
                throw new BancoException("La cuenta ya está cerrada y no puede modificarse.");
            }
            if (nuevo == EstadoCuenta.CERRADA && actual.getSaldo().signum() != 0) {
                throw new BancoException("Para cerrar la cuenta el saldo debe ser $0.00. "
                        + "Saldo actual: $" + actual.getSaldo() + ".");
            }
            cuentaDAO.actualizarEstado(con, actual.getId(), nuevo);
            LOG.info("Cuenta {}: estado {} -> {}", actual.getNumero(), actual.getEstado(), nuevo);
            cuenta.setEstado(nuevo);
            return null;
        });
    }

    public List<Cuenta> listar() {
        return BaseDatos.leer("Consulta de cuentas", cuentaDAO::listar);
    }

    public List<Cuenta> listarPorCliente(Cliente cliente) {
        return BaseDatos.leer("Cuentas del cliente", con -> cuentaDAO.listarPorCliente(con, cliente.getId()));
    }

    /** Busca por número de cuenta, DUI o nombre del cliente (sin distinguir mayúsculas). */
    public List<Cuenta> buscar(String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        List<Cuenta> todas = listar();
        if (t.isEmpty()) {
            return todas;
        }
        return todas.stream()
                .filter(c -> c.getNumero().toLowerCase().contains(t)
                        || c.getCliente().getDui().contains(t)
                        || c.getCliente().getNombreCompleto().toLowerCase().contains(t))
                .toList();
    }

    public Optional<Cuenta> buscarPorNumero(String numero) {
        String n = numero == null ? "" : numero.trim().toUpperCase();
        return BaseDatos.leer("Búsqueda de cuenta", con -> cuentaDAO.buscarPorNumero(con, n));
    }

    /** Convierte el texto de un JTextField a monto, aceptando "$" y comas. */
    public static BigDecimal leerMonto(String texto) {
        String t = texto == null ? "" : texto.replace("$", "").replace(",", "").trim();
        if (t.isEmpty()) {
            throw new MontoInvalidoException("Ingrese un monto.");
        }
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new MontoInvalidoException("El monto \"" + texto.trim() + "\" no es un número válido.");
        }
    }

    /** Valida que el monto tenga como máximo 2 decimales y lo deja con escala 2. */
    static BigDecimal normalizar(BigDecimal monto) {
        if (monto == null) {
            throw new MontoInvalidoException("Ingrese un monto.");
        }
        try {
            return monto.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new MontoInvalidoException("El monto solo puede tener dos decimales.");
        }
    }
}
