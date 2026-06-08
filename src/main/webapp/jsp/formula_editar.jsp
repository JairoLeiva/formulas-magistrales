<%-- esta pantalla permite editar los datos generales de una formula ya creada
     (nombre, descripcion, indicaciones, paciente). el detalle de insumos y el estado
     se manejan por separado, en formula_detalle.jsp. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="formulas" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">Editar fórmula — ${formula.codigo}</h1>
            <p class="page-subtitle">Datos generales del preparado</p>
        </div>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/formulas?accion=ver&id=${formula.id}">Cancelar</a>
    </header>

    <c:if test="${not empty errores}">
        <div class="alert alert-error">
            <c:forEach var="e" items="${errores}">
                <div>${e}</div>
            </c:forEach>
        </div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/formulas">
        <input type="hidden" name="accion" value="actualizar"/>
        <input type="hidden" name="id" value="${formula.id}"/>

        <section class="card">
            <h3 class="card-title">Datos generales</h3>

            <div class="form-row">
                <div class="form-group">
                    <label>Código</label>
                    <input type="text" value="${formula.codigo}" disabled/>
                </div>
                <div class="form-group">
                    <label for="idPaciente">Paciente</label>
                    <select id="idPaciente" name="idPaciente" required>
                        <c:forEach var="p" items="${pacientes}">
                            <option value="${p.id}" ${p.id == formula.idPaciente ? 'selected' : ''}>${p.nombreCompleto} (DNI ${p.dni})</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="form-group">
                <label for="nombre">Nombre del preparado</label>
                <input type="text" id="nombre" name="nombre" required minlength="3" value="${formula.nombre}"/>
            </div>

            <div class="form-group">
                <label for="descripcion">Descripción</label>
                <textarea id="descripcion" name="descripcion" rows="2">${formula.descripcion}</textarea>
            </div>

            <div class="form-group">
                <label for="indicaciones">Indicaciones de uso</label>
                <textarea id="indicaciones" name="indicaciones" rows="3">${formula.indicaciones}</textarea>
            </div>
        </section>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Guardar cambios</button>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/formulas?accion=ver&id=${formula.id}">Cancelar</a>
        </div>
    </form>

</main>
</div>
</body>
</html>
