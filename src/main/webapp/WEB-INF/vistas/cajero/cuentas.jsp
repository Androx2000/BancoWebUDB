<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Buscar cuenta"/>
<c:set var="menu" value="cuentas"/>
<%@ include file="/WEB-INF/vistas/cajero/cabecera.jspf" %>

<h1>Buscar cuenta</h1>
<p class="subtitulo">Busque por número de cuenta, DUI o nombre del cliente.</p>

<form method="get" action="${ctx}/cajero/cuentas" class="panel buscador">
    <label for="q" style="margin-top:0">Número de cuenta, DUI o nombre</label>
    <div class="fila-busqueda">
        <input type="text" id="q" name="q" maxlength="60" required minlength="3"
               placeholder="AH-2026-000001, 01234567-8 o Ana" value="<c:out value='${q}'/>" autofocus>
        <button type="submit">Buscar</button>
    </div>
</form>

<c:if test="${cuentas != null}">
    <div class="tabla-caja">
        <table>
            <thead>
            <tr>
                <th>Cuenta</th>
                <th>Titular</th>
                <th>Tipo</th>
                <th>Estado</th>
                <th class="num">Saldo</th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="cu" items="${cuentas}">
                <tr>
                    <td><strong><c:out value="${cu.numero}"/></strong></td>
                    <td><c:out value="${cu.cliente.nombreCompleto}"/></td>
                    <td><c:out value="${cu.tipo}"/></td>
                    <td><span class="estado estado-${cu.estado.name()}"><c:out value="${cu.estado}"/></span></td>
                    <td class="num"><fmt:formatNumber value="${cu.saldo}" type="currency" currencySymbol="$"/></td>
                    <td class="num acciones-fila">
                        <c:if test="${cu.estado.name() == 'ACTIVA'}">
                            <a class="boton chico" href="${ctx}/cajero/deposito?cuenta=${cu.numero}">Depositar</a>
                            <a class="boton chico" href="${ctx}/cajero/retiro?cuenta=${cu.numero}">Retirar</a>
                            <a class="boton chico" href="${ctx}/cajero/transferencia?origen=${cu.numero}">Transferir</a>
                        </c:if>
                        <a class="boton chico borde" href="${ctx}/cajero/movimientos?cuenta=${cu.numero}">Movimientos</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty cuentas}">
                <tr><td colspan="6" class="vacio">No se encontraron cuentas para «<c:out value="${q}"/>».</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</c:if>

<%@ include file="/WEB-INF/vistas/cajero/pie.jspf" %>
