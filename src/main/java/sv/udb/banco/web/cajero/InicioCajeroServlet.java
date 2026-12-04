package sv.udb.banco.web.cajero;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.modelo.TipoMovimiento;
import sv.udb.banco.servicio.TransaccionServicio;

/**
 * GET /cajero/inicio — panel del cajero: accesos rápidos y resumen de los movimientos de hoy
 * (total depositado, total retirado y número de transferencias).
 */
@WebServlet(urlPatterns = "/cajero/inicio")
public class InicioCajeroServlet extends HttpServlet {

    /** Cuántos movimientos recientes se muestran en el panel. */
    private static final int RECIENTES = 10;

    private final TransaccionServicio transaccionServicio = new TransaccionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate hoy = LocalDate.now();
        List<Movimiento> deHoy = transaccionServicio.buscarMovimientos(null, null, hoy, hoy);

        req.setAttribute("totalDepositos", total(deHoy, TipoMovimiento.DEPOSITO));
        req.setAttribute("totalRetiros", total(deHoy, TipoMovimiento.RETIRO));
        req.setAttribute("numTransferencias",
                deHoy.stream().filter(m -> m.getTipo() == TipoMovimiento.TRANSFERENCIA_ENVIADA).count());
        req.setAttribute("numMovimientos", deHoy.size());
        req.setAttribute("recientes", deHoy.stream()
                .sorted(Comparator.comparing(Movimiento::getFecha).thenComparing(Movimiento::getId).reversed())
                .limit(RECIENTES)
                .map(FilaCaja::new)
                .toList());

        Ventanilla.cargarFlash(req);
        req.getRequestDispatcher("/WEB-INF/vistas/cajero/inicio.jsp").forward(req, resp);
    }

    private static BigDecimal total(List<Movimiento> movimientos, TipoMovimiento tipo) {
        return movimientos.stream()
                .filter(m -> m.getTipo() == tipo)
                .map(Movimiento::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
