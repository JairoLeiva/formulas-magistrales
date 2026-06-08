<%-- esta pantalla muestra el detalle de una formula y permite cambiar su estado. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="formulas" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">${formula.codigo} — ${formula.nombre}</h1>
            <p class="page-subtitle">
                Paciente: <strong>${formula.nombrePaciente}</strong> &nbsp;·&nbsp;
                Estado: <span class="badge badge-${formula.estado}">${formula.estadoLabel}</span>
            </p>
        </div>
        <div class="header-actions">
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/formulas">Volver</a>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/formulas?accion=editar&id=${formula.id}">Editar</a>
            <form method="post" action="${pageContext.request.contextPath}/formulas" class="delete-form"
                  onsubmit="return confirm('¿Eliminar esta fórmula?');">
                <input type="hidden" name="accion" value="eliminar"/>
                <input type="hidden" name="id" value="${formula.id}"/>
                <button type="submit" class="btn btn-danger">Eliminar</button>
            </form>
        </div>
    </header>

    <div class="grid-2">

        <section class="card">
            <h3 class="card-title">Progreso de preparación</h3>
            <div class="progress-large">
                <div class="progress-bar" style="width: ${formula.progreso}%"></div>
            </div>
            <p class="progress-text">${formula.progreso}% completado</p>

            <hr/>

            <h4>Actualizar estado</h4>
            <p class="hint">Al pasar a "Listo", el stock de insumos se descuenta una sola vez.</p>
            <form method="post" action="${pageContext.request.contextPath}/formulas" class="form-inline">
                <input type="hidden" name="accion" value="estado"/>
                <input type="hidden" name="id" value="${formula.id}"/>
                <select name="estado">
                    <option value="en_proceso" ${formula.estado == 'en_proceso' ? 'selected' : ''}>En proceso</option>
                    <option value="en_preparacion" ${formula.estado == 'en_preparacion' ? 'selected' : ''}>En preparación</option>
                    <option value="listo" ${formula.estado == 'listo' ? 'selected' : ''}>Listo</option>
                    <option value="entregado" ${formula.estado == 'entregado' ? 'selected' : ''}>Entregado</option>
                </select>
                <input type="number" name="progreso" min="0" max="100" step="10" value="${formula.progreso}" style="width:80px;"/>
                <button type="submit" class="btn btn-primary btn-sm">Actualizar</button>
            </form>
        </section>

        <section class="card">
            <h3 class="card-title">Información</h3>
            <p><strong>Descripción:</strong></p>
            <p>${formula.descripcion}</p>
            <p><strong>Indicaciones de uso:</strong></p>
            <p>${formula.indicaciones}</p>
            <hr/>
            <p class="meta">Creado: ${formula.fechaCreacion}</p>
        </section>

    </div>

    <section class="card">
        <h3 class="card-title">Insumos utilizados</h3>
        <c:choose>
            <c:when test="${empty formula.detalle}">
                <p class="muted">Esta fórmula no tiene insumos registrados.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr><th>Insumo</th><th>Cantidad</th><th>Unidad</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="d" items="${formula.detalle}">
                        <tr>
                            <td><strong>${d.nombreInsumo}</strong></td>
                            <td>${d.cantidad}</td>
                            <td>${d.unidad}</td>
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
