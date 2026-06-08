<%-- esta pantalla muestra el resumen de formulas por estado usando datos enviados por dashboardservlet. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="dashboard" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">Dashboard</h1>
            <p class="page-subtitle">Resumen de fórmulas magistrales</p>
        </div>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/formulas?accion=nuevo">+ Nueva fórmula</a>
    </header>

    <div class="stats">
        <div class="stat stat-proceso">
            <div class="stat-label">En proceso</div>
            <div class="stat-num">${contadores['en_proceso']}</div>
        </div>
        <div class="stat stat-preparacion">
            <div class="stat-label">En preparación</div>
            <div class="stat-num">${contadores['en_preparacion']}</div>
        </div>
        <div class="stat stat-listo">
            <div class="stat-label">Listo</div>
            <div class="stat-num">${contadores['listo']}</div>
        </div>
        <div class="stat stat-entregado">
            <div class="stat-label">Entregado</div>
            <div class="stat-num">${contadores['entregado']}</div>
        </div>
    </div>

    <section class="card">
        <h3 class="card-title">Últimas fórmulas</h3>
        <c:choose>
            <c:when test="${empty ultimasFormulas}">
                <p class="muted">Aún no hay fórmulas registradas. Crea la primera con "Nueva fórmula".</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr>
                        <th>Código</th><th>Producto</th><th>Paciente</th><th>Estado</th><th>Progreso</th><th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="f" items="${ultimasFormulas}">
                        <tr>
                            <td><strong>${f.codigo}</strong></td>
                            <td>${f.nombre}</td>
                            <td>${f.nombrePaciente}</td>
                            <td><span class="badge badge-${f.estado}">${f.estadoLabel}</span></td>
                            <td style="min-width:140px;">
                                <div class="progress"><div class="progress-bar" style="width:${f.progreso}%"></div></div>
                                <small class="muted">${f.progreso}%</small>
                            </td>
                            <td>
                                <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/formulas?accion=ver&id=${f.id}">Ver</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>

</main>
</div>
</body>
</html>
