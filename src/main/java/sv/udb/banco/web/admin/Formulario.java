package sv.udb.banco.web.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Ayudas de formularios del módulo Administrador: token anti-CSRF y mensajes que sobreviven a una
 * redirección (Post/Redirect/Get). Usa los mismos atributos de sesión que el módulo Cliente.
 */
final class Formulario {

    private static final String CSRF = "csrf";
    private static final String FLASH_TIPO = "flashTipo";
    private static final String FLASH_TEXTO = "flashTexto";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Formulario() { }

    /** Token secreto de la sesión; cada formulario POST lo lleva en un campo oculto. */
    static String token(HttpServletRequest req) {
        HttpSession s = req.getSession();
        String t = (String) s.getAttribute(CSRF);
        if (t == null) {
            byte[] b = new byte[32];
            ALEATORIO.nextBytes(b);
            t = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            s.setAttribute(CSRF, t);
        }
        return t;
    }

    /** true si el token del formulario es el de la sesión (comparación en tiempo constante). */
    static boolean tokenValido(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        String esperado = s == null ? null : (String) s.getAttribute(CSRF);
        String recibido = req.getParameter("csrf");
        if (esperado == null || recibido == null) {
            return false;
        }
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                recibido.getBytes(StandardCharsets.UTF_8));
    }

    static void mensaje(HttpServletRequest req, String tipo, String texto) {
        HttpSession s = req.getSession();
        s.setAttribute(FLASH_TIPO, tipo);
        s.setAttribute(FLASH_TEXTO, texto);
    }

    static void cargarMensaje(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute(FLASH_TEXTO) == null) {
            return;
        }
        req.setAttribute("mensajeTipo", s.getAttribute(FLASH_TIPO));
        req.setAttribute("mensajeTexto", s.getAttribute(FLASH_TEXTO));
        s.removeAttribute(FLASH_TIPO);
        s.removeAttribute(FLASH_TEXTO);
    }
}
