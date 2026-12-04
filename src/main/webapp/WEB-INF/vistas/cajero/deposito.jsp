<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Depósito"/>
<c:set var="menu" value="deposito"/>
<%@ include file="/WEB-INF/vistas/cajero/cabecera.jspf" %>

<h1>Depósito</h1>
<p class="subtitulo">Busque la cuenta, confirme el titular con el cliente y registre el monto recibido.</p>

<c:set var="accion" value="${ctx}/cajero/deposito"/>
<%@ include file="/WEB-INF/vistas/cajero/buscarCuenta.jspf" %>

<c:if test="${not empty cuenta}">
    <%@ include file="/WEB-INF/vistas/cajero/datosCuenta.jspf" %>
    <c:if test="${cuenta.estado.name() == 'ACTIVA'}">
        <form method="post" action="${ctx}/cajero/deposito" class="panel" autocomplete="off">
            <input type="hidden" name="csrf" value="${csrf}">
            <input type="hidden" name="cuenta" value="<c:out value='${cuenta.numero}'/>">

            <label for="monto" style="margin-top:0">Monto recibido (USD)</label>
            <input type="text" id="monto" name="monto" maxlength="15" required inputmode="decimal"
                   placeholder="0.00" value="<c:out value='${montoEscrito}'/>">
            <div class="ayuda">Mayor que cero y con un máximo de dos decimales.</div>

            <label for="descripcion">Descripción (opcional)</label>
            <input type="text" id="descripcion" name="descripcion" maxlength="150"
                   placeholder="Depósito en ventanilla" value="<c:out value='${descripcionEscrita}'/>">

            <div class="acciones">
                <button type="submit">Registrar depósito</button>
                <a class="boton borde" href="${ctx}/cajero/deposito">Cancelar</a>
            </div>
        </form>
    </c:if>
</c:if>

<%@ include file="/WEB-INF/vistas/cajero/pie.jspf" %>
