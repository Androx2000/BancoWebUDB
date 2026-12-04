<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Inicio del rol Cliente: lleva directo a "Mis cuentas". --%>
<% response.sendRedirect(request.getContextPath() + "/cliente/cuentas"); %>
