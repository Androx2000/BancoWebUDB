package sv.udb.banco.web.cajero;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Pattern;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.servicio.CuentaServicio;

/**
 * Ayudas comunes de las pantallas del Cajero (Yesenia).
 *
 * <ul>
 *   <li>Token anti-CSRF: cada formulario POST lleva un campo oculto con un secreto de la sesión.</li>
 *   <li>Mensajes "flash": sobreviven a una redirección (patrón Post/Redirect/Get).</li>
 *   <li>Lectura del número de cuenta que escribe el cajero.</li>
 * </ul>
 * Usa los mismos nombres de atributo de sesión que el módulo Cliente, así que el token es el mismo
 * para toda la sesión.
 */
final class Ventanilla {

    /** Formato del número de cuenta generado por CuentaServicio: AH-2026-000001 / CC-2026-000002. */
    static final Pattern FORMATO_CUENTA = Pattern.compile("^[A-Z]{2}-[0-9]{4}-[0-9]{6}$");

    private static final String CSRF = "csrf";
    private static final String FLASH_TIPO = "flashTipo";
    private static final String FLASH_TEXTO = "flashTexto";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Ventanilla() { }

    /** Token secreto de la sesión (se crea la primera vez). */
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

    /** true si el formulario trae el token de la sesión (comparación en tiempo constante). */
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

    /** Guarda un mensaje ("ok" o "error") para la página a la que se redirige. */
    static void flash(HttpServletRequest req, String tipo, String texto) {
        HttpSession s = req.getSession();
        s.setAttribute(FLASH_TIPO, tipo);
        s.setAttribute(FLASH_TEXTO, texto);
    }

    /** Pasa el mensaje flash (si hay) a la petición actual y lo borra de la sesión. */
    static void cargarFlash(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute(FLASH_TEXTO) == null) {
            return;
        }
        req.setAttribute("mensajeTipo", s.getAttribute(FLASH_TIPO));
        req.setAttribute("mensajeTexto", s.getAttribute(FLASH_TEXTO));
        s.removeAttribute(FLASH_TIPO);
        s.removeAttribute(FLASH_TEXTO);
    }

    /** Mensaje para la página que se muestra ahora mismo (sin redirección). */
    static void mensaje(HttpServletRequest req, String tipo, String texto) {
        req.setAttribute("mensajeTipo", tipo);
        req.setAttribute("mensajeTexto", texto);
    }

    /** Número de cuenta escrito por el cajero, sin espacios y en mayúsculas ("" si no hay). */
    static String numeroCuenta(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }

    /**
     * Busca la cuenta del parámetro {@code cuenta} y la deja en el atributo "cuenta" para la JSP.
     * Si el número no tiene formato válido o no existe, deja un mensaje de error.
     *
     * @return la cuenta, o vacío si no se pidió ninguna o no se encontró
     */
    static Optional<Cuenta> cargarCuenta(HttpServletRequest req, CuentaServicio servicio) {
        String numero = numeroCuenta(req.getParameter("cuenta"));
        req.setAttribute("cuentaEscrita", numero);
        if (numero.isEmpty()) {
            return Optional.empty();
        }
        if (!FORMATO_CUENTA.matcher(numero).matches()) {
            mensaje(req, "error", "El número de cuenta debe tener el formato AH-2026-000001.");
            return Optional.empty();
        }
        Optional<Cuenta> cuenta = servicio.buscarPorNumero(numero);
        if (cuenta.isEmpty()) {
            mensaje(req, "error", "No existe la cuenta " + numero + ".");
        } else {
            req.setAttribute("cuenta", cuenta.get());
        }
        return cuenta;
    }

    static String texto(String s) {
        return s == null ? "" : s.trim();
    }
}
