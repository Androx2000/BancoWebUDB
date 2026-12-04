<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Transferencia"/>
<c:set var="menu" value="transferencia"/>
<%@ include file="/WEB-INF/vistas/cajero/cabecera.jspf" %>

<h1>Transferencia entre cuentas</h1>
<p class="subtitulo">Mueve dinero de una cuenta activa a otra. Se descuenta del origen y se abona al destino en la misma operación.</p>

<form method="post" action="${ctx}/cajero/transferencia" class="panel" autocomplete="off">
    <input type="hidden" name="csrf" value="${csrf}">

    <label for="origen" style="margin-top:0">Cuenta de origen</label>
    <input type="text" id="origen" name="origen" maxlength="20" required placeholder="AH-2026-000001"
           value="<c:out value='${origenEscrito}'/>">

    <label for="destino">Cuenta de destino</label>
    <input type="text" id="destino" name="destino" maxlength="20" required placeholder="CC-2026-000002"
           value="<c:out value='${destinoEscrito}'/>">

    <label for="monto">Monto (USD)</label>
    <input type="text" id="monto" name="monto" maxlength="15" required inputmode="decimal"
           placeholder="0.00" value="<c:out value='${montoEscrito}'/>">
    <div class="ayuda">Mayor que cero, máximo dos decimales y no mayor que el saldo de la cuenta origen.</div>

    <label for="descripcion">Descripción (opcional)</label>
    <input type="text" id="descripcion" name="descripcion" maxlength="150"
           placeholder="Transferencia entre cuentas" value="<c:out value='${descripcionEscrita}'/>">

    <div class="acciones">
        <button type="submit">Transferir</button>
        <a class="boton borde" href="${ctx}/cajero/inicio">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/vistas/cajero/pie.jspf" %>
