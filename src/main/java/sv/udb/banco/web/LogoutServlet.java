package sv.udb.banco.web;

import jakarta.servlet.annotation.WebServlet;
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
        response.sendRedirect(request.getContextPath() + "/login?salio");
    }
}
