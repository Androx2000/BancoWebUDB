package sv.udb.banco.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import sv.udb.banco.modelo.Cliente;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.EstadoCliente;
import sv.udb.banco.modelo.EstadoCuenta;
import sv.udb.banco.modelo.TipoCuenta;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.servicio.ClienteServicio;
import sv.udb.banco.servicio.CuentaServicio;

/**
 * /admin/cuentas — consultar cuentas, abrir una cuenta a un cliente activo y cambiar su estado
 * (Activa / Bloqueada / Cerrada). Las reglas (saldo mínimo, cerrar solo con saldo $0) las aplica
 * CuentaServicio, igual que en la versión Desktop.
 */
@WebServlet("/admin/cuentas")
public class CuentasServlet extends AdminServlet {

    private final CuentaServicio cuentaServicio = new CuentaServicio();
    private final ClienteServicio clienteServicio = new ClienteServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("duiSeleccionado", p(req, "dui"));
        listar(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!csrfOk(req, res)) {
            return;
        }
        if ("estado".equals(p(req, "accion"))) {
            String numero = p(req, "numero");
            String estadoTxt = p(req, "estado");
            String resultado = ejecutar(req, () -> {
                Cuenta c = cuentaServicio.buscarPorNumero(numero).orElseThrow(
                        () -> new BancoException("La cuenta " + numero + " no existe."));
                EstadoCuenta nuevo;
                try {
                    nuevo = EstadoCuenta.desdeBD(estadoTxt);
                } catch (IllegalArgumentException e) {
                    throw new BancoException("Estado de cuenta no válido.");
                }
                cuentaServicio.cambiarEstado(c, nuevo);
                log.info("Cuenta {} cambiada a {} por {}", numero, nuevo, quien(req));
                return "La cuenta " + numero + " ahora está " + nuevo + ".";
            });
            if (resultado != null) {
                exito(req, res, resultado, "/admin/cuentas");
                return;
            }
        } else {
            String dui = p(req, "dui");
            String tipoTxt = p(req, "tipo");
            String monto = p(req, "monto");
            Cuenta nueva = ejecutar(req, () -> {
                Cliente c = clienteServicio.buscarPorDui(dui).orElseThrow(
                        () -> new BancoException("Seleccione un cliente válido."));
                TipoCuenta tipo;
                try {
                    tipo = TipoCuenta.valueOf(tipoTxt);
                } catch (IllegalArgumentException e) {
                    throw new BancoException("Seleccione el tipo de cuenta.");
                }
                return cuentaServicio.abrirCuenta(c, tipo, CuentaServicio.leerMonto(monto));
            });
            if (nueva != null) {
                log.info("Cuenta {} abierta por {}", nueva.getNumero(), quien(req));
                exito(req, res, "Cuenta abierta: " + nueva.getNumero() + " con saldo inicial "
                        + NumberFormat.getCurrencyInstance(Locale.US).format(nueva.getSaldo()) + ".", "/admin/cuentas");
                return;
            }
            req.setAttribute("duiSeleccionado", dui);
            req.setAttribute("tipoSeleccionado", tipoTxt);
            req.setAttribute("montoIngresado", monto);
        }
        listar(req, res);
    }

    private void listar(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String q = p(req, "q");
        List<Cuenta> cuentas = ejecutar(req, () -> cuentaServicio.buscar(q));
        List<Cliente> clientes = ejecutar(req, clienteServicio::listar);
        req.setAttribute("q", q);
        req.setAttribute("cuentas", cuentas == null ? List.of() : cuentas);
        req.setAttribute("clientesActivos", clientes == null ? List.of()
                : clientes.stream().filter(c -> c.getEstado() == EstadoCliente.ACTIVO).toList());
        req.setAttribute("tipos", TipoCuenta.values());
        req.setAttribute("estados", EstadoCuenta.values());
        mostrar(req, res, "cuentas", "Cuentas", "cuentas");
    }
}
