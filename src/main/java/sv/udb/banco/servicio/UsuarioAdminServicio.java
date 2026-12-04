package sv.udb.banco.servicio;

import java.util.List;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.datos.BaseDatos;
import sv.udb.banco.datos.ClienteDAO;
import sv.udb.banco.datos.UsuarioAdminDAO;
import sv.udb.banco.modelo.Cliente;
import sv.udb.banco.modelo.EstadoCliente;
import sv.udb.banco.modelo.Rol;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.seguridad.Claves;

/**
 * Reglas para que el Administrador gestione los usuarios del sistema: crear, listar y activar/desactivar.
 * (El inicio de sesión sigue en UsuarioServicio.)
 *
 * - La clave se guarda con hash PBKDF2 (Claves), nunca en texto plano.
 * - Un usuario con rol Cliente debe ligarse a un cliente Activo, y cada cliente tiene un solo usuario.
 * - El administrador no puede desactivarse a sí mismo (se quedaría sin acceso).
 */
public class UsuarioAdminServicio {

    private static final Logger LOG = LogManager.getLogger(UsuarioAdminServicio.class);
    private static final Pattern NOMBRE_USUARIO = Pattern.compile("[a-z0-9._]{3,30}");
    private static final Pattern CLAVE_VALIDA = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,60}$");

    private final UsuarioAdminDAO dao = new UsuarioAdminDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public List<Usuario> listar() {
        return BaseDatos.leer("Consulta de usuarios", dao::listar);
    }

    public Usuario crear(String usuario, String nombre, Rol rol, String dui, String clave, String confirmacion) {
        String u = usuario == null ? "" : usuario.trim().toLowerCase();
        String n = nombre == null ? "" : nombre.trim();
        if (!NOMBRE_USUARIO.matcher(u).matches()) {
            throw new BancoException("El usuario debe tener de 3 a 30 caracteres: minúsculas, números, punto o guion bajo.");
        }
        if (n.isEmpty() || n.length() > 120) {
            throw new BancoException("El nombre completo es obligatorio (máximo 120 caracteres).");
        }
        if (rol == null) {
            throw new BancoException("Seleccione el rol.");
        }
        if (clave == null || !CLAVE_VALIDA.matcher(clave).matches()) {
            throw new BancoException("La clave debe tener al menos 8 caracteres, con letras y números.");
        }
        if (!clave.equals(confirmacion)) {
            throw new BancoException("La confirmación de la clave no coincide.");
        }
        return BaseDatos.transaccion("Creación de usuario", con -> {
            if (dao.existeNombre(con, u)) {
                throw new BancoException("Ya existe un usuario con el nombre \"" + u + "\".");
            }
            Usuario nuevo = new Usuario();
            nuevo.setUsuario(u);
            nuevo.setNombre(n);
            nuevo.setRol(rol);
            if (rol == Rol.CLIENTE) {
                String d = dui == null ? "" : dui.trim();
                Cliente c = clienteDAO.buscarPorDui(con, d).orElseThrow(
                        () -> new BancoException("No existe un cliente con el DUI \"" + d + "\"."));
                if (c.getEstado() != EstadoCliente.ACTIVO) {
                    throw new BancoException("El cliente " + c.getNombreCompleto() + " no está Activo.");
                }
                if (dao.existeParaCliente(con, c.getId())) {
                    throw new BancoException("Ese cliente ya tiene un usuario asignado.");
                }
                nuevo.setIdCliente(c.getId());
            }
            nuevo.setClaveHash(Claves.hashear(clave));
            dao.insertar(con, nuevo);
            nuevo.setClaveHash(null);
            LOG.info("Usuario creado: {}", nuevo);
            return nuevo;
        });
    }

    public void cambiarActivo(int idUsuario, boolean activo, String quienActua) {
        BaseDatos.transaccion("Cambio de estado de usuario", con -> {
            Usuario u = dao.buscarPorId(con, idUsuario)
                    .orElseThrow(() -> new BancoException("El usuario no existe."));
            if (u.getUsuario().equalsIgnoreCase(quienActua)) {
                throw new BancoException("No puede desactivar su propio usuario.");
            }
            dao.cambiarActivo(con, idUsuario, activo);
            LOG.info("Usuario {} {} por {}", u.getUsuario(), activo ? "activado" : "desactivado", quienActua);
            return null;
        });
    }
}
