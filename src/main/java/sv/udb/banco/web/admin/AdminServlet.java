package sv.udb.banco.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.function.Supplier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.datos.DatosException;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.web.Sesion;

/**
 * Base de los servlets del módulo Administrador (Blanca). Centraliza lo repetido:
 * leer parámetros, validar el token CSRF, mostrar la vista y manejar las excepciones
 * (BancoException = mensaje para el usuario; DatosException/otras = mensaje genérico + log).
 */
abstract class AdminServlet extends HttpServlet {

    protected final Logger log = LogManager.getLogger(getClass());

    /** Parámetro sin espacios en los extremos ("" si no vino). */
    protected String p(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    /** Nombre de usuario del administrador en sesión (para el log). */
    protected String quien(HttpServletRequest req) {
        return String.valueOf(Sesion.usuario(req));
    }

    /**
     * Todo POST debe traer el token CSRF de la sesión. Si no coincide responde 403 y devuelve false.
     */
    protected boolean csrfOk(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (Formulario.tokenValido(req)) {
            return true;
        }
        log.warn("POST sin token CSRF válido en {} por {}", req.getServletPath(), quien(req));
        res.sendError(HttpServletResponse.SC_FORBIDDEN);
        return false;
    }

    /** Muestra un JSP de WEB-INF/vistas/admin/. */
    protected void mostrar(HttpServletRequest req, HttpServletResponse res, String vista, String titulo, String menu)
            throws ServletException, IOException {
        Formulario.cargarMensaje(req);
        req.setAttribute("titulo", titulo);
        req.setAttribute("menu", menu);
        req.setAttribute("csrf", Formulario.token(req));
        req.getRequestDispatcher("/WEB-INF/vistas/admin/" + vista + ".jsp").forward(req, res);
    }

    /** Guarda un mensaje de éxito y redirige (Post/Redirect/Get: refrescar no repite la operación). */
    protected void exito(HttpServletRequest req, HttpServletResponse res, String texto, String ruta) throws IOException {
        Formulario.mensaje(req, "ok", texto);
        res.sendRedirect(req.getContextPath() + ruta);
    }

    /**
     * Ejecuta una acción de negocio. Si falla deja el mensaje en el atributo "mensajeError" y devuelve null.
     */
    protected <T> T ejecutar(HttpServletRequest req, Supplier<T> accion) {
        try {
            return accion.get();
        } catch (BancoException ex) {
            req.setAttribute("mensajeError", ex.getMessage());
        } catch (DatosException ex) {
            req.setAttribute("mensajeError", "No se pudo completar la operación por un error de base de datos. "
                    + "Verifique que MySQL esté en ejecución e intente de nuevo.");
        } catch (RuntimeException ex) {
            log.error("Error inesperado en {}", req.getServletPath(), ex);
            req.setAttribute("mensajeError", "Ocurrió un error inesperado. El detalle quedó registrado en el log.");
        }
        return null;
    }
}
