package sv.udb.banco.web.cliente;

import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.modelo.Cliente;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.servicio.CuentaServicio;

/**
 * Regla de seguridad más importante del módulo Cliente: <b>un cliente solo ve y usa SUS cuentas</b>.
 *
 * <p>Los números de cuenta viajan por la URL o por el formulario, y el usuario puede cambiarlos
 * a mano. Por eso nunca se confía en ellos: cada Servlet pasa por aquí, que consulta la cuenta
 * y comprueba que pertenezca al cliente de la sesión.</p>
 */
final class AccesoCuentas {

    private static final Logger LOG = LogManager.getLogger(AccesoCuentas.class);

    private AccesoCuentas() { }

    /** Todas las cuentas del cliente que inició sesión. */
    static List<Cuenta> deUsuario(Usuario u, CuentaServicio servicio) {
        Cliente c = new Cliente();
        c.setId(u.getIdCliente());
        return servicio.listarPorCliente(c);
    }

    /**
     * La cuenta con ese número, solo si es del usuario.
     * Si no existe o es de otro cliente devuelve vacío (el Servlet responde "no encontrada"
     * en ambos casos, para no revelar qué números de cuenta existen).
     */
    static Optional<Cuenta> propia(Usuario u, String numero, CuentaServicio servicio) {
        if (numero == null || numero.isBlank()) {
            return Optional.empty();
        }
        Optional<Cuenta> cuenta = servicio.buscarPorNumero(numero);
        if (cuenta.isPresent() && cuenta.get().getCliente().getId() != u.getIdCliente()) {
            LOG.warn("Intento de acceso a cuenta ajena: usuario={} cuenta={}", u.getUsuario(), numero);
            return Optional.empty();
        }
        return cuenta;
    }
}
