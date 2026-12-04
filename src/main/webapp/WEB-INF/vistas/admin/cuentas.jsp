<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Cuentas"/>
<c:set var="menu" value="cuentas"/>
<%@ include file="/WEB-INF/vistas/admin/cabecera.jspf" %>

<h1>Cuentas</h1>
<p class="subtitulo">Abra cuentas a clientes activos y cambie el estado de una cuenta (Activa, Bloqueada o Cerrada).</p>

<div class="dos-columnas">
    <section class="panel">
        <h2>Abrir cuenta</h2>
        <form method="post" action="${ctx}/admin/cuentas" autocomplete="off">
            <input type="hidden" name="csrf" value="${csrf}">
            <input type="hidden" name="accion" value="abrir">

            <label for="dui">Cliente (solo Activos)</label>
            <select id="dui" name="dui" required>
                <option value="">Seleccione…</option>
                <c:forEach var="cl" items="${clientesActivos}">
                    <option value="<c:out value='${cl.dui}'/>" ${cl.dui == duiSeleccionado ? 'selected' : ''}>
                        <c:out value="${cl.dui}"/> — <c:out value="${cl.nombreCompleto}"/>
                    </option>
                </c:forEach>
            </select>

            <label for="tipo">Tipo de cuenta</label>
            <select id="tipo" name="tipo" required>
                <c:forEach var="t" items="${tipos}">
                    <option value="${t.name()}" ${t.name() == tipoSeleccionado ? 'selected' : ''}>
                        <c:out value="${t.descripcion}"/> (mínimo <fmt:formatNumber value="${t.montoMinimo}" type="currency" currencySymbol="$"/>)
                    </option>
                </c:forEach>
            </select>

            <label for="monto">Depósito inicial (USD)</label>
            <input type="text" id="monto" name="monto" inputmode="decimal" placeholder="0.00" required
                   value="<c:out value='${montoIngresado}'/>">
            <div class="ayuda">Debe cumplir el mínimo del tipo de cuenta.</div>

            <div class="acciones"><button type="submit">Abrir cuenta</button></div>
        </form>
    </section>

    <section class="panel">
        <h2>Consulta de cuentas</h2>
        <form method="get" action="${ctx}/admin/cuentas" class="busqueda">
            <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="Buscar por número, DUI o titular">
            <button type="submit" class="secundario">Buscar</button>
        </form>
        <div class="tabla-caja">
            <table>
                <thead><tr><th>Número</th><th>Titular</th><th>Tipo</th><th class="num">Saldo</th><th>Estado</th><th>Cambiar estado</th></tr></thead>
                <tbody>
                <c:forEach var="cu" items="${cuentas}">
                    <tr>
                        <td><c:out value="${cu.numero}"/></td>
                        <td><c:out value="${cu.cliente.nombreCompleto}"/></td>
                        <td><c:out value="${cu.tipo}"/></td>
                        <td class="num"><fmt:formatNumber value="${cu.saldo}" type="currency" currencySymbol="$"/></td>
                        <td><span class="estado estado-${cu.estado.valorBD}"><c:out value="${cu.estado}"/></span></td>
                        <td>
                            <c:if test="${cu.estado.name() != 'CERRADA'}">
                                <form method="post" action="${ctx}/admin/cuentas" class="en-linea">
                                    <input type="hidden" name="csrf" value="${csrf}">
                                    <input type="hidden" name="accion" value="estado">
                                    <input type="hidden" name="numero" value="<c:out value='${cu.numero}'/>">
                                    <select name="estado" aria-label="Nuevo estado">
                                        <c:forEach var="e" items="${estados}">
                                            <option value="${e.valorBD}" ${e == cu.estado ? 'selected' : ''}><c:out value="${e}"/></option>
                                        </c:forEach>
                                    </select>
                                    <button type="submit" onclick="return confirm('¿Cambiar el estado de la cuenta?')">Cambiar</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty cuentas}">
                    <tr><td colspan="6" class="vacio">No hay cuentas para mostrar.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>

<%@ include file="/WEB-INF/vistas/admin/pie.jspf" %>
