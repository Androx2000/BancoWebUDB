package sv.udb.banco.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import sv.udb.banco.modelo.Rol;
import sv.udb.banco.modelo.Usuario;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.servicio.UsuarioAdminServicio;
import sv.udb.banco.web.Sesion;

/** /admin/usuarios — crear usuarios (con su rol) y activar/desactivar los existentes. */
@WebServlet("/admin/usuarios")
public class UsuariosServlet extends AdminServlet {

    private final UsuarioAdminServicio servicio = new UsuarioAdminServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        listar(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!csrfOk(req, res)) {
            return;
        }
        String resultado;
        if ("estado".equals(p(req, "accion"))) {
            String idTxt = p(req, "id");
            boolean activar = "true".equals(p(req, "activo"));
            resultado = ejecutar(req, () -> {
                int id;
                try {
                    id = Integer.parseInt(idTxt);
                } catch (NumberFormatException e) {
                    throw new BancoException("Usuario no válido.");
                }
                servicio.cambiarActivo(id, activar, Sesion.usuario(req).getUsuario());
                return "Usuario " + (activar ? "activado" : "desactivado") + ".";
            });
        } else {
            String nombreUsuario = p(req, "usuario");
            String nombre = p(req, "nombre");
            String rolTxt = p(req, "rol");
            String dui = p(req, "dui");
            String clave = req.getParameter("clave");          // las claves no se recortan
            String confirmar = req.getParameter("confirmar");
            resultado = ejecutar(req, () -> {
                Rol rol;
                try {
                    rol = Rol.desdeBD(rolTxt);
                } catch (IllegalArgumentException e) {
                    throw new BancoException("Seleccione el rol.");
                }
                Usuario u = servicio.crear(nombreUsuario, nombre, rol, dui, clave, confirmar);
                return "Usuario creado: " + u.getUsuario() + " (" + u.getRol() + ").";
            });
            if (resultado == null) {      // se devuelve lo escrito, menos las claves
                req.setAttribute("fUsuario", nombreUsuario);
                req.setAttribute("fNombre", nombre);
                req.setAttribute("fRol", rolTxt);
                req.setAttribute("fDui", dui);
            }
        }
        if (resultado != null) {
            exito(req, res, resultado, "/admin/usuarios");
            return;
        }
        listar(req, res);
    }

    private void listar(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        List<Usuario> usuarios = ejecutar(req, servicio::listar);
        req.setAttribute("usuarios", usuarios == null ? List.of() : usuarios);
        req.setAttribute("roles", Rol.values());
        mostrar(req, res, "usuarios", "Usuarios", "usuarios");
    }
}
