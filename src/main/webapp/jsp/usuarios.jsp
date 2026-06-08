<%-- esta pantalla administra los usuarios del sistema (crud completo). solo la ve un admin. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="usuarios" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">Usuarios</h1>
            <p class="page-subtitle">Cuentas que pueden ingresar al sistema</p>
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
            <h3 class="card-title">${empty formUsuario ? 'Agregar usuario' : 'Editar usuario'}</h3>
            <form method="post" action="${pageContext.request.contextPath}/usuarios">
                <c:if test="${not empty formUsuario}">
                    <input type="hidden" name="id" value="${formUsuario.id}"/>
                </c:if>
                <div class="form-group">
                    <label for="username">Usuario</label>
                    <input type="text" id="username" name="username" required minlength="3" value="${formUsuario.username}"/>
                </div>
                <div class="form-group">
                    <label for="nombreCompleto">Nombre completo</label>
                    <input type="text" id="nombreCompleto" name="nombreCompleto" required value="${formUsuario.nombreCompleto}"/>
                </div>
                <div class="form-group">
                    <label for="rol">Rol</label>
                    <select id="rol" name="rol">
                        <option value="admin" ${formUsuario.rol == 'admin' ? 'selected' : ''}>Administrador</option>
                        <option value="farmaceutico" ${formUsuario.rol == 'farmaceutico' || empty formUsuario ? 'selected' : ''}>Farmacéutico</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="password">${empty formUsuario ? 'Contraseña' : 'Nueva contraseña (opcional)'}</label>
                    <input type="password" id="password" name="password" minlength="4"
                           ${empty formUsuario ? 'required' : ''}
                           placeholder="${empty formUsuario ? '' : 'Dejar en blanco para no cambiarla'}"/>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">${empty formUsuario ? 'Guardar usuario' : 'Actualizar usuario'}</button>
                    <c:if test="${not empty formUsuario}">
                        <a class="btn btn-outline" href="${pageContext.request.contextPath}/usuarios">Cancelar</a>
                    </c:if>
                </div>
            </form>
        </section>

        <section class="card">
            <h3 class="card-title">Listado</h3>
            <c:choose>
                <c:when test="${empty usuarios}">
                    <p class="muted">No hay usuarios registrados.</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                        <tr><th>Usuario</th><th>Nombre</th><th>Rol</th><th>Acciones</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="u" items="${usuarios}">
                            <tr>
                                <td>${u.username}</td>
                                <td>${u.nombreCompleto}</td>
                                <td><span class="badge badge-listo">${u.rol}</span></td>
                                <td class="actions-cell">
                                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/usuarios?accion=editar&id=${u.id}">Editar</a>
                                    <c:if test="${u.id != sessionScope.usuarioLogueado.id}">
                                        <form method="post" action="${pageContext.request.contextPath}/usuarios" class="delete-form"
                                              onsubmit="return confirm('¿Eliminar este usuario?');">
                                            <input type="hidden" name="accion" value="eliminar"/>
                                            <input type="hidden" name="id" value="${u.id}"/>
                                            <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                        </form>
                                    </c:if>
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
