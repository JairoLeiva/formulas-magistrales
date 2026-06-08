<%-- esta pantalla muestra el stock de insumos, usa jstl para indicar stock bajo o disponible
     y permite crear, editar y eliminar insumos (crud completo). --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="insumos" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">Insumos / Stock</h1>
            <p class="page-subtitle">Componentes activos disponibles</p>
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
            <h3 class="card-title">${empty insumoEditar ? 'Agregar insumo' : 'Editar insumo'}</h3>
            <form method="post" action="${pageContext.request.contextPath}/insumos">
                <input type="hidden" name="accion" value="guardar"/>
                <c:if test="${not empty insumoEditar}">
                    <input type="hidden" name="id" value="${insumoEditar.id}"/>
                </c:if>
                <div class="form-group">
                    <label for="nombre">Nombre</label>
                    <input type="text" id="nombre" name="nombre" required minlength="2"
                           value="${insumoEditar.nombre}" placeholder="Ej: Acido Salicilico"/>
                </div>
                <div class="form-group">
                    <label for="descripcion">Descripción</label>
                    <textarea id="descripcion" name="descripcion" rows="2">${insumoEditar.descripcion}</textarea>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="stockGramos">Stock</label>
                        <input type="number" id="stockGramos" name="stockGramos" step="0.01" min="0"
                               required value="${insumoEditar.stockGramos}"/>
                    </div>
                    <div class="form-group">
                        <label for="unidad">Unidad</label>
                        <select id="unidad" name="unidad">
                            <option value="g" ${insumoEditar.unidad == 'g' ? 'selected' : ''}>g</option>
                            <option value="ml" ${insumoEditar.unidad == 'ml' ? 'selected' : ''}>ml</option>
                        </select>
                    </div>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">${empty insumoEditar ? 'Guardar insumo' : 'Actualizar insumo'}</button>
                    <c:if test="${not empty insumoEditar}">
                        <a class="btn btn-outline" href="${pageContext.request.contextPath}/insumos">Cancelar</a>
                    </c:if>
                </div>
            </form>
        </section>

        <section class="card">
            <h3 class="card-title">Listado</h3>
            <c:choose>
                <c:when test="${empty insumos}">
                    <p class="muted">No hay insumos registrados.</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                        <tr><th>Insumo</th><th>Stock</th><th>Unidad</th><th>Estado</th><th>Acciones</th></tr>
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
                                <td class="actions-cell">
                                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/insumos?accion=editar&id=${i.id}">Editar</a>
                                    <form method="post" action="${pageContext.request.contextPath}/insumos" class="delete-form"
                                          onsubmit="return confirm('¿Eliminar este insumo?');">
                                        <input type="hidden" name="accion" value="eliminar"/>
                                        <input type="hidden" name="id" value="${i.id}"/>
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
