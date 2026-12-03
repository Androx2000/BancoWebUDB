package sv.udb.banco.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.modelo.Rol;
import sv.udb.banco.modelo.Usuario;

import java.io.IOException;

/**
 * Control de acceso. Se ejecuta ANTES que cualquier JSP o servlet de las rutas protegidas:
 * <ul>
 *   <li>Sin sesión: redirige al login.</li>
 *   <li>Con sesión pero de otro rol: responde 403 (prohibido).</li>
 *   <li>Permitido: deja pasar y pide al navegador no guardar la página en caché.</li>
 * </ul>
 * Los servlets de cada rol deben mapearse dentro de su carpeta (por ejemplo
 * {@code @WebServlet("/cajero/deposito")}) para quedar protegidos por este filtro.
 */
@WebFilter(urlPatterns = {"/admin/*", "/cajero/*", "/cliente/*", "/estado"})
public class SeguridadFilter extends HttpFilter {

    private static final Logger LOG = LogManager.getLogger(SeguridadFilter.class);

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        Usuario usuario = Sesion.usuario(request);
        if (usuario == null) {
            // Si el navegador mandó un id de sesión que ya no es válido, la sesión expiró.
            boolean expiro = request.getRequestedSessionId() != null && !request.isRequestedSessionIdValid();
            response.sendRedirect(request.getContextPath() + "/login" + (expiro ? "?expiro" : ""));
            return;
        }

        Rol requerido = rolRequerido(request.getServletPath());
        if (usuario.getRol() != requerido) {
            LOG.warn("Acceso denegado: {} intentó abrir {}", usuario, request.getRequestURI());
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Sin caché: después de cerrar sesión, el botón "Atrás" no debe mostrar datos del usuario.
        response.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }

    /** Rol que puede abrir la ruta. /estado es de diagnóstico: solo el administrador. */
    private static Rol rolRequerido(String ruta) {
        for (Rol rol : Rol.values()) {
            if (ruta.equals(rol.getCarpeta()) || ruta.startsWith(rol.getCarpeta() + "/")) {
                return rol;
            }
        }
        return Rol.ADMINISTRADOR;
    }
}
