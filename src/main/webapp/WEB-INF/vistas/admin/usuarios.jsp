<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Usuarios"/>
<c:set var="menu" value="usuarios"/>
<%@ include file="/WEB-INF/vistas/admin/cabecera.jspf" %>

<h1>Usuarios del sistema</h1>
<p class="subtitulo">Cree usuarios con su rol y active o desactive su acceso. Las claves se guardan con hash, nunca en texto plano.</p>

<div class="dos-columnas">
    <section class="panel">
        <h2>Nuevo usuario</h2>
        <form method="post" action="${ctx}/admin/usuarios" autocomplete="off">
            <input type="hidden" name="csrf" value="${csrf}">
            <input type="hidden" name="accion" value="crear">

            <label for="usuario">Usuario *</label>
            <input type="text" id="usuario" name="usuario" maxlength="30" required value="<c:out value='${fUsuario}'/>">
            <div class="ayuda">3 a 30 caracteres: minúsculas, números, punto o guion bajo.</div>
            <label for="nombre">Nombre completo *</label>
            <input type="text" id="nombre" name="nombre" maxlength="120" required value="<c:out value='${fNombre}'/>">

            <label for="rol">Rol *</label>
            <select id="rol" name="rol" required>
                <option value="">Seleccione…</option>
                <c:forEach var="r" items="${roles}">
                    <option value="<c:out value='${r}'/>" ${r.toString() == fRol ? 'selected' : ''}><c:out value="${r}"/></option>
                </c:forEach>
            </select>
            <label for="dui">DUI del cliente (solo rol Cliente)</label>
            <input type="text" id="dui" name="dui" maxlength="10" placeholder="00000000-0" value="<c:out value='${fDui}'/>">

            <label for="clave">Clave *</label>
            <input type="password" id="clave" name="clave" maxlength="60" required autocomplete="new-password">
            <div class="ayuda">Mínimo 8 caracteres, con letras y números.</div>
            <label for="confirmar">Confirmar clave *</label>
            <input type="password" id="confirmar" name="confirmar" maxlength="60" required autocomplete="new-password">

            <div class="acciones"><button type="submit">Crear usuario</button></div>
        </form>
    </section>

    <section class="panel">
        <h2>Usuarios registrados</h2>
        <div class="tabla-caja">
            <table>
                <thead><tr><th>Usuario</th><th>Nombre</th><th>Rol</th><th>Estado</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="u" items="${usuarios}">
                    <tr>
                        <td><c:out value="${u.usuario}"/></td>
                        <td><c:out value="${u.nombre}"/></td>
                        <td><c:out value="${u.rol}"/></td>
                        <td><span class="estado ${u.activo ? 'estado-Activo' : 'estado-Bloqueado'}">${u.activo ? 'Activo' : 'Desactivado'}</span></td>
                        <td>
                            <c:if test="${u.usuario != sessionScope.usuario.usuario}">
                                <form method="post" action="${ctx}/admin/usuarios" class="en-linea">
                                    <input type="hidden" name="csrf" value="${csrf}">
                                    <input type="hidden" name="accion" value="estado">
                                    <input type="hidden" name="id" value="${u.id}">
                                    <input type="hidden" name="activo" value="${u.activo ? 'false' : 'true'}">
                                    <button type="submit" class="secundario">${u.activo ? 'Desactivar' : 'Activar'}</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</div>

<%@ include file="/WEB-INF/vistas/admin/pie.jspf" %>
