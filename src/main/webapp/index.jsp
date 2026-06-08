<%-- esta pagina redirige al login cuando se abre el proyecto. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- redirige siempre al login, el login decide si va al dashboard --%>
<% response.sendRedirect(request.getContextPath() + "/login"); %>
