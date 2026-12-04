package sv.udb.banco.web.cliente;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.servicio.CuentaServicio;
import sv.udb.banco.servicio.TransaccionServicio;
import sv.udb.banco.web.Sesion;

/**
 * GET /cliente/movimientos?cuenta=AH-2026-000001 — historial de una cuenta del cliente.
 * Sin el parámetro muestra la primera cuenta del cliente.
 */
@WebServlet(urlPatterns = "/cliente/movimientos")
public class MovimientosServlet extends HttpServlet {

    private final CuentaServicio cuentaServicio = new CuentaServicio();
    private final TransaccionServicio transaccionServicio = new TransaccionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario u = Sesion.usuario(req);
        List<Cuenta> propias = AccesoCuentas.deUsuario(u, cuentaServicio);

        Formulario.cargarMensaje(req);
        req.setAttribute("cuentas", propias);
        req.setAttribute("csrf", Formulario.token(req));

        if (propias.isEmpty()) {                            // cliente sin cuentas todavía
            req.getRequestDispatcher("/WEB-INF/vistas/cliente/movimientos.jsp").forward(req, resp);
            return;
        }

        String pedida = req.getParameter("cuenta");
        Cuenta elegida;
        if (pedida == null || pedida.isBlank()) {
            elegida = propias.get(0);
        } else {
            Optional<Cuenta> propia = AccesoCuentas.propia(u, pedida, cuentaServicio);
            if (propia.isEmpty()) {                         // no existe o es de otro cliente: misma respuesta
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            elegida = propia.get();
        }

        // El historial viene en orden cronológico; el cliente quiere ver lo más reciente primero.
        List<Movimiento> movimientos = new ArrayList<>(transaccionServicio.historialCuenta(elegida));
        Collections.reverse(movimientos);
        List<FilaMovimiento> filas = movimientos.stream().map(FilaMovimiento::new).toList();

        req.setAttribute("cuenta", elegida);
        req.setAttribute("filas", filas);
        req.getRequestDispatcher("/WEB-INF/vistas/cliente/movimientos.jsp").forward(req, resp);
    }
}
