package sv.udb.banco.web.cajero;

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
import sv.udb.banco.servicio.CuentaServicio;
import sv.udb.banco.servicio.TransaccionServicio;

/**
 * GET /cajero/movimientos?cuenta=AH-2026-000001 — consulta de saldo e historial de cualquier cuenta
 * (el cajero atiende a todos los clientes). Lo más reciente aparece primero.
 */
@WebServlet(urlPatterns = "/cajero/movimientos")
public class HistorialServlet extends HttpServlet {

    private final CuentaServicio cuentaServicio = new CuentaServicio();
    private final TransaccionServicio transaccionServicio = new TransaccionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Optional<Cuenta> cuenta = Ventanilla.cargarCuenta(req, cuentaServicio);
        if (cuenta.isPresent()) {
            List<Movimiento> movimientos = new ArrayList<>(transaccionServicio.historialCuenta(cuenta.get()));
            Collections.reverse(movimientos);
            req.setAttribute("filas", movimientos.stream().map(FilaCaja::new).toList());
        }
        Ventanilla.cargarFlash(req);
        req.getRequestDispatcher("/WEB-INF/vistas/cajero/movimientos.jsp").forward(req, resp);
    }
}
