<%-- este archivo contiene la barra de navegacion superior (antes era un sidebar lateral). --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<header class="topbar">
    <div class="brand">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 2c-4 6-6 9-6 13a6 6 0 0 0 12 0c0-4-2-7-6-13z"/>
        </svg>
        <span>Fórmulas Magistrales</span>
    </div>

    <nav class="nav">
        <a href="${pageContext.request.contextPath}/dashboard" class="nav-item ${pagina == 'dashboard' ? 'active' : ''}">Dashboard</a>
        <a href="${pageContext.request.contextPath}/formulas" class="nav-item ${pagina == 'formulas' ? 'active' : ''}">Fórmulas</a>
        <a href="${pageContext.request.contextPath}/insumos" class="nav-item ${pagina == 'insumos' ? 'active' : ''}">Insumos</a>
        <a href="${pageContext.request.contextPath}/pacientes" class="nav-item ${pagina == 'pacientes' ? 'active' : ''}">Pacientes</a>
        <a href="${pageContext.request.contextPath}/reportes" class="nav-item ${pagina == 'reportes' ? 'active' : ''}">Reportes</a>
        <c:if test="${sessionScope.usuarioLogueado.rol == 'admin'}">
            <a href="${pageContext.request.contextPath}/usuarios" class="nav-item ${pagina == 'usuarios' ? 'active' : ''}">Usuarios</a>
        </c:if>
    </nav>

    <div class="user-box">
        <div class="user-avatar">${sessionScope.usuarioLogueado.nombreCompleto.substring(0,1)}</div>
        <div class="user-info">
            <div class="user-name">${sessionScope.usuarioLogueado.nombreCompleto}</div>
            <div class="user-role">${sessionScope.usuarioLogueado.rol}</div>
        </div>
        <a href="${pageContext.request.contextPath}/logout" class="logout-link" title="Cerrar sesión">Salir</a>
    </div>
</header>
