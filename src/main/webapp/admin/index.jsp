<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Página de inicio del rol Administrador. Base para que Blanca agregue aquí su módulo. --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Administrador | Banco Académico UDB</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<%@ include file="/WEB-INF/vistas/encabezado.jspf" %>
<main class="contenido">
    <h1>Inicio: Administrador</h1>
    <p>Bienvenido(a), <c:out value="${sessionScope.usuario.nombre}"/>.</p>
</main>
</body>
</html>
