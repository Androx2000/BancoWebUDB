<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Transferir"/>
<c:set var="menu" value="transferir"/>
<%@ include file="/WEB-INF/vistas/cliente/cabecera.jspf" %>

<h1>Transferir dinero</h1>
<p class="subtitulo">Envíe dinero desde una de sus cuentas activas a cualquier otra cuenta activa del banco.</p>

<c:choose>
    <c:when test="${empty cuentasOrigen}">
        <div class="panel vacio">No tiene cuentas activas desde las cuales transferir.</div>
    </c:when>
    <c:otherwise>
        <form method="post" action="${ctx}/cliente/transferir" class="panel" autocomplete="off">
            <input type="hidden" name="csrf" value="${csrf}">

            <label for="origen" style="margin-top:0">Cuenta de origen</label>
            <select id="origen" name="origen" required>
                <c:forEach var="cu" items="${cuentasOrigen}">
                    <option value="<c:out value='${cu.numero}'/>" ${cu.numero == origenElegido ? 'selected' : ''}>
                        <c:out value="${cu.numero}"/> — <c:out value="${cu.tipo}"/> —
                        <fmt:formatNumber value="${cu.saldo}" type="currency" currencySymbol="$"/>
                    </option>
                </c:forEach>
            </select>

            <label for="destino">Cuenta de destino</label>
            <input type="text" id="destino" name="destino" maxlength="20" required
                   placeholder="AH-2026-000001" value="<c:out value='${destinoEscrito}'/>">
            <div class="ayuda">Escriba el número completo de la cuenta que recibirá el dinero.</div>

            <label for="monto">Monto (USD)</label>
            <input type="text" id="monto" name="monto" maxlength="15" required inputmode="decimal"
                   placeholder="0.00" value="<c:out value='${montoEscrito}'/>">
            <div class="ayuda">Mayor que cero y con un máximo de dos decimales.</div>

            <label for="descripcion">Descripción (opcional)</label>
            <input type="text" id="descripcion" name="descripcion" maxlength="150"
                   value="<c:out value='${descripcionEscrita}'/>">

            <div class="acciones">
                <button type="submit">Transferir</button>
                <a class="boton borde" href="${ctx}/cliente/cuentas">Cancelar</a>
            </div>
        </form>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/vistas/cliente/pie.jspf" %>
