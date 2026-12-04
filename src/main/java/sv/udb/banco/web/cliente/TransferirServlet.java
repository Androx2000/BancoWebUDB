package sv.udb.banco.web.cliente;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.servicio.CuentaServicio;
import sv.udb.banco.servicio.TransaccionServicio;
import sv.udb.banco.web.Sesion;

/**
 * Transferencia entre cuentas.
 *
 * <ul>
 *   <li>GET  /cliente/transferir → formulario con las cuentas ACTIVAS del cliente como origen.</li>
 *   <li>POST /cliente/transferir → valida y ejecuta la transferencia con la misma lógica de la Fase 2
 *       ({@link TransaccionServicio#transferir}), que ya hace el commit/rollback y las reglas de negocio.</li>
 * </ul>
 * Después de una transferencia correcta se REDIRIGE (Post/Redirect/Get): si el cliente recarga la
 * página con F5, el navegador no vuelve a enviar el formulario ni duplica el dinero.
 */
@WebServlet(urlPatterns = "/cliente/transferir")
public class TransferirServlet extends HttpServlet {

    private static final Logger LOG = LogManager.getLogger(TransferirServlet.class);
    private static final Pattern FORMATO_CUENTA = Pattern.compile("^[A-Z]{2}-[0-9]{4}-[0-9]{6}$");

    private final CuentaServicio cuentaServicio = new CuentaServicio();
    private final TransaccionServicio transaccionServicio = new TransaccionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario u = Sesion.usuario(req);
        String origen = req.getParameter("origen");         // viene del botón "Transferir" de Mis cuentas
        if (origen != null && AccesoCuentas.propia(u, origen, cuentaServicio).isPresent()) {
            req.setAttribute("origenElegido", origen.trim().toUpperCase());
        }
        mostrarFormulario(req, resp, u);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!Formulario.tokenValido(req)) {                     // defensa CSRF
            LOG.warn("Transferencia rechazada: token CSRF inválido");
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Usuario u = Sesion.usuario(req);
        String origen = limpiar(req.getParameter("origen"));
        String destino = limpiar(req.getParameter("destino"));
        String monto = req.getParameter("monto");
        String descripcion = req.getParameter("descripcion");

        // La cuenta origen DEBE ser del cliente. El <select> solo ofrece las suyas,
        // pero la petición se puede alterar a mano; por eso se vuelve a comprobar aquí.
        Optional<Cuenta> cuentaOrigen = AccesoCuentas.propia(u, origen, cuentaServicio);
        if (cuentaOrigen.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            if (!FORMATO_CUENTA.matcher(destino).matches()) {
                throw new BancoException("Escriba un número de cuenta destino válido (por ejemplo AH-2026-000001).");
            }
            BigDecimal valor = CuentaServicio.leerMonto(monto);
            Movimiento enviada = transaccionServicio.transferir(origen, destino, valor, descripcion);

            LOG.info("Transferencia web {} por usuario={}", enviada.getReferencia(), u.getUsuario());
            Formulario.mensaje(req, "ok", String.format(
                    "Transferencia %s realizada: $%s de %s a %s. Su nuevo saldo es $%s.",
                    enviada.getReferencia(), enviada.getMonto().toPlainString(), origen, destino,
                    enviada.getSaldoResultante().toPlainString()));
            resp.sendRedirect(req.getContextPath() + "/cliente/movimientos?cuenta=" + origen);
        } catch (BancoException e) {
            // Regla de negocio incumplida: se vuelve a mostrar el formulario con el mensaje y lo escrito.
            req.setAttribute("mensajeTipo", "error");
            req.setAttribute("mensajeTexto", e.getMessage());
            req.setAttribute("origenElegido", origen);
            req.setAttribute("destinoEscrito", destino);
            req.setAttribute("montoEscrito", monto == null ? "" : monto.trim());
            req.setAttribute("descripcionEscrita", descripcion == null ? "" : descripcion.trim());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mostrarFormulario(req, resp, u);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Usuario u)
            throws ServletException, IOException {
        List<Cuenta> activas = AccesoCuentas.deUsuario(u, cuentaServicio).stream()
                .filter(Cuenta::estaActiva)
                .toList();
        req.setAttribute("cuentasOrigen", activas);
        req.setAttribute("csrf", Formulario.token(req));
        req.getRequestDispatcher("/WEB-INF/vistas/cliente/transferir.jsp").forward(req, resp);
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }
}
