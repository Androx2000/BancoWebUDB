package sv.udb.banco.web.cajero;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.servicio.CuentaServicio;
import sv.udb.banco.servicio.TransaccionServicio;
import sv.udb.banco.web.Sesion;

/**
 * Depósito en ventanilla.
 *
 * <ul>
 *   <li>GET  /cajero/deposito?cuenta=AH-2026-000001 → busca la cuenta y muestra titular, estado y saldo
 *       para que el cajero confirme antes de recibir el dinero.</li>
 *   <li>POST /cajero/deposito → {@link TransaccionServicio#depositar} (Fase 2): cuenta activa, monto &gt; 0,
 *       commit/rollback. Si sale bien redirige al comprobante (Post/Redirect/Get: F5 no repite el depósito).</li>
 * </ul>
 */
@WebServlet(urlPatterns = "/cajero/deposito")
public class DepositoServlet extends HttpServlet {

    private static final Logger LOG = LogManager.getLogger(DepositoServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cajero/deposito.jsp";

    private final CuentaServicio cuentaServicio = new CuentaServicio();
    private final TransaccionServicio transaccionServicio = new TransaccionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Ventanilla.cargarCuenta(req, cuentaServicio);
        mostrar(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!Ventanilla.tokenValido(req)) {
            LOG.warn("Depósito rechazado: token CSRF inválido");
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Usuario cajero = Sesion.usuario(req);
        String numero = Ventanilla.numeroCuenta(req.getParameter("cuenta"));
        String monto = Ventanilla.texto(req.getParameter("monto"));
        String descripcion = Ventanilla.texto(req.getParameter("descripcion"));

        try {
            BigDecimal valor = CuentaServicio.leerMonto(monto);
            Movimiento mov = transaccionServicio.depositar(numero, valor, descripcion);

            LOG.info("Depósito web #{} por cajero={} cuenta={} monto=${}",
                    mov.getId(), cajero.getUsuario(), numero, mov.getMonto());
            Ventanilla.flash(req, "ok", String.format("Depósito realizado: $%s a la cuenta %s.",
                    mov.getMonto().toPlainString(), numero));
            resp.sendRedirect(req.getContextPath() + "/cajero/comprobante?id=" + mov.getId());
        } catch (BancoException e) {
            // Regla de negocio incumplida: se vuelve a mostrar el formulario con lo que escribió.
            Ventanilla.cargarCuenta(req, cuentaServicio);
            Ventanilla.mensaje(req, "error", e.getMessage());
            req.setAttribute("montoEscrito", monto);
            req.setAttribute("descripcionEscrita", descripcion);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mostrar(req, resp);
        }
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("csrf", Ventanilla.token(req));
        req.getRequestDispatcher(VISTA).forward(req, resp);
    }
}
