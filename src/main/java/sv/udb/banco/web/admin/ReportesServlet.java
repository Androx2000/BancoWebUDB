package sv.udb.banco.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import sv.udb.banco.modelo.Cuenta;
import sv.udb.banco.modelo.Reporte;
import sv.udb.banco.servicio.BancoException;
import sv.udb.banco.servicio.CuentaServicio;
import sv.udb.banco.servicio.ReporteServicio;
import sv.udb.banco.servicio.ReporteServicio.TipoReporte;

/**
 * /admin/reportes — los 8 reportes administrativos de la Fase 2, en pantalla y exportables a CSV
 * (GET ?tipo=...&formato=csv). Son solo consulta, por eso no hay POST.
 */
@WebServlet("/admin/reportes")
public class ReportesServlet extends AdminServlet {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ReporteServicio servicio = new ReporteServicio();
    private final CuentaServicio cuentaServicio = new CuentaServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String tipoTxt = p(req, "tipo");
        String cuenta = p(req, "cuenta");
        String desdeTxt = p(req, "desde");
        String hastaTxt = p(req, "hasta");
        TipoReporte tipo = null;
        Reporte reporte = null;

        if (!tipoTxt.isEmpty()) {
            try {
                tipo = TipoReporte.valueOf(tipoTxt);
            } catch (IllegalArgumentException e) {
                req.setAttribute("mensajeError", "Reporte no válido.");
            }
            if (tipo != null) {
                final TipoReporte t = tipo;
                reporte = ejecutar(req, () -> servicio.generar(t, cuenta,
                        t.usaFechas() ? fecha(desdeTxt) : null, t.usaFechas() ? fecha(hastaTxt) : null));
            }
        }

        if (reporte != null && "csv".equals(p(req, "formato"))) {
            log.info("Reporte '{}' exportado a CSV por {}", reporte.titulo(), quien(req));
            exportarCsv(res, reporte);
            return;
        }

        if (reporte != null) {
            log.info("Reporte '{}' consultado por {}", reporte.titulo(), quien(req));
            // Filas ya formateadas como texto: el JSP solo las recorre y las imprime con <c:out>
            List<List<String>> filas = new ArrayList<>();
            for (Object[] f : reporte.filas()) {
                List<String> fila = new ArrayList<>();
                for (Object v : f) {
                    fila.add(celda(v));
                }
                filas.add(fila);
            }
            boolean[] numericas = new boolean[reporte.columnas().length];
            for (Object[] f : reporte.filas()) {
                for (int i = 0; i < f.length && i < numericas.length; i++) {
                    if (f[i] instanceof Number) {
                        numericas[i] = true;
                    }
                }
            }
            List<Boolean> alineacion = new ArrayList<>();
            for (boolean n : numericas) {
                alineacion.add(n);
            }
            req.setAttribute("filas", filas);
            req.setAttribute("numericas", alineacion);
        }

        List<Cuenta> todas = ejecutar(req, cuentaServicio::listar);
        req.setAttribute("tipos", TipoReporte.values());
        req.setAttribute("tipoSel", tipo == null ? "" : tipo.name());
        req.setAttribute("tipoActual", tipo);
        req.setAttribute("cuentaSel", cuenta);
        req.setAttribute("desde", desdeTxt);
        req.setAttribute("hasta", hastaTxt);
        req.setAttribute("cuentas", todas == null ? List.of() : todas);
        req.setAttribute("reporte", reporte);
        mostrar(req, res, "reportes", "Reportes", "reportes");
    }

    private static LocalDate fecha(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new BancoException("La fecha \"" + texto + "\" no es válida.");
        }
    }

    /** Valor de una celda para mostrar: dinero, fecha o texto. Vacío se muestra como "—". */
    private static String celda(Object o) {
        if (o == null) {
            return "—";
        }
        if (o instanceof BigDecimal b) {
            return NumberFormat.getCurrencyInstance(Locale.US).format(b);
        }
        if (o instanceof LocalDateTime dt) {
            return dt.format(FECHA_HORA);
        }
        if (o instanceof LocalDate d) {
            return d.format(FECHA);
        }
        String s = o.toString();
        return s.isEmpty() ? "—" : s;
    }

    private void exportarCsv(HttpServletResponse res, Reporte r) throws IOException {
        res.setContentType("text/csv; charset=UTF-8");
        String nombre = r.titulo().replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_|_$", "");
        res.setHeader("Content-Disposition", "attachment; filename=\"" + nombre + ".csv\"");
        PrintWriter out = res.getWriter();
        out.print('﻿');   // BOM: Excel abre bien las tildes
        out.print(String.join(",", java.util.Arrays.stream(r.columnas()).map(ReportesServlet::csv).toList()));
        out.print("\r\n");
        for (Object[] fila : r.filas()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < fila.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                Object v = fila[i];
                if (v instanceof BigDecimal b) {
                    sb.append(b.toPlainString());
                } else {
                    String c = celda(v);
                    sb.append(csv("—".equals(c) ? "" : c));
                }
            }
            out.print(sb);
            out.print("\r\n");
        }
        out.print(csv(r.resumen()));
        out.print("\r\n");
    }

    /** Escapa un valor CSV y neutraliza fórmulas de Excel (=, +, -, @) que vengan de datos de usuario. */
    private static String csv(String s) {
        String v = s == null ? "" : s;
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
