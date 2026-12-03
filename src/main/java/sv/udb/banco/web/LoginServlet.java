package sv.udb.banco.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sv.udb.banco.datos.DatosException;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.servicio.UsuarioServicio;

import java.io.IOException;

/**
 * GET /login muestra el formulario; POST /login valida usuario y clave.
 * Si son correctos guarda el usuario en la sesión y lo manda a la página de su rol.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/login.jsp";

    private final UsuarioServicio usuarios = new UsuarioServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario actual = Sesion.usuario(request);
        if (actual != null) {
            // Ya inició sesión: no tiene sentido mostrarle el login otra vez.
            response.sendRedirect(Sesion.inicio(request, actual));
            return;
        }
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombre = request.getParameter("usuario");
        try {
            Usuario usuario = usuarios.autenticar(nombre, request.getParameter("clave"));

            // Se descarta la sesión anterior y se crea una nueva con otro id,
            // para que nadie pueda reutilizar un id de sesión obtenido antes del login.
            HttpSession anterior = request.getSession(false);
            if (anterior != null) {
                anterior.invalidate();
            }
            request.getSession(true).setAttribute(Sesion.USUARIO, usuario);

            // Redirección (no forward): el navegador queda en la página del rol
            // y si recarga no vuelve a enviar el formulario.
            response.sendRedirect(Sesion.inicio(request, usuario));
        } catch (BancoException | DatosException e) {
            request.setAttribute("error", e instanceof DatosException
                    ? "El sistema no está disponible en este momento. Intente más tarde."
                    : e.getMessage());
            request.setAttribute("usuarioEscrito", nombre);
            request.getRequestDispatcher(VISTA).forward(request, response);
        }
    }
}
