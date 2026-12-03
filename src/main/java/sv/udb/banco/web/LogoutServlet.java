package sv.udb.banco.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * POST /logout cierra la sesión. Es POST (botón de formulario) y no un enlace,
 * para que otra página no pueda cerrar la sesión con solo poner una imagen o un link.
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final Logger LOG = LogManager.getLogger(LogoutServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            LOG.info("Cierre de sesión: {}", sesion.getAttribute(Sesion.USUARIO));
            sesion.invalidate();
        }
        borrarCookieDeSesion(request, response);
        response.sendRedirect(request.getContextPath() + "/login?salio");
    }

    /**
     * Tomcat no borra la cookie al invalidar la sesión. Si quedara, la siguiente visita
     * a una página protegida se tomaría como "sesión expirada" en vez de "sesión cerrada".
     */
    private static void borrarCookieDeSesion(HttpServletRequest request, HttpServletResponse response) {
        String nombre = request.getServletContext().getSessionCookieConfig().getName();
        Cookie cookie = new Cookie(nombre == null ? "JSESSIONID" : nombre, "");
        cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}
