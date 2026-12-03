package sv.udb.banco.servicio;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.datos.BaseDatos;
import sv.udb.banco.datos.UsuarioDAO;
import sv.udb.banco.modelo.EstadoCliente;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.seguridad.Claves;

/**
 * Reglas de inicio de sesión.
 */
public class UsuarioServicio {

    private static final Logger LOG = LogManager.getLogger(UsuarioServicio.class);

    /** Mismo mensaje para usuario inexistente y clave incorrecta: no se revela cuál falló. */
    private static final String CREDENCIALES_INVALIDAS = "Usuario o clave incorrectos.";

    /** Hash de relleno: si el usuario no existe se verifica igual, para tardar lo mismo. */
    private static final String HASH_RELLENO = Claves.hashear("relleno");

    private final UsuarioDAO dao = new UsuarioDAO();

    /**
     * Devuelve el usuario si la clave es correcta y puede entrar.
     * El usuario devuelto ya no trae el hash, porque se guardará en la sesión.
     */
    public Usuario autenticar(String usuario, String clave) {
        String nombre = usuario == null ? "" : usuario.trim();
        if (nombre.isEmpty() || clave == null || clave.isEmpty()) {
            throw new BancoException("Escriba su usuario y su clave.");
        }

        var encontrado = BaseDatos.leer("Inicio de sesión", con -> dao.buscarPorUsuario(con, nombre));
        String hash = encontrado.map(r -> r.usuario().getClaveHash()).orElse(HASH_RELLENO);
        boolean claveCorrecta = Claves.verificar(clave, hash);

        if (encontrado.isEmpty() || !claveCorrecta) {
            LOG.warn("Inicio de sesión fallido para '{}'", nombre);
            throw new BancoException(CREDENCIALES_INVALIDAS);
        }

        Usuario u = encontrado.get().usuario();
        EstadoCliente estadoCliente = encontrado.get().estadoCliente();
        if (!u.isActivo()) {
            LOG.warn("Inicio de sesión de usuario desactivado: {}", u);
            throw new BancoException("Su usuario está desactivado. Consulte con el administrador.");
        }
        if (estadoCliente != null && estadoCliente != EstadoCliente.ACTIVO) {
            LOG.warn("Inicio de sesión de cliente {}: {}", estadoCliente, u);
            throw new BancoException("Su cliente está " + estadoCliente.getValorBD().toLowerCase()
                    + ". Acérquese a una agencia.");
        }

        u.setClaveHash(null);
        LOG.info("Inicio de sesión: {}", u);
        return u;
    }
}
