<%-- esta pantalla lista todas las formulas. uso jstl para recorrer la lista y el para mostrar los datos. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="formulas" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">Fórmulas magistrales</h1>
            <p class="page-subtitle">Listado de todos los preparados</p>
        </div>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/formulas?accion=nuevo">+ Nueva fórmula</a>
    </header>

    <section class="card">
        <c:choose>
            <c:when test="${empty formulas}">
                <p class="muted">No hay fórmulas registradas todavía.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr>
                        <th>Código</th><th>Producto</th><th>Paciente</th><th>Estado</th><th>Progreso</th><th>Acciones</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="f" items="${formulas}">
                        <tr>
                            <td><strong>${f.codigo}</strong></td>
                            <td>${f.nombre}</td>
                            <td>${f.nombrePaciente}</td>
                            <td><span class="badge badge-${f.estado}">${f.estadoLabel}</span></td>
                            <td style="min-width:140px;">
                                <div class="progress"><div class="progress-bar" style="width:${f.progreso}%"></div></div>
                                <small class="muted">${f.progreso}%</small>
                            </td>
                            <td class="actions-cell">
                                <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/formulas?accion=ver&id=${f.id}">Ver</a>
                                <form method="post" action="${pageContext.request.contextPath}/formulas" class="delete-form"
                                      onsubmit="return confirm('¿Eliminar esta fórmula?');">
                                    <input type="hidden" name="accion" value="eliminar"/>
                                    <input type="hidden" name="id" value="${f.id}"/>
                                    <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                </form>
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
