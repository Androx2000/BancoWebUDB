<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Clientes"/>
<c:set var="menu" value="clientes"/>
<%@ include file="/WEB-INF/vistas/admin/cabecera.jspf" %>

<h1>Clientes</h1>
<p class="subtitulo">Registre, busque y edite clientes. Los clientes no se borran: se marcan como Inactivos o Bloqueados.</p>

<div class="dos-columnas">
    <section class="panel">
        <h2><c:out value="${editando ? 'Editar cliente' : 'Nuevo cliente'}"/></h2>
        <form method="post" action="${ctx}/admin/clientes" autocomplete="off">
            <input type="hidden" name="csrf" value="${csrf}">
            <input type="hidden" name="editando" value="${editando ? 'true' : 'false'}">

            <label for="dui">DUI *</label>
            <input type="text" id="dui" name="dui" maxlength="10" placeholder="00000000-0" required
                   value="<c:out value='${form.dui}'/>" ${editando ? 'readonly' : ''}>
            <label for="nombres">Nombres *</label>
            <input type="text" id="nombres" name="nombres" maxlength="80" required value="<c:out value='${form.nombres}'/>">
            <label for="apellidos">Apellidos *</label>
            <input type="text" id="apellidos" name="apellidos" maxlength="80" required value="<c:out value='${form.apellidos}'/>">
            <label for="telefono">Teléfono</label>
            <input type="text" id="telefono" name="telefono" maxlength="15" placeholder="7777-8888" value="<c:out value='${form.telefono}'/>">
            <label for="correo">Correo</label>
            <input type="text" id="correo" name="correo" maxlength="100" value="<c:out value='${form.correo}'/>">
            <label for="direccion">Dirección</label>
            <input type="text" id="direccion" name="direccion" maxlength="200" value="<c:out value='${form.direccion}'/>">

            <c:if test="${editando}">
                <label for="estado">Estado</label>
                <select id="estado" name="estado">
                    <c:forEach var="e" items="${estados}">
                        <option value="<c:out value='${e}'/>" ${e == form.estado ? 'selected' : ''}><c:out value="${e}"/></option>
                    </c:forEach>
                </select>
            </c:if>
            <c:if test="${not editando}">
                <div class="ayuda">Los clientes nuevos se registran como Activo.</div>
            </c:if>

            <div class="acciones">
                <button type="submit">Guardar</button>
                <c:if test="${editando}"><a class="boton" href="${ctx}/admin/clientes">Cancelar</a></c:if>
            </div>
        </form>
    </section>

    <section class="panel">
        <h2>Clientes registrados</h2>
        <form method="get" action="${ctx}/admin/clientes" class="busqueda">
            <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="Buscar por DUI, código o nombre">
            <button type="submit" class="secundario">Buscar</button>
        </form>
        <div class="tabla-caja">
            <table>
                <thead><tr><th>Código</th><th>DUI</th><th>Nombre</th><th>Teléfono</th><th>Estado</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="cl" items="${clientes}">
                    <tr>
                        <td><c:out value="${cl.codigo}"/></td>
                        <td><c:out value="${cl.dui}"/></td>
                        <td><c:out value="${cl.nombreCompleto}"/></td>
                        <td><c:out value="${cl.telefono}"/></td>
                        <td><span class="estado estado-${cl.estado.valorBD}"><c:out value="${cl.estado}"/></span></td>
                        <td>
                            <a href="${ctx}/admin/clientes?editar=<c:out value='${cl.dui}'/>">Editar</a> ·
                            <a href="${ctx}/admin/cuentas?dui=<c:out value='${cl.dui}'/>">Abrir cuenta</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty clientes}">
                    <tr><td colspan="6" class="vacio">No hay clientes para mostrar.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>

<%@ include file="/WEB-INF/vistas/admin/pie.jspf" %>
