package sv.udb.banco.datos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.EstadoCuenta;
import sv.udb.banco.modelo.TipoCuenta;

/**
 * Acceso a la tabla cuenta (con los datos del cliente titular por JOIN).
 */
public class CuentaDAO {

    private static final String SELECT_BASE =
            "SELECT cu.id_cuenta, cu.numero_cuenta, cu.tipo_cuenta, cu.saldo, cu.estado, cu.fecha_apertura, "
            + "cl.id_cliente AS cl_id_cliente, cl.codigo_cliente AS cl_codigo_cliente, cl.dui AS cl_dui, "
            + "cl.nombres AS cl_nombres, cl.apellidos AS cl_apellidos, cl.telefono AS cl_telefono, "
            + "cl.correo AS cl_correo, cl.direccion AS cl_direccion, cl.estado AS cl_estado, "
            + "cl.fecha_registro AS cl_fecha_registro "
            + "FROM cuenta cu JOIN cliente cl ON cl.id_cliente = cu.id_cliente ";

    public List<Cuenta> listar(Connection con) throws SQLException {
        return lista(con, SELECT_BASE + "ORDER BY cu.id_cuenta");
    }

    public List<Cuenta> listarPorCliente(Connection con, int idCliente) throws SQLException {
        return lista(con, SELECT_BASE + "WHERE cu.id_cliente = ? ORDER BY cu.id_cuenta", idCliente);
    }

    public Optional<Cuenta> buscarPorNumero(Connection con, String numero) throws SQLException {
        List<Cuenta> l = lista(con, SELECT_BASE + "WHERE cu.numero_cuenta = ?", numero);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    /**
     * Lee la cuenta y BLOQUEA su fila hasta el COMMIT/ROLLBACK (SELECT ... FOR UPDATE).
     * Así dos operaciones simultáneas no pueden leer el mismo saldo y pisarse.
     */
    public Optional<Cuenta> buscarParaActualizar(Connection con, String numero) throws SQLException {
        List<Cuenta> l = lista(con, SELECT_BASE + "WHERE cu.numero_cuenta = ? FOR UPDATE", numero);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    public boolean existeAbiertaDelTipo(Connection con, int idCliente, TipoCuenta tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cuenta WHERE id_cliente = ? AND tipo_cuenta = ? AND estado <> 'Cerrada'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ps.setString(2, tipo.getValorBD());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Correlativo para el número de cuenta (AH-2026-000006). */
    public int siguienteCorrelativo(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(numero_cuenta, '-', -1) AS UNSIGNED)), 0) + 1 FROM cuenta");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insertar(Connection con, Cuenta c) throws SQLException {
        String sql = "INSERT INTO cuenta (numero_cuenta, id_cliente, tipo_cuenta, saldo, estado) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNumero());
            ps.setInt(2, c.getCliente().getId());
            ps.setString(3, c.getTipo().getValorBD());
            ps.setBigDecimal(4, c.getSaldo());
            ps.setString(5, c.getEstado().getValorBD());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    c.setId(llaves.getInt(1));
                }
            }
        }
    }

    public void actualizarSaldo(Connection con, int idCuenta, BigDecimal saldo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE cuenta SET saldo = ? WHERE id_cuenta = ?")) {
            ps.setBigDecimal(1, saldo);
            ps.setInt(2, idCuenta);
            ps.executeUpdate();
        }
    }

    public void actualizarEstado(Connection con, int idCuenta, EstadoCuenta estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE cuenta SET estado = ? WHERE id_cuenta = ?")) {
            ps.setString(1, estado.getValorBD());
            ps.setInt(2, idCuenta);
            ps.executeUpdate();
        }
    }

    private List<Cuenta> lista(Connection con, String sql, Object... params) throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Cuenta mapear(ResultSet rs) throws SQLException {
        Cuenta c = new Cuenta();
        c.setId(rs.getInt("id_cuenta"));
        c.setNumero(rs.getString("numero_cuenta"));
        c.setTipo(TipoCuenta.desdeBD(rs.getString("tipo_cuenta")));
        c.setSaldo(rs.getBigDecimal("saldo"));
        c.setEstado(EstadoCuenta.desdeBD(rs.getString("estado")));
        c.setFechaApertura(rs.getTimestamp("fecha_apertura").toLocalDateTime().toLocalDate());
        c.setCliente(ClienteDAO.mapear(rs, "cl_"));
        return c;
    }
}
