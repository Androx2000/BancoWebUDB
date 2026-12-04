<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Comprobante"/>
<c:set var="menu" value=""/>
<%@ include file="/WEB-INF/vistas/cajero/cabecera.jspf" %>

<section class="comprobante">
    <header>
        <div class="banco">Banco Académico UDB</div>
        <div>Comprobante de <strong><c:out value="${fila.tipo}"/></strong></div>
    </header>
    <dl>
        <dt>N.º de operación</dt><dd>${fila.id}</dd>
        <dt>Fecha</dt><dd><c:out value="${fila.fecha}"/></dd>
        <dt>Cuenta</dt><dd><c:out value="${fila.numeroCuenta}"/></dd>
        <dt>Titular</dt><dd><c:out value="${fila.titular}"/></dd>
        <c:if test="${not empty fila.cuentaRelacionada}">
            <dt>Cuenta relacionada</dt><dd><c:out value="${fila.cuentaRelacionada}"/></dd>
        </c:if>
        <c:if test="${not empty fila.referencia}">
            <dt>Referencia</dt><dd><c:out value="${fila.referencia}"/></dd>
        </c:if>
        <dt>Descripción</dt><dd><c:out value="${fila.descripcion}"/></dd>
        <dt>Monto</dt><dd class="monto ${fila.cargo ? 'cargo' : 'abono'}"><fmt:formatNumber value="${fila.montoConSigno}" type="currency" currencySymbol="$"/></dd>
        <dt>Saldo resultante</dt><dd><fmt:formatNumber value="${fila.saldoResultante}" type="currency" currencySymbol="$"/></dd>
        <dt>Impreso por</dt><dd><c:out value="${sessionScope.usuario.nombre}"/></dd>
    </dl>
</section>

<div class="acciones no-imprimir">
    <button type="button" onclick="window.print()">Imprimir</button>
    <a class="boton borde" href="${ctx}/cajero/inicio">Nueva operación</a>
    <a class="boton borde" href="${ctx}/cajero/movimientos?cuenta=<c:out value='${fila.numeroCuenta}'/>">Ver movimientos de la cuenta</a>
</div>

<%@ include file="/WEB-INF/vistas/cajero/pie.jspf" %>
