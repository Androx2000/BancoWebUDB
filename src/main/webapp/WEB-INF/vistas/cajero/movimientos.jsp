<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Movimientos"/>
<c:set var="menu" value="movimientos"/>
<%@ include file="/WEB-INF/vistas/cajero/cabecera.jspf" %>

<h1>Saldo y movimientos</h1>
<p class="subtitulo">Historial de una cuenta. Lo más reciente aparece primero.</p>

<c:set var="accion" value="${ctx}/cajero/movimientos"/>
<%@ include file="/WEB-INF/vistas/cajero/buscarCuenta.jspf" %>

<c:if test="${not empty cuenta}">
    <%@ include file="/WEB-INF/vistas/cajero/datosCuenta.jspf" %>

    <div class="tabla-caja">
        <table>
            <thead>
            <tr>
                <th>Fecha</th>
                <th>Tipo</th>
                <th>Detalle</th>
                <th class="num">Monto</th>
                <th class="num">Saldo</th>
                <th></th>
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
                    <td class="num ${f.cargo ? 'cargo' : 'abono'}"><fmt:formatNumber value="${f.montoConSigno}" type="currency" currencySymbol="$"/></td>
                    <td class="num"><fmt:formatNumber value="${f.saldoResultante}" type="currency" currencySymbol="$"/></td>
                    <td class="num"><a class="boton chico borde" href="${ctx}/cajero/comprobante?id=${f.id}">Ver</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty filas}">
                <tr><td colspan="6" class="vacio">Esta cuenta todavía no tiene movimientos.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</c:if>

<%@ include file="/WEB-INF/vistas/cajero/pie.jspf" %>
