package sv.udb.banco.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import sv.udb.banco.modelo.Usuario;

/**
 * Acceso al usuario guardado en la sesión HTTP. Un solo lugar para el nombre del atributo.
 */
public final class Sesion {

    /** Nombre del atributo de sesión. En los JSP: ${sessionScope.usuario.nombre} */
    public static final String USUARIO = "usuario";

    private Sesion() { }

    /** Usuario que inició sesión, o null si no hay sesión. No crea sesiones nuevas. */
    public static Usuario usuario(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return sesion == null ? null : (Usuario) sesion.getAttribute(USUARIO);
    }

    /** Página de inicio del rol del usuario, por ejemplo /banco/cajero/index.jsp */
    public static String inicio(HttpServletRequest request, Usuario usuario) {
        return request.getContextPath() + usuario.getRol().getCarpeta() + "/index.jsp";
    }
}
