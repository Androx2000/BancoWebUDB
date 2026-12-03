<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Está dentro de WEB-INF: el navegador no puede abrirla directo, solo LoginServlet la muestra --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión | Banco Académico UDB</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="pagina-login">
<main class="tarjeta">
    <h1>Banco Académico UDB</h1>
    <p class="subtitulo">Ingrese con su usuario</p>

    <c:if test="${not empty error}">
        <%-- c:out escapa el texto: si alguien escribe <script> en el usuario, se muestra como texto --%>
        <p class="alerta alerta-error"><c:out value="${error}"/></p>
    </c:if>
    <c:if test="${param.salio != null}">
        <p class="alerta alerta-ok">Cerró sesión correctamente.</p>
    </c:if>
    <c:if test="${param.expiro != null}">
        <p class="alerta alerta-error">Su sesión expiró por inactividad. Ingrese de nuevo.</p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <label for="usuario">Usuario</label>
        <input id="usuario" name="usuario" required maxlength="30" autocomplete="username"
               value="<c:out value='${usuarioEscrito}'/>" autofocus>

        <label for="clave">Clave</label>
        <input id="clave" name="clave" type="password" required autocomplete="current-password">

        <button type="submit">Entrar</button>
    </form>
</main>
</body>
</html>
