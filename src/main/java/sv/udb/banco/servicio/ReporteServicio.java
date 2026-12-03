package sv.udb.banco.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sv.udb.banco.datos.BaseDatos;
import sv.udb.banco.datos.ReporteDAO;
import sv.udb.banco.modelo.Reporte;

/**
 * Reportes administrativos del sistema bancario.
 */
public class ReporteServicio {

    private static final Logger LOG = LogManager.getLogger(ReporteServicio.class);

    /** Reportes disponibles (en el orden en que aparecen en la pantalla). */
    public enum TipoReporte {
        CUENTAS_ACTIVAS("Cuentas activas", false, false),
        CUENTAS_BLOQUEADAS("Cuentas bloqueadas", false, false),
        CLIENTES_REGISTRADOS("Clientes registrados", false, false),
        HISTORIAL_TRANSACCIONES("Historial de transacciones", true, false),
        TRANSACCIONES_POR_CUENTA("Transacciones por cuenta", true, true),
        TOTAL_DEPOSITADO("Total depositado", true, false),
        TOTAL_RETIRADO("Total retirado", true, false),
        TOTAL_TRANSFERIDO("Total transferido", true, false);

        private final String nombre;
        private final boolean usaFechas;
        private final boolean usaCuenta;

        TipoReporte(String nombre, boolean usaFechas, boolean usaCuenta) {
            this.nombre = nombre;
            this.usaFechas = usaFechas;
            this.usaCuenta = usaCuenta;
        }

        public boolean usaFechas() { return usaFechas; }
        public boolean usaCuenta() { return usaCuenta; }

        @Override
        public String toString() {
            return nombre;
        }
    }

    private static final String[] COL_CUENTAS =
            {"Número", "Titular", "DUI", "Tipo", "Saldo", "Estado", "Apertura"};
    private static final String[] COL_HISTORIAL =
            {"#", "Fecha", "Cuenta", "Titular", "Tipo", "Monto", "Saldo", "Descripción", "Cuenta relacionada", "Referencia"};
    private static final String[] COL_TOTALES =
            {"Cuenta", "Titular", "Cantidad", "Total", "Primera", "Última"};

    private final ReporteDAO dao = new ReporteDAO();

    public Reporte generar(TipoReporte tipo, String numeroCuenta, LocalDate desde, LocalDate hasta) {
        if (tipo == null) {
            throw new BancoException("Seleccione un reporte.");
        }
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new BancoException("La fecha \"desde\" no puede ser posterior a la fecha \"hasta\".");
        }
        if (tipo.usaCuenta() && (numeroCuenta == null || numeroCuenta.isBlank())) {
            throw new BancoException("Seleccione la cuenta para el reporte de transacciones por cuenta.");
        }
        String periodo = periodo(desde, hasta);

        Reporte r = switch (tipo) {
            case CUENTAS_ACTIVAS -> cuentas("Cuentas activas", "Activa");
            case CUENTAS_BLOQUEADAS -> cuentas("Cuentas bloqueadas", "Bloqueada");
            case CLIENTES_REGISTRADOS -> {
                List<Object[]> filas = BaseDatos.leer("Reporte de clientes", dao::clientesRegistrados);
                long activos = filas.stream().filter(f -> "Activo".equals(f[5])).count();
                yield new Reporte("Clientes registrados",
                        new String[]{"Código", "DUI", "Nombre completo", "Teléfono", "Correo", "Estado",
                            "Cuentas", "Saldo total", "Registro"},
                        filas, filas.size() + " cliente(s) registrados  |  " + activos + " activo(s)");
            }
            case HISTORIAL_TRANSACCIONES -> {
                List<Object[]> filas = BaseDatos.leer("Reporte de historial",
                        con -> dao.historial(con, null, desde, hasta));
                yield new Reporte("Historial de transacciones" + periodo, COL_HISTORIAL, filas,
                        filas.size() + " transacción(es)");
            }
            case TRANSACCIONES_POR_CUENTA -> {
                String n = numeroCuenta.trim().toUpperCase();
                List<Object[]> filas = BaseDatos.leer("Reporte por cuenta",
                        con -> dao.historial(con, n, desde, hasta));
                BigDecimal abonos = BigDecimal.ZERO;
                BigDecimal cargos = BigDecimal.ZERO;
                for (Object[] f : filas) {
                    String t = (String) f[4];
                    BigDecimal monto = (BigDecimal) f[5];
                    if (t.equals("Retiro") || t.equals("Transferencia enviada")) {
                        cargos = cargos.add(monto);
                    } else {
                        abonos = abonos.add(monto);
                    }
                }
                yield new Reporte("Transacciones de la cuenta " + n + periodo, COL_HISTORIAL, filas,
                        filas.size() + " transacción(es)  |  Abonos: " + dinero(abonos)
                        + "  |  Cargos: " + dinero(cargos));
            }
            case TOTAL_DEPOSITADO -> totales("Total depositado" + periodo,
                    List.of("Apertura", "Deposito"), desde, hasta, " (incluye depósitos de apertura)");
            case TOTAL_RETIRADO -> totales("Total retirado" + periodo,
                    List.of("Retiro"), desde, hasta, "");
            case TOTAL_TRANSFERIDO -> totales("Total transferido" + periodo,
                    List.of("Transferencia enviada"), desde, hasta, " (por cuenta origen)");
        };
        LOG.info("Reporte generado: '{}' ({} fila(s))", r.titulo(), r.filas().size());
        return r;
    }

    private Reporte cuentas(String titulo, String estado) {
        List<Object[]> filas = BaseDatos.leer("Reporte " + titulo, con -> dao.cuentasPorEstado(con, estado));
        BigDecimal total = sumar(filas, 4);
        return new Reporte(titulo, COL_CUENTAS, filas,
                filas.size() + " cuenta(s)  |  Saldo total: " + dinero(total));
    }

    private Reporte totales(String titulo, List<String> tipos, LocalDate desde, LocalDate hasta, String nota) {
        List<Object[]> filas = BaseDatos.leer("Reporte " + titulo, con -> dao.totalesPorCuenta(con, tipos, desde, hasta));
        int cantidad = filas.stream().mapToInt(f -> ((Number) f[2]).intValue()).sum();
        return new Reporte(titulo, COL_TOTALES, filas,
                "TOTAL GENERAL: " + dinero(sumar(filas, 3)) + "  en " + cantidad
                + " transacción(es) de " + filas.size() + " cuenta(s)" + nota);
    }

    private static BigDecimal sumar(List<Object[]> filas, int columna) {
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] f : filas) {
            if (f[columna] instanceof BigDecimal b) {
                total = total.add(b);
            }
        }
        return total;
    }

    private static String periodo(LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) {
            return "";
        }
        java.time.format.DateTimeFormatter f = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return " (" + (desde == null ? "inicio" : desde.format(f)) + " al "
                + (hasta == null ? "hoy" : hasta.format(f)) + ")";
    }

    private static String dinero(BigDecimal b) {
        return java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US).format(b);
    }
}
