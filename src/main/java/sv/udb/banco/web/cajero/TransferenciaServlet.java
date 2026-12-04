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
 * Transferencia entre dos cuentas cualesquiera, hecha por el cajero a pedido del cliente.
 *
 * <ul>
 *   <li>GET  /cajero/transferencia?origen=... → formulario (el origen puede venir de la búsqueda).</li>
 *   <li>POST /cajero/transferencia → {@link TransaccionServicio#transferir} (Fase 2): ambas cuentas activas,
 *       distintas, saldo suficiente; débito y crédito en la MISMA transacción (o los dos o ninguno).</li>
 * </ul>
 */
@WebServlet(urlPatterns = "/cajero/transferencia")
public class TransferenciaServlet extends HttpServlet {

    private static final Logger LOG = LogManager.getLogger(TransferenciaServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cajero/transferencia.jsp";

    private final TransaccionServicio transaccionServicio = new TransaccionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("origenEscrito", Ventanilla.numeroCuenta(req.getParameter("origen")));
        mostrar(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!Ventanilla.tokenValido(req)) {
            LOG.warn("Transferencia rechazada: token CSRF inválido");
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Usuario cajero = Sesion.usuario(req);
        String origen = Ventanilla.numeroCuenta(req.getParameter("origen"));
        String destino = Ventanilla.numeroCuenta(req.getParameter("destino"));
        String monto = Ventanilla.texto(req.getParameter("monto"));
        String descripcion = Ventanilla.texto(req.getParameter("descripcion"));

        try {
            if (!Ventanilla.FORMATO_CUENTA.matcher(origen).matches()
                    || !Ventanilla.FORMATO_CUENTA.matcher(destino).matches()) {
                throw new BancoException("Escriba números de cuenta válidos (por ejemplo AH-2026-000001).");
            }
            BigDecimal valor = CuentaServicio.leerMonto(monto);
            Movimiento enviada = transaccionServicio.transferir(origen, destino, valor, descripcion);

            LOG.info("Transferencia web {} por cajero={} {} -> {} monto=${}",
                    enviada.getReferencia(), cajero.getUsuario(), origen, destino, enviada.getMonto());
            Ventanilla.flash(req, "ok", String.format("Transferencia %s realizada: $%s de %s a %s.",
                    enviada.getReferencia(), enviada.getMonto().toPlainString(), origen, destino));
            resp.sendRedirect(req.getContextPath() + "/cajero/comprobante?id=" + enviada.getId());
        } catch (BancoException e) {
            Ventanilla.mensaje(req, "error", e.getMessage());
            req.setAttribute("origenEscrito", origen);
            req.setAttribute("destinoEscrito", destino);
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
