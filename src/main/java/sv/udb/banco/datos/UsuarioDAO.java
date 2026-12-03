package sv.udb.banco.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import sv.udb.banco.modelo.EstadoCliente;
import sv.udb.banco.modelo.Rol;
import sv.udb.banco.modelo.Usuario;

/**
 * Acceso a la tabla usuario con JDBC (PreparedStatement en todas las consultas).
 */
public class UsuarioDAO {

    /** Usuario encontrado más el estado de su cliente (null si no es rol Cliente). */
    public record Resultado(Usuario usuario, EstadoCliente estadoCliente) { }

    public Optional<Resultado> buscarPorUsuario(Connection con, String usuario) throws SQLException {
        String sql = "SELECT u.*, c.estado AS estado_cliente FROM usuario u "
                + "LEFT JOIN cliente c ON c.id_cliente = u.id_cliente WHERE u.usuario = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                String estado = rs.getString("estado_cliente");
                return Optional.of(new Resultado(mapear(rs),
                        estado == null ? null : EstadoCliente.desdeBD(estado)));
            }
        }
    }

    static Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setUsuario(rs.getString("usuario"));
        u.setClaveHash(rs.getString("clave_hash"));
        u.setNombre(rs.getString("nombre"));
        u.setRol(Rol.desdeBD(rs.getString("rol")));
        u.setIdCliente(rs.getObject("id_cliente", Integer.class));
        u.setActivo(rs.getBoolean("activo"));
        return u;
    }
}
