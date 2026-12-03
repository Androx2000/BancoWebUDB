<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Banco Académico UDB</title>
</head>
<body>
    <h1>Banco Académico UDB</h1>
    <%-- Página temporal del paso 1: comprueba que JSP y JSTL funcionan en Tomcat --%>
    <c:set var="mensaje" value="El proyecto web está funcionando." />
    <p>${mensaje}</p>
    <p><a href="${pageContext.request.contextPath}/estado">Probar servlet</a></p>
</body>
</html>
