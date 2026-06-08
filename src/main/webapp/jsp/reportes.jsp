<%-- esta pantalla junta los 3 reportes: formulas por estado, stock de insumos y
     pacientes con su historial de formulas. tambien permite exportar todo como un
     archivo html independiente para descargar. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="reportes" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">Reportes</h1>
            <p class="page-subtitle">Formulas por estado, stock de insumos y pacientes atendidos</p>
        </div>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/reportes?accion=exportar">⬇ Descargar HTML</a>
    </header>

    <section class="card">
        <h3 class="card-title">Fórmulas por estado</h3>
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
    </section>

    <section class="card">
        <h3 class="card-title">Listado completo de fórmulas</h3>
        <c:choose>
            <c:when test="${empty formulas}">
                <p class="muted">No hay fórmulas registradas.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr><th>Código</th><th>Producto</th><th>Paciente</th><th>Estado</th><th>Progreso</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="f" items="${formulas}">
                        <tr>
                            <td><strong>${f.codigo}</strong></td>
                            <td>${f.nombre}</td>
                            <td>${f.nombrePaciente}</td>
                            <td><span class="badge badge-${f.estado}">${f.estadoLabel}</span></td>
                            <td>${f.progreso}%</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="card">
        <h3 class="card-title">Stock de insumos</h3>
        <c:choose>
            <c:when test="${empty insumos}">
                <p class="muted">No hay insumos registrados.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr><th>Insumo</th><th>Stock</th><th>Unidad</th><th>Estado</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="i" items="${insumos}">
                        <tr>
                            <td><strong>${i.nombre}</strong></td>
                            <td>${i.stockGramos}</td>
                            <td>${i.unidad}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${i.stockGramos < 50}">
                                        <span class="badge badge-en_proceso">Stock bajo</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-entregado">Disponible</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="card">
        <h3 class="card-title">Pacientes y fórmulas asignadas</h3>
        <c:choose>
            <c:when test="${empty pacientes}">
                <p class="muted">No hay pacientes registrados.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr><th>DNI</th><th>Paciente</th><th>Fórmulas registradas</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="p" items="${pacientes}">
                        <tr>
                            <td>${p.dni}</td>
                            <td>${p.nombreCompleto}</td>
                            <td>${empty formulasPorPaciente[p.id] ? 0 : formulasPorPaciente[p.id]}</td>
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
