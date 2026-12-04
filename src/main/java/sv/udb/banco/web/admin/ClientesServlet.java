package sv.udb.banco.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import sv.udb.banco.modelo.Cliente;
import sv.udb.banco.modelo.EstadoCliente;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.servicio.ClienteServicio;

/**
 * /admin/clientes — listar, buscar, registrar y editar clientes (no se borran; se inactivan).
 * GET ?q=texto busca; GET ?editar=DUI carga el cliente en el formulario; POST guarda.
 */
@WebServlet("/admin/clientes")
public class ClientesServlet extends AdminServlet {

    private final ClienteServicio servicio = new ClienteServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Cliente form = new Cliente();
        String dui = p(req, "editar");
        if (!dui.isEmpty()) {
            Cliente c = ejecutar(req, () -> servicio.buscarPorDui(dui).orElseThrow(
                    () -> new BancoException("No existe un cliente con el DUI " + dui + ".")));
            if (c != null) {
                form = c;
                req.setAttribute("editando", true);
            }
        }
        req.setAttribute("form", form);
        listar(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!csrfOk(req, res)) {
            return;
        }
        boolean editando = "true".equals(req.getParameter("editando"));
        Cliente form = new Cliente(p(req, "dui"), p(req, "nombres"), p(req, "apellidos"),
                p(req, "telefono"), p(req, "correo"), p(req, "direccion"));
        EstadoCliente estado = null;
        try {
            estado = EstadoCliente.desdeBD(p(req, "estado"));
            form.setEstado(estado);
        } catch (IllegalArgumentException e) {
            // sin estado válido: se conserva el actual (o Activo al registrar)
        }
        final EstadoCliente estadoFinal = estado;

        Cliente guardado = ejecutar(req, () -> {
            if (editando) {
                Cliente actual = servicio.buscarPorDui(form.getDui()).orElseThrow(
                        () -> new BancoException("El cliente ya no existe."));
                servicio.actualizar(actual, form.getNombres(), form.getApellidos(), form.getTelefono(),
                        form.getCorreo(), form.getDireccion(), estadoFinal);
                return actual;
            }
            return servicio.registrar(form.getDui(), form.getNombres(), form.getApellidos(),
                    form.getTelefono(), form.getCorreo(), form.getDireccion());
        });
        if (guardado != null) {
            log.info("Cliente {} por {}", editando ? "actualizado" : "registrado", quien(req));
            exito(req, res, (editando ? "Datos actualizados: " : "Cliente registrado: ")
                    + guardado.getNombreCompleto() + (editando ? "." : " (código " + guardado.getCodigo() + ")."),
                    "/admin/clientes");
            return;
        }
        // Error: se vuelve a mostrar el formulario con lo que escribió
        req.setAttribute("form", form);
        req.setAttribute("editando", editando);
        listar(req, res);
    }

    private void listar(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String q = p(req, "q");
        List<Cliente> clientes = ejecutar(req, servicio::listar);
        if (clientes == null) {
            clientes = List.of();
        } else if (!q.isEmpty()) {
            String t = q.toLowerCase(Locale.ROOT);
            clientes = clientes.stream()
                    .filter(c -> c.getDui().contains(t)
                            || c.getCodigo().toLowerCase(Locale.ROOT).contains(t)
                            || c.getNombreCompleto().toLowerCase(Locale.ROOT).contains(t))
                    .toList();
        }
        req.setAttribute("q", q);
        req.setAttribute("clientes", clientes);
        req.setAttribute("estados", EstadoCliente.values());
        mostrar(req, res, "clientes", "Clientes", "clientes");
    }
}
