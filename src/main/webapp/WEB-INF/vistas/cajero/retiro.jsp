<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Retiro"/>
<c:set var="menu" value="retiro"/>
<%@ include file="/WEB-INF/vistas/cajero/cabecera.jspf" %>

<h1>Retiro</h1>
<p class="subtitulo">Busque la cuenta, pida el DUI al cliente y registre el monto antes de entregar el efectivo.</p>

<c:set var="accion" value="${ctx}/cajero/retiro"/>
<%@ include file="/WEB-INF/vistas/cajero/buscarCuenta.jspf" %>

<c:if test="${not empty cuenta}">
    <%@ include file="/WEB-INF/vistas/cajero/datosCuenta.jspf" %>
    <c:if test="${cuenta.estado.name() == 'ACTIVA'}">
        <form method="post" action="${ctx}/cajero/retiro" class="panel" autocomplete="off">
            <input type="hidden" name="csrf" value="${csrf}">
            <input type="hidden" name="cuenta" value="<c:out value='${cuenta.numero}'/>">

            <label for="dui" style="margin-top:0">DUI del titular</label>
            <input type="text" id="dui" name="dui" maxlength="10" required pattern="[0-9]{8}-[0-9]"
                   placeholder="00000000-0" value="<c:out value='${duiEscrito}'/>">
            <div class="ayuda">Cópielo del documento que presenta el cliente. Debe coincidir con el titular.</div>

            <label for="monto">Monto a retirar (USD)</label>
            <input type="text" id="monto" name="monto" maxlength="15" required inputmode="decimal"
                   placeholder="0.00" value="<c:out value='${montoEscrito}'/>">
            <div class="ayuda">No puede ser mayor que el saldo disponible.</div>

            <label for="descripcion">Descripción (opcional)</label>
            <input type="text" id="descripcion" name="descripcion" maxlength="150"
                   placeholder="Retiro en ventanilla" value="<c:out value='${descripcionEscrita}'/>">

            <div class="acciones">
                <button type="submit">Registrar retiro</button>
                <a class="boton borde" href="${ctx}/cajero/retiro">Cancelar</a>
            </div>
        </form>
    </c:if>
</c:if>

<%@ include file="/WEB-INF/vistas/cajero/pie.jspf" %>
