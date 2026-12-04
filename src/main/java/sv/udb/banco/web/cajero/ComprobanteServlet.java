package sv.udb.banco.web.cajero;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.servicio.TransaccionServicio;

/**
 * GET /cajero/comprobante?id=15 — comprobante imprimible de un depósito, retiro o transferencia.
 * Es la página a la que se redirige después de cada operación (Post/Redirect/Get).
 */
@WebServlet(urlPatterns = "/cajero/comprobante")
public class ComprobanteServlet extends HttpServlet {

    private final TransaccionServicio transaccionServicio = new TransaccionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id;
        try {
            id = Integer.parseInt(Ventanilla.texto(req.getParameter("id")));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Optional<Movimiento> mov = id > 0 ? transaccionServicio.consultarMovimiento(id) : Optional.empty();
        if (mov.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Ventanilla.cargarFlash(req);
        req.setAttribute("fila", new FilaCaja(mov.get()));
        req.getRequestDispatcher("/WEB-INF/vistas/cajero/comprobante.jsp").forward(req, resp);
    }
}
