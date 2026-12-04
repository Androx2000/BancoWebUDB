package sv.udb.banco.web.cajero;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.servicio.CuentaNoEncontradaException;
import sv.udb.banco.servicio.CuentaServicio;
import sv.udb.banco.servicio.TransaccionServicio;
import sv.udb.banco.web.Sesion;

/**
 * Retiro en ventanilla.
 *
 * <ul>
 *   <li>GET  /cajero/retiro?cuenta=... → busca la cuenta y muestra titular, estado y saldo.</li>
 *   <li>POST /cajero/retiro → exige el <b>DUI del titular</b> (el cajero lo copia del documento que le
 *       presentan) y luego llama a {@link TransaccionServicio#retirar} (Fase 2): cuenta activa, monto &gt; 0
 *       y saldo suficiente, con commit/rollback.</li>
 * </ul>
 */
@WebServlet(urlPatterns = "/cajero/retiro")
public class RetiroServlet extends HttpServlet {

    private static final Logger LOG = LogManager.getLogger(RetiroServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cajero/retiro.jsp";
    private static final Pattern DUI = Pattern.compile("^\\d{8}-\\d$");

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
            LOG.warn("Retiro rechazado: token CSRF inválido");
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Usuario cajero = Sesion.usuario(req);
        String numero = Ventanilla.numeroCuenta(req.getParameter("cuenta"));
        String dui = Ventanilla.texto(req.getParameter("dui"));
        String monto = Ventanilla.texto(req.getParameter("monto"));
        String descripcion = Ventanilla.texto(req.getParameter("descripcion"));

        try {
            verificarTitular(numero, dui, cajero);
            BigDecimal valor = CuentaServicio.leerMonto(monto);
            Movimiento mov = transaccionServicio.retirar(numero, valor, descripcion);

            LOG.info("Retiro web #{} por cajero={} cuenta={} monto=${}",
                    mov.getId(), cajero.getUsuario(), numero, mov.getMonto());
            Ventanilla.flash(req, "ok", String.format("Retiro realizado: $%s de la cuenta %s. Entregue el efectivo al cliente.",
                    mov.getMonto().toPlainString(), numero));
            resp.sendRedirect(req.getContextPath() + "/cajero/comprobante?id=" + mov.getId());
        } catch (BancoException e) {
            Ventanilla.cargarCuenta(req, cuentaServicio);
            Ventanilla.mensaje(req, "error", e.getMessage());
            req.setAttribute("duiEscrito", dui);
            req.setAttribute("montoEscrito", monto);
            req.setAttribute("descripcionEscrita", descripcion);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mostrar(req, resp);
        }
    }

    /**
     * Identificación del cliente: el DUI presentado debe ser el del titular de la cuenta.
     * Sin esto, cualquiera que supiera un número de cuenta podría retirar dinero en ventanilla.
     */
    private void verificarTitular(String numero, String dui, Usuario cajero) {
        if (!Ventanilla.FORMATO_CUENTA.matcher(numero).matches()) {
            throw new BancoException("Busque primero la cuenta del cliente.");
        }
        if (!DUI.matcher(dui).matches()) {
            throw new BancoException("Escriba el DUI del titular con el formato 00000000-0.");
        }
        Optional<Cuenta> cuenta = cuentaServicio.buscarPorNumero(numero);
        if (cuenta.isEmpty()) {
            throw new CuentaNoEncontradaException(numero);
        }
        if (!dui.equals(cuenta.get().getCliente().getDui())) {
            LOG.warn("Retiro rechazado: DUI no coincide con el titular. cajero={} cuenta={}",
                    cajero.getUsuario(), numero);
            throw new BancoException("El DUI no coincide con el titular de la cuenta. No entregue el dinero.");
        }
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("csrf", Ventanilla.token(req));
        req.getRequestDispatcher(VISTA).forward(req, resp);
    }
}
