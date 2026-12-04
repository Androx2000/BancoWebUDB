package sv.udb.banco.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sv.udb.banco.modelo.Usuario;

/**
 * Consultas de la tabla usuario que necesita el módulo Administrador (listar, crear, activar/desactivar).
 * Está aparte de UsuarioDAO (login) para no tocar ese archivo; reutiliza su mapeo de filas.
 */
public class UsuarioAdminDAO {

    private static final String SELECT_BASE =
            "SELECT id_usuario, usuario, clave_hash, nombre, rol, id_cliente, activo FROM usuario ";

    public List<Usuario> listar(Connection con) throws SQLException {
        return lista(con, SELECT_BASE + "ORDER BY rol, usuario");
    }

    public Optional<Usuario> buscarPorId(Connection con, int id) throws SQLException {
        List<Usuario> l = lista(con, SELECT_BASE + "WHERE id_usuario = ?", id);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    public boolean existeNombre(Connection con, String usuario) throws SQLException {
        return !lista(con, SELECT_BASE + "WHERE usuario = ?", usuario).isEmpty();
    }

    public boolean existeParaCliente(Connection con, int idCliente) throws SQLException {
        return !lista(con, SELECT_BASE + "WHERE id_cliente = ?", idCliente).isEmpty();
    }

    public void insertar(Connection con, Usuario u) throws SQLException {
        String sql = "INSERT INTO usuario (usuario, clave_hash, nombre, rol, id_cliente, activo) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsuario());
            ps.setString(2, u.getClaveHash());
            ps.setString(3, u.getNombre());
            ps.setString(4, u.getRol().getValorBD());
            if (u.getIdCliente() == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, u.getIdCliente());
            }
            ps.setBoolean(6, u.isActivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
            }
        }
    }

    public void cambiarActivo(Connection con, int idUsuario, boolean activo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE usuario SET activo = ? WHERE id_usuario = ?")) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    private List<Usuario> lista(Connection con, String sql, Object... params) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(UsuarioDAO.mapear(rs));
                }
            }
        }
        return lista;
    }
}
