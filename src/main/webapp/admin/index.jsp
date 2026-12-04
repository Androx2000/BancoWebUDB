<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Página de inicio del rol Administrador. Las pantallas del módulo están en WEB-INF/vistas/admin/. --%>
<c:set var="titulo" value="Administrador"/>
<c:set var="menu" value="inicio"/>
<%@ include file="/WEB-INF/vistas/admin/cabecera.jspf" %>

<h1>Inicio: Administrador</h1>
<p>Bienvenido(a), <c:out value="${sessionScope.usuario.nombre}"/>.</p>

<div class="tarjetas">
    <a href="${ctx}/admin/clientes"><strong>Clientes</strong><span>Registrar, buscar y editar clientes.</span></a>
    <a href="${ctx}/admin/cuentas"><strong>Cuentas</strong><span>Abrir cuentas y cambiar su estado.</span></a>
    <a href="${ctx}/admin/reportes"><strong>Reportes</strong><span>Los 8 reportes, con exportación a CSV.</span></a>
    <a href="${ctx}/admin/usuarios"><strong>Usuarios</strong><span>Crear usuarios y asignar roles.</span></a>
</div>

<%@ include file="/WEB-INF/vistas/admin/pie.jspf" %>
