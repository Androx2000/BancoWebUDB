<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Mis movimientos"/>
<c:set var="menu" value="movimientos"/>
<%@ include file="/WEB-INF/vistas/cliente/cabecera.jspf" %>

<h1>Mis movimientos</h1>
<p class="subtitulo">Historial de depósitos, retiros y transferencias de una cuenta. Lo más reciente aparece primero.</p>

<c:choose>
    <c:when test="${empty cuentas}">
        <div class="panel vacio">Todavía no tiene cuentas abiertas.</div>
    </c:when>
    <c:otherwise>
        <form method="get" action="${ctx}/cliente/movimientos" class="panel">
            <label for="cuenta" style="margin-top:0">Cuenta</label>
            <select id="cuenta" name="cuenta" onchange="this.form.submit()">
                <c:forEach var="cu" items="${cuentas}">
                    <option value="<c:out value='${cu.numero}'/>" ${cu.numero == cuenta.numero ? 'selected' : ''}>
                        <c:out value="${cu.numero}"/> — <c:out value="${cu.tipo}"/>
                    </option>
                </c:forEach>
            </select>
            <noscript><div class="acciones"><button type="submit">Ver</button></div></noscript>
        </form>

        <div class="resumen">
            <div>
                <div class="etiqueta">Saldo de <c:out value="${cuenta.numero}"/></div>
                <div class="valor"><fmt:formatNumber value="${cuenta.saldo}" type="currency" currencySymbol="$"/></div>
            </div>
            <div>
                <div class="etiqueta">Estado</div>
                <div class="valor" style="font-size:1.2rem"><c:out value="${cuenta.estado}"/></div>
            </div>
        </div>

        <div class="tabla-caja">
            <table>
                <thead>
                <tr>
                    <th>Fecha</th>
                    <th>Tipo</th>
                    <th>Detalle</th>
                    <th class="num">Monto</th>
                    <th class="num">Saldo</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="f" items="${filas}">
                    <tr>
                        <td><c:out value="${f.fecha}"/></td>
                        <td><c:out value="${f.tipo}"/></td>
                        <td>
                            <c:out value="${f.descripcion}"/>
                            <c:if test="${not empty f.cuentaRelacionada}">
                                <div class="ayuda">Cuenta relacionada: <c:out value="${f.cuentaRelacionada}"/>
                                    <c:if test="${not empty f.referencia}"> · Ref. <c:out value="${f.referencia}"/></c:if>
                                </div>
                            </c:if>
                        </td>
                        <td class="num ${f.cargo ? 'cargo' : 'abono'}">
                            <fmt:formatNumber value="${f.montoConSigno}" type="currency" currencySymbol="$"/>
                        </td>
                        <td class="num"><fmt:formatNumber value="${f.saldoResultante}" type="currency" currencySymbol="$"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty filas}">
                    <tr><td colspan="5" class="vacio">Esta cuenta todavía no tiene movimientos.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/vistas/cliente/pie.jspf" %>
