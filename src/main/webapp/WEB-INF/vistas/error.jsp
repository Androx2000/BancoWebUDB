<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Página para los errores 403, 404 y 500 (configurada en web.xml).
     No muestra detalles técnicos: esos quedan en el log de Log4J y de Tomcat. --%>
<c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error ${codigo} | Banco Académico UDB</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="pagina-login">
<main class="tarjeta">
    <h1>Error ${codigo}</h1>
    <p class="subtitulo">
        <c:choose>
            <c:when test="${codigo == 403}">No tiene permiso para abrir esta página.</c:when>
            <c:when test="${codigo == 404}">La página que busca no existe.</c:when>
            <c:otherwise>Ocurrió un error inesperado. Intente de nuevo más tarde.</c:otherwise>
        </c:choose>
    </p>
    <%-- /login lleva a la página de inicio del rol si hay sesión, o al formulario si no --%>
    <a href="${pageContext.request.contextPath}/login">Volver al inicio</a>
</main>
</body>
</html>
