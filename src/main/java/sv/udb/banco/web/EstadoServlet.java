package sv.udb.banco.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sv.udb.banco.datos.DatosException;
import sv.udb.banco.servicio.ClienteServicio;
import sv.udb.banco.servicio.CuentaServicio;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet de diagnóstico: confirma que Tomcat carga los servlets y que la lógica
 * de la Fase 2 (servicios y DAO) llega a MySQL. Responde en GET /estado.
 * Solo lo puede abrir el administrador (ver SeguridadFilter).
 */
@WebServlet("/estado")
public class EstadoServlet extends HttpServlet {

    private final ClienteServicio clientes = new ClienteServicio();
    private final CuentaServicio cuentas = new CuentaServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("OK: el servlet está funcionando.");
        try {
            out.println("MySQL OK: " + clientes.listar().size() + " clientes y "
                    + cuentas.listar().size() + " cuentas.");
        } catch (DatosException e) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            out.println("MySQL ERROR: " + e.getMessage());
        }
    }
}
