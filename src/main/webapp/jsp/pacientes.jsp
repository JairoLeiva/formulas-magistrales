<%-- esta pantalla permite registrar, listar, editar y eliminar pacientes (crud completo). --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="pacientes" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">Pacientes</h1>
            <p class="page-subtitle">Personas atendidas y a las que se asigna cada fórmula</p>
        </div>
    </header>

    <c:if test="${not empty errores}">
        <div class="alert alert-error">
            <c:forEach var="e" items="${errores}">
                <div>${e}</div>
            </c:forEach>
        </div>
    </c:if>

    <div class="grid-2-tight">

        <section class="card">
            <h3 class="card-title">${empty formPaciente ? 'Agregar paciente' : 'Editar paciente'}</h3>
            <form method="post" action="${pageContext.request.contextPath}/pacientes">
                <c:if test="${not empty formPaciente}">
                    <input type="hidden" name="id" value="${formPaciente.id}"/>
                </c:if>
                <div class="form-row">
                    <div class="form-group">
                        <label for="dni">DNI</label>
                        <input type="text" id="dni" name="dni" maxlength="8" required value="${formPaciente.dni}"/>
                    </div>
                    <div class="form-group">
                        <label for="edad">Edad</label>
                        <input type="number" id="edad" name="edad" min="0" max="120" value="${formPaciente.edad}"/>
                    </div>
                </div>
                <div class="form-group">
                    <label for="nombres">Nombres</label>
                    <input type="text" id="nombres" name="nombres" required value="${formPaciente.nombres}"/>
                </div>
                <div class="form-group">
                    <label for="apellidos">Apellidos</label>
                    <input type="text" id="apellidos" name="apellidos" required value="${formPaciente.apellidos}"/>
                </div>
                <div class="form-group">
                    <label for="telefono">Teléfono</label>
                    <input type="text" id="telefono" name="telefono" value="${formPaciente.telefono}"/>
                </div>
                <div class="form-group">
                    <label for="tipoPiel">Tipo de piel</label>
                    <select id="tipoPiel" name="tipoPiel">
                        <option value="normal" ${formPaciente.tipoPiel == 'normal' ? 'selected' : ''}>Normal</option>
                        <option value="grasa" ${formPaciente.tipoPiel == 'grasa' ? 'selected' : ''}>Grasa</option>
                        <option value="seca" ${formPaciente.tipoPiel == 'seca' ? 'selected' : ''}>Seca</option>
                        <option value="mixta" ${formPaciente.tipoPiel == 'mixta' ? 'selected' : ''}>Mixta</option>
                        <option value="sensible" ${formPaciente.tipoPiel == 'sensible' ? 'selected' : ''}>Sensible</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="alergias">Alergias</label>
                    <textarea id="alergias" name="alergias" rows="2">${formPaciente.alergias}</textarea>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">${empty formPaciente ? 'Guardar paciente' : 'Actualizar paciente'}</button>
                    <c:if test="${not empty formPaciente}">
                        <a class="btn btn-outline" href="${pageContext.request.contextPath}/pacientes">Cancelar</a>
                    </c:if>
                </div>
            </form>
        </section>

        <section class="card">
            <h3 class="card-title">Listado</h3>
            <c:choose>
                <c:when test="${empty pacientes}">
                    <p class="muted">Aún no hay pacientes registrados.</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                        <tr><th>DNI</th><th>Nombre</th><th>Edad</th><th>Piel</th><th>Acciones</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${pacientes}">
                            <tr>
                                <td>${p.dni}</td>
                                <td>${p.nombreCompleto}</td>
                                <td>${p.edad}</td>
                                <td><span class="badge badge-listo">${p.tipoPiel}</span></td>
                                <td class="actions-cell">
                                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/pacientes?accion=editar&id=${p.id}">Editar</a>
                                    <form method="post" action="${pageContext.request.contextPath}/pacientes" class="delete-form"
                                          onsubmit="return confirm('¿Eliminar este paciente?');">
                                        <input type="hidden" name="accion" value="eliminar"/>
                                        <input type="hidden" name="id" value="${p.id}"/>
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

    </div>

</main>
</div>
</body>
</html>
