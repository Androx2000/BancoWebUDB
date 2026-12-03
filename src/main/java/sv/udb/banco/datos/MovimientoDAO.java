package sv.udb.banco.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sv.udb.banco.modelo.Movimiento;
import sv.udb.banco.modelo.TipoMovimiento;

/**
 * Acceso a la tabla transaccion (historial de movimientos).
 */
public class MovimientoDAO {

    private static final String SELECT_BASE =
            "SELECT t.*, cu.numero_cuenta, CONCAT(cl.nombres, ' ', cl.apellidos) AS titular, "
            + "rel.numero_cuenta AS cuenta_relacionada "
            + "FROM transaccion t "
            + "JOIN cuenta cu ON cu.id_cuenta = t.id_cuenta "
            + "JOIN cliente cl ON cl.id_cliente = cu.id_cliente "
            + "LEFT JOIN cuenta rel ON rel.id_cuenta = t.id_cuenta_relacionada ";

    public void insertar(Connection con, Movimiento m) throws SQLException {
        String sql = "INSERT INTO transaccion (id_cuenta, tipo, monto, saldo_resultante, descripcion, "
                + "id_cuenta_relacionada, referencia, fecha) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getIdCuenta());
            ps.setString(2, m.getTipo().getValorBD());
            ps.setBigDecimal(3, m.getMonto());
            ps.setBigDecimal(4, m.getSaldoResultante());
            ps.setString(5, m.getDescripcion());
            if (m.getIdCuentaRelacionada() == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, m.getIdCuentaRelacionada());
            }
            ps.setString(7, m.getReferencia());
            ps.setTimestamp(8, Timestamp.valueOf(m.getFecha()));
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    m.setId(llaves.getInt(1));
                }
            }
        }
    }

    /** Todos los movimientos de una cuenta en orden cronológico (estado de cuenta). */
    public List<Movimiento> listarPorCuenta(Connection con, int idCuenta) throws SQLException {
        return lista(con, SELECT_BASE + "WHERE t.id_cuenta = ? ORDER BY t.fecha, t.id_transaccion", idCuenta);
    }

    public Optional<Movimiento> buscarPorId(Connection con, int id) throws SQLException {
        List<Movimiento> l = lista(con, SELECT_BASE + "WHERE t.id_transaccion = ?", id);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    /**
     * Historial general con filtros opcionales (null = sin filtro).
     * @param texto número de cuenta, nombre del titular o referencia
     */
    public List<Movimiento> buscar(Connection con, String texto, TipoMovimiento tipo,
                                   LocalDate desde, LocalDate hasta) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append("AND (cu.numero_cuenta LIKE ? OR CONCAT(cl.nombres, ' ', cl.apellidos) LIKE ? "
                    + "OR cl.dui LIKE ? OR t.referencia LIKE ?) ");
            String like = "%" + texto.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (tipo != null) {
            sql.append("AND t.tipo = ? ");
            params.add(tipo.getValorBD());
        }
        if (desde != null) {
            sql.append("AND t.fecha >= ? ");
            params.add(Timestamp.valueOf(desde.atStartOfDay()));
        }
        if (hasta != null) {
            sql.append("AND t.fecha < ? ");
            params.add(Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
        }
        sql.append("ORDER BY t.fecha DESC, t.id_transaccion DESC");
        return lista(con, sql.toString(), params.toArray());
    }

    /** Referencia correlativa para enlazar las dos filas de una transferencia: TRF-000003. */
    public String siguienteReferencia(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(referencia, 5) AS UNSIGNED)), 0) + 1 "
                + "FROM transaccion WHERE referencia LIKE 'TRF-%'");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("TRF-%06d", rs.getInt(1));
        }
    }

    private List<Movimiento> lista(Connection con, String sql, Object... params) throws SQLException {
        List<Movimiento> lista = new ArrayList<>();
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

    private Movimiento mapear(ResultSet rs) throws SQLException {
        Movimiento m = new Movimiento();
        m.setId(rs.getInt("id_transaccion"));
        m.setIdCuenta(rs.getInt("id_cuenta"));
        m.setNumeroCuenta(rs.getString("numero_cuenta"));
        m.setTitular(rs.getString("titular"));
        m.setTipo(TipoMovimiento.desdeBD(rs.getString("tipo")));
        m.setMonto(rs.getBigDecimal("monto"));
        m.setSaldoResultante(rs.getBigDecimal("saldo_resultante"));
        m.setDescripcion(rs.getString("descripcion"));
        int rel = rs.getInt("id_cuenta_relacionada");
        m.setIdCuentaRelacionada(rs.wasNull() ? null : rel);
        m.setCuentaRelacionada(rs.getString("cuenta_relacionada"));
        m.setReferencia(rs.getString("referencia"));
        m.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
        return m;
    }
}
