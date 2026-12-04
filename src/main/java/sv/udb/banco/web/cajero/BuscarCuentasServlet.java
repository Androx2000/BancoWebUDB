package sv.udb.banco.web.cajero;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.servicio.CuentaServicio;

/**
 * GET /cajero/cuentas?q=texto — el cajero busca la cuenta del cliente que atiende
 * por número de cuenta, DUI o nombre (usa {@link CuentaServicio#buscar} de la Fase 2).
 * Sin texto no lista nada: el cajero siempre parte de un dato que le da el cliente.
 */
@WebServlet(urlPatterns = "/cajero/cuentas")
public class BuscarCuentasServlet extends HttpServlet {

    private final CuentaServicio cuentaServicio = new CuentaServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = Ventanilla.texto(req.getParameter("q"));
        if (q.length() > 60) {
            q = q.substring(0, 60);
        }
        req.setAttribute("q", q);

        if (!q.isEmpty()) {
            if (q.length() < 3) {
                Ventanilla.mensaje(req, "error", "Escriba al menos 3 caracteres para buscar.");
            } else {
                List<Cuenta> encontradas = cuentaServicio.buscar(q);
                req.setAttribute("cuentas", encontradas);
            }
        }
        Ventanilla.cargarFlash(req);
        req.getRequestDispatcher("/WEB-INF/vistas/cajero/cuentas.jsp").forward(req, resp);
    }
}
