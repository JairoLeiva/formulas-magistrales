<%-- esta es la pantalla de inicio de sesion. el formulario envia usuario y clave al loginservlet.
     diseno split-screen: panel de marca a la izquierda, formulario a la derecha, como una pagina
     de una tienda o empresa real, no un card flotante centrado. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <title>Iniciar sesión - Fórmulas Magistrales</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
</head>
<body class="login-body">

<div class="login-split">

    <div class="login-brand-panel">
        <div class="login-brand-mark">
            <svg width="34" height="34" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6">
                <path d="M12 2c-4 6-6 9-6 13a6 6 0 0 0 12 0c0-4-2-7-6-13z"/>
            </svg>
            <span>Fórmulas Magistrales</span>
        </div>
        <p class="login-brand-quote">
            "Cada fórmula es un preparado único, pensado para la piel de un paciente en particular."
        </p>
        <div class="login-brand-foot">Farmacia Dermatológica &middot; Preparados magistrales a medida</div>
    </div>

    <div class="login-form-panel">
        <div class="login-form-wrap">
            <p class="login-eyebrow">Acceso al sistema</p>
            <h1>Bienvenido de nuevo</h1>
            <p class="subtitle">Ingresa tus credenciales para continuar</p>

            <c:if test="${not empty error}">
                <div class="alert alert-error">${error}</div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/login">
                <div class="form-group">
                    <label for="username">Usuario</label>
                    <input type="text" id="username" name="username" required autofocus/>
                </div>
                <div class="form-group">
                    <label for="password">Contraseña</label>
                    <input type="password" id="password" name="password" required/>
                </div>
                <button type="submit" class="btn btn-primary btn-block">Ingresar</button>
            </form>
        </div>
    </div>

</div>

</body>
</html>
