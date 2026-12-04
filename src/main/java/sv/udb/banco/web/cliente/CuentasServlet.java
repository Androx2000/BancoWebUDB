package sv.udb.banco.web.cliente;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.servicio.CuentaServicio;
import sv.udb.banco.web.Sesion;

/**
 * GET /cliente/cuentas — "Mis cuentas": lista las cuentas del cliente con su saldo.
 */
@WebServlet(urlPatterns = "/cliente/cuentas")
public class CuentasServlet extends HttpServlet {

    private final CuentaServicio cuentaServicio = new CuentaServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario u = Sesion.usuario(req);                    // el filtro ya garantizó que existe y es cliente
        List<Cuenta> cuentas = AccesoCuentas.deUsuario(u, cuentaServicio);

        BigDecimal total = cuentas.stream()
                .map(Cuenta::getSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Formulario.cargarMensaje(req);
        req.setAttribute("cuentas", cuentas);
        req.setAttribute("saldoTotal", total);
        req.setAttribute("csrf", Formulario.token(req));
        req.getRequestDispatcher("/WEB-INF/vistas/cliente/cuentas.jsp").forward(req, resp);
    }
}
