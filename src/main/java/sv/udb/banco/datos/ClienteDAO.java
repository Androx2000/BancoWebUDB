package sv.udb.banco.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sv.udb.banco.modelo.Cliente;
import sv.udb.banco.modelo.EstadoCliente;

/**
 * Acceso a la tabla cliente con JDBC (PreparedStatement en todas las consultas).
 */
public class ClienteDAO {

    public List<Cliente> listar(Connection con) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM cliente ORDER BY id_cliente");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Optional<Cliente> buscarPorDui(Connection con, String dui) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM cliente WHERE dui = ?")) {
            ps.setString(1, dui);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    /** Código correlativo CLI-0001, CLI-0002... */
    public String siguienteCodigo(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo_cliente, 5) AS UNSIGNED)), 0) + 1 FROM cliente");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("CLI-%04d", rs.getInt(1));
        }
    }

    public void insertar(Connection con, Cliente c) throws SQLException {
        String sql = "INSERT INTO cliente (codigo_cliente, dui, nombres, apellidos, telefono, correo, direccion, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getDui());
            ps.setString(3, c.getNombres());
            ps.setString(4, c.getApellidos());
            ps.setString(5, vacioANull(c.getTelefono()));
            ps.setString(6, vacioANull(c.getCorreo()));
            ps.setString(7, vacioANull(c.getDireccion()));
            ps.setString(8, c.getEstado().getValorBD());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    c.setId(llaves.getInt(1));
                }
            }
        }
    }

    public void actualizar(Connection con, Cliente c) throws SQLException {
        String sql = "UPDATE cliente SET nombres = ?, apellidos = ?, telefono = ?, correo = ?, "
                + "direccion = ?, estado = ? WHERE id_cliente = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombres());
            ps.setString(2, c.getApellidos());
            ps.setString(3, vacioANull(c.getTelefono()));
            ps.setString(4, vacioANull(c.getCorreo()));
            ps.setString(5, vacioANull(c.getDireccion()));
            ps.setString(6, c.getEstado().getValorBD());
            ps.setInt(7, c.getId());
            ps.executeUpdate();
        }
    }

    /** Convierte la fila actual en un Cliente. Lo usa también CuentaDAO (columnas con prefijo cl_). */
    static Cliente mapear(ResultSet rs) throws SQLException {
        return mapear(rs, "");
    }

    static Cliente mapear(ResultSet rs, String prefijo) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt(prefijo + "id_cliente"));
        c.setCodigo(rs.getString(prefijo + "codigo_cliente"));
        c.setDui(rs.getString(prefijo + "dui"));
        c.setNombres(rs.getString(prefijo + "nombres"));
        c.setApellidos(rs.getString(prefijo + "apellidos"));
        c.setTelefono(nullAVacio(rs.getString(prefijo + "telefono")));
        c.setCorreo(nullAVacio(rs.getString(prefijo + "correo")));
        c.setDireccion(nullAVacio(rs.getString(prefijo + "direccion")));
        c.setEstado(EstadoCliente.desdeBD(rs.getString(prefijo + "estado")));
        c.setFechaRegistro(rs.getTimestamp(prefijo + "fecha_registro").toLocalDateTime().toLocalDate());
        return c;
    }

    private static String vacioANull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    private static String nullAVacio(String s) {
        return s == null ? "" : s;
    }
}
