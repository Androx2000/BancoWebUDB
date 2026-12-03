package sv.udb.banco.servicio;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.datos.BaseDatos;
import sv.udb.banco.datos.ClienteDAO;
import sv.udb.banco.modelo.Cliente;
import sv.udb.banco.modelo.EstadoCliente;

/**
 * Reglas de negocio de clientes: validaciones, DUI único y código correlativo.
 */
public class ClienteServicio {

    private static final Logger LOG = LogManager.getLogger(ClienteServicio.class);

    private static final Pattern DUI = Pattern.compile("\\d{8}-\\d");
    private static final Pattern TELEFONO = Pattern.compile("[267]\\d{3}-?\\d{4}");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final ClienteDAO dao = new ClienteDAO();

    public Cliente registrar(String dui, String nombres, String apellidos,
                             String telefono, String correo, String direccion) {
        Cliente c = new Cliente(limpiar(dui), limpiar(nombres), limpiar(apellidos),
                limpiar(telefono), limpiar(correo), limpiar(direccion));
        return BaseDatos.transaccion("Registro de cliente", con -> {
            validar(c);
            if (dao.buscarPorDui(con, c.getDui()).isPresent()) {
                throw new BancoException("Ya existe un cliente registrado con el DUI " + c.getDui() + ".");
            }
            c.setCodigo(dao.siguienteCodigo(con));
            dao.insertar(con, c);
            LOG.info("Cliente registrado: {} DUI={} {}", c.getCodigo(), c.getDui(), c.getNombreCompleto());
            return c;
        });
    }

    public void actualizar(Cliente cliente, String nombres, String apellidos, String telefono,
                           String correo, String direccion, EstadoCliente estado) {
        Cliente c = new Cliente(cliente.getDui(), limpiar(nombres), limpiar(apellidos),
                limpiar(telefono), limpiar(correo), limpiar(direccion));
        c.setId(cliente.getId());
        c.setCodigo(cliente.getCodigo());
        c.setEstado(estado == null ? cliente.getEstado() : estado);
        BaseDatos.transaccion("Actualización de cliente", con -> {
            validar(c);
            dao.actualizar(con, c);
            LOG.info("Cliente actualizado: {} estado={}", c.getCodigo(), c.getEstado());
            return null;
        });
    }

    public List<Cliente> listar() {
        return BaseDatos.leer("Consulta de clientes", dao::listar);
    }

    public Optional<Cliente> buscarPorDui(String dui) {
        return BaseDatos.leer("Búsqueda de cliente", con -> dao.buscarPorDui(con, limpiar(dui)));
    }

    private void validar(Cliente c) {
        if (!DUI.matcher(c.getDui()).matches()) {
            throw new BancoException("El DUI debe tener el formato 00000000-0.");
        }
        if (c.getNombres().isEmpty() || c.getApellidos().isEmpty()) {
            throw new BancoException("Nombres y apellidos son obligatorios.");
        }
        if (c.getNombres().length() > 60 || c.getApellidos().length() > 60) {
            throw new BancoException("Nombres y apellidos admiten máximo 60 caracteres cada uno.");
        }
        if (!c.getTelefono().isEmpty() && !TELEFONO.matcher(c.getTelefono()).matches()) {
            throw new BancoException("El teléfono debe tener 8 dígitos (ej. 7777-8888).");
        }
        if (!c.getCorreo().isEmpty() && !CORREO.matcher(c.getCorreo()).matches()) {
            throw new BancoException("El correo electrónico no es válido.");
        }
        if (c.getTelefono().length() == 8) {
            c.setTelefono(c.getTelefono().substring(0, 4) + "-" + c.getTelefono().substring(4));
        }
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.trim();
    }
}
