<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Reportes"/>
<c:set var="menu" value="reportes"/>
<%@ include file="/WEB-INF/vistas/admin/cabecera.jspf" %>

<h1>Reportes</h1>
<p class="subtitulo">Elija un reporte, filtre si hace falta y expórtelo a CSV (se abre en Excel).</p>

<section class="panel">
    <form method="get" action="${ctx}/admin/reportes" class="filtros" autocomplete="off">
        <div>
            <label for="tipo">Reporte</label>
            <select id="tipo" name="tipo" required>
                <option value="">Seleccione…</option>
                <c:forEach var="t" items="${tipos}">
                    <option value="${t.name()}" ${t.name() == tipoSel ? 'selected' : ''}><c:out value="${t}"/></option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label for="cuenta">Cuenta (solo “por cuenta”)</label>
            <select id="cuenta" name="cuenta">
                <option value="">—</option>
                <c:forEach var="cu" items="${cuentas}">
                    <option value="<c:out value='${cu.numero}'/>" ${cu.numero == cuentaSel ? 'selected' : ''}>
                        <c:out value="${cu.numero}"/> — <c:out value="${cu.cliente.nombreCompleto}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label for="desde">Desde</label>
            <input type="date" id="desde" name="desde" value="<c:out value='${desde}'/>">
        </div>
        <div>
            <label for="hasta">Hasta</label>
            <input type="date" id="hasta" name="hasta" value="<c:out value='${hasta}'/>">
        </div>
        <button type="submit">Generar</button>
    </form>
    <div class="ayuda">Las fechas aplican a los reportes de transacciones y totales; la cuenta, solo a “Transacciones por cuenta”.</div>
</section>

<c:if test="${not empty reporte}">
    <section class="panel">
        <h2><c:out value="${reporte.titulo()}"/></h2>
        <div class="tabla-caja">
            <table>
                <thead>
                <tr>
                    <c:forEach var="col" items="${reporte.columnas()}" varStatus="s">
                        <th class="${numericas[s.index] ? 'num' : ''}"><c:out value="${col}"/></th>
                    </c:forEach>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="fila" items="${filas}">
                    <tr>
                        <c:forEach var="celda" items="${fila}" varStatus="s">
                            <td class="${numericas[s.index] ? 'num' : ''}"><c:out value="${celda}"/></td>
                        </c:forEach>
                    </tr>
                </c:forEach>
                <c:if test="${empty filas}">
                    <tr><td colspan="${fn:length(reporte.columnas())}" class="vacio">No hay datos para este reporte.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
        <p class="resumen-reporte"><c:out value="${reporte.resumen()}"/></p>
        <div class="acciones">
            <a class="boton" href="${ctx}/admin/reportes?tipo=<c:out value='${tipoSel}'/>&amp;cuenta=<c:out value='${cuentaSel}'/>&amp;desde=<c:out value='${desde}'/>&amp;hasta=<c:out value='${hasta}'/>&amp;formato=csv">Exportar CSV</a>
            <button type="button" class="secundario" onclick="window.print()">Imprimir</button>
        </div>
    </section>
</c:if>

<%@ include file="/WEB-INF/vistas/admin/pie.jspf" %>
