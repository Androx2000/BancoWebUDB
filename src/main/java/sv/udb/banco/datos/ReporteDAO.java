package sv.udb.banco.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas SQL de los reportes administrativos. Cada método devuelve las filas
 * como Object[] (en el mismo orden de las columnas del SELECT).
 */
public class ReporteDAO {

    private static final String CUENTAS =
            "SELECT numero_cuenta, titular, dui, tipo_cuenta, saldo, estado, fecha_apertura "
            + "FROM vw_cuentas WHERE estado = ? ORDER BY numero_cuenta";

    public List<Object[]> cuentasPorEstado(Connection con, String estado) throws SQLException {
        return consultar(con, CUENTAS, estado);
    }

    public List<Object[]> clientesRegistrados(Connection con) throws SQLException {
        return consultar(con,
                "SELECT cl.codigo_cliente, cl.dui, CONCAT(cl.nombres, ' ', cl.apellidos), cl.telefono, "
                + "cl.correo, cl.estado, COUNT(cu.id_cuenta), COALESCE(SUM(cu.saldo), 0), cl.fecha_registro "
                + "FROM cliente cl LEFT JOIN cuenta cu ON cu.id_cliente = cl.id_cliente "
                + "GROUP BY cl.id_cliente ORDER BY cl.codigo_cliente");
    }

    /** Historial (todas las cuentas o una sola si numeroCuenta no es null) en un rango de fechas. */
    public List<Object[]> historial(Connection con, String numeroCuenta, LocalDate desde, LocalDate hasta)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id_transaccion, fecha, numero_cuenta, titular, tipo, monto, saldo_resultante, "
                + "descripcion, cuenta_relacionada, referencia FROM vw_historial_transacciones WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (numeroCuenta != null) {
            sql.append("AND numero_cuenta = ? ");
            params.add(numeroCuenta);
        }
        agregarRango(sql, params, desde, hasta);
        sql.append("ORDER BY fecha, id_transaccion");
        return consultar(con, sql.toString(), params.toArray());
    }

    /** Totales por cuenta de los tipos indicados (depósitos, retiros o transferencias enviadas). */
    public List<Object[]> totalesPorCuenta(Connection con, List<String> tipos, LocalDate desde, LocalDate hasta)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT numero_cuenta, titular, COUNT(*), SUM(monto), MIN(fecha), MAX(fecha) "
                + "FROM vw_historial_transacciones WHERE tipo IN (");
        List<Object> params = new ArrayList<>();
        for (int i = 0; i < tipos.size(); i++) {
            sql.append(i == 0 ? "?" : ", ?");
            params.add(tipos.get(i));
        }
        sql.append(") ");
        agregarRango(sql, params, desde, hasta);
        sql.append("GROUP BY numero_cuenta, titular ORDER BY SUM(monto) DESC");
        return consultar(con, sql.toString(), params.toArray());
    }

    private void agregarRango(StringBuilder sql, List<Object> params, LocalDate desde, LocalDate hasta) {
        if (desde != null) {
            sql.append("AND fecha >= ? ");
            params.add(Timestamp.valueOf(desde.atStartOfDay()));
        }
        if (hasta != null) {
            sql.append("AND fecha < ? ");
            params.add(Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
        }
    }

    private List<Object[]> consultar(Connection con, String sql, Object... params) throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                while (rs.next()) {
                    Object[] fila = new Object[n];
                    for (int i = 0; i < n; i++) {
                        Object v = rs.getObject(i + 1);
                        if (v instanceof Timestamp ts) {
                            v = ts.toLocalDateTime();
                        } else if (v instanceof java.time.LocalDateTime) {
                            // ya viene convertido por el driver
                        } else if (v instanceof Long l) {
                            v = l.intValue();
                        }
                        fila[i] = v;
                    }
                    filas.add(fila);
                }
            }
        }
        return filas;
    }
}
