<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Inicio"/>
<c:set var="menu" value="inicio"/>
<%@ include file="/WEB-INF/vistas/cajero/cabecera.jspf" %>

<h1>Ventanilla</h1>
<p class="subtitulo">Bienvenido(a), <c:out value="${sessionScope.usuario.nombre}"/>. ¿Qué operación va a realizar?</p>

<div class="accesos">
    <a class="acceso" href="${ctx}/cajero/deposito"><strong>Depósito</strong><span>Recibir efectivo en una cuenta</span></a>
    <a class="acceso" href="${ctx}/cajero/retiro"><strong>Retiro</strong><span>Entregar efectivo, con DUI del titular</span></a>
    <a class="acceso" href="${ctx}/cajero/transferencia"><strong>Transferencia</strong><span>Mover dinero entre dos cuentas</span></a>
    <a class="acceso" href="${ctx}/cajero/cuentas"><strong>Buscar cuenta</strong><span>Por número, DUI o nombre</span></a>
</div>

<h2>Movimientos de hoy</h2>
<div class="resumen">
    <div>
        <div class="etiqueta">Depositado</div>
        <div class="valor"><fmt:formatNumber value="${totalDepositos}" type="currency" currencySymbol="$"/></div>
    </div>
    <div>
        <div class="etiqueta">Retirado</div>
        <div class="valor"><fmt:formatNumber value="${totalRetiros}" type="currency" currencySymbol="$"/></div>
    </div>
    <div>
        <div class="etiqueta">Transferencias</div>
        <div class="valor">${numTransferencias}</div>
    </div>
    <div>
        <div class="etiqueta">Movimientos</div>
        <div class="valor">${numMovimientos}</div>
    </div>
</div>

<div class="tabla-caja">
    <table>
        <thead>
        <tr>
            <th>Hora</th>
            <th>Cuenta</th>
            <th>Titular</th>
            <th>Tipo</th>
            <th class="num">Monto</th>
            <th></th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="f" items="${recientes}">
            <tr>
                <td><c:out value="${f.fecha}"/></td>
                <td><a href="${ctx}/cajero/movimientos?cuenta=<c:out value='${f.numeroCuenta}'/>"><c:out value="${f.numeroCuenta}"/></a></td>
                <td><c:out value="${f.titular}"/></td>
                <td><c:out value="${f.tipo}"/></td>
                <td class="num ${f.cargo ? 'cargo' : 'abono'}"><fmt:formatNumber value="${f.montoConSigno}" type="currency" currencySymbol="$"/></td>
                <td class="num"><a class="boton chico borde" href="${ctx}/cajero/comprobante?id=${f.id}">Comprobante</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty recientes}">
            <tr><td colspan="6" class="vacio">Todavía no hay movimientos hoy.</td></tr>
        </c:if>
        </tbody>
    </table>
</div>
<p class="ayuda">Se muestran los últimos 10 movimientos del día en todo el banco.</p>

<%@ include file="/WEB-INF/vistas/cajero/pie.jspf" %>
