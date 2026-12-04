<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Mis cuentas"/>
<c:set var="menu" value="cuentas"/>
<%@ include file="/WEB-INF/vistas/cliente/cabecera.jspf" %>

<h1>Mis cuentas</h1>
<p class="subtitulo">Hola, <c:out value="${sessionScope.usuario.nombre}"/>. Estas son sus cuentas y su saldo actual.</p>

<c:choose>
    <c:when test="${empty cuentas}">
        <div class="panel vacio">Todavía no tiene cuentas abiertas. Visite una sucursal para abrir una.</div>
    </c:when>
    <c:otherwise>
        <div class="resumen">
            <div>
                <div class="etiqueta">Saldo total</div>
                <div class="valor"><fmt:formatNumber value="${saldoTotal}" type="currency" currencySymbol="$"/></div>
            </div>
            <div>
                <div class="etiqueta">Cuentas</div>
                <div class="valor">${cuentas.size()}</div>
            </div>
        </div>

        <div class="tabla-caja">
            <table>
                <thead>
                <tr>
                    <th>Número de cuenta</th>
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
                        <td><c:out value="${cu.tipo}"/></td>
                        <td><span class="estado estado-${cu.estado.name()}"><c:out value="${cu.estado}"/></span></td>
                        <td class="num"><fmt:formatNumber value="${cu.saldo}" type="currency" currencySymbol="$"/></td>
                        <td class="num">
                            <a class="boton chico borde" href="${ctx}/cliente/movimientos?cuenta=${cu.numero}">Movimientos</a>
                            <c:if test="${cu.estado.name() == 'ACTIVA'}">
                                <a class="boton chico" href="${ctx}/cliente/transferir?origen=${cu.numero}">Transferir</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/vistas/cliente/pie.jspf" %>
