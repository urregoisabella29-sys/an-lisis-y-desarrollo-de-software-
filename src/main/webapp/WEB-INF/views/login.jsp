<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión | FIX ELEVATOR SAS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body class="login-page">
<main class="login-layout">
    <section class="login-brand-panel" aria-label="FIX ELEVATOR SAS">
        <img class="login-logo" src="${pageContext.request.contextPath}/assets/images/fix-elevator-logo.jpeg"
             alt="FIX ELEVATOR SAS, comprometidos por su seguridad" width="460" height="307">
        <div class="login-brand-copy">
            <strong>Seguridad en cada nivel.</strong>
            <p>Gestión confiable para el mantenimiento y la operación de ascensores.</p>
        </div>
    </section>
    <section class="login-card-panel" aria-labelledby="login-title">
        <p class="login-eyebrow">Acceso seguro</p>
        <h1 id="login-title">Bienvenido</h1>
        <p class="login-intro">Ingresa a tu espacio de trabajo FIX ELEVATOR.</p>
        <c:if test="${not empty error}">
            <div class="notice notice-error" role="alert">
                <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-info"></use></svg>
                <p><c:out value="${error}"/></p>
            </div>
        </c:if>
        <form class="login-form" method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-field">
                <label for="correo">Correo electrónico</label>
                <div class="input-wrap">
                    <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-mail"></use></svg>
                    <input id="correo" name="correo" type="email" maxlength="190" autocomplete="username" required>
                </div>
            </div>
            <div class="form-field">
                <label for="clave">Contraseña</label>
                <div class="input-wrap">
                    <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-lock"></use></svg>
                    <input id="clave" name="clave" type="password" maxlength="256" autocomplete="current-password" required>
                    <button class="password-toggle" type="button" aria-label="Mostrar contraseña" aria-controls="clave"
                            aria-pressed="false" data-password-toggle
                            data-icon-eye="${pageContext.request.contextPath}/assets/icons.svg#icon-eye"
                            data-icon-eye-off="${pageContext.request.contextPath}/assets/icons.svg#icon-eye-off">
                        <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-eye"></use></svg>
                    </button>
                </div>
            </div>
            <button class="button button-primary button-block" type="submit">
                Ingresar
                <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-arrow-right"></use></svg>
            </button>
        </form>
        <p class="login-footer">
            <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-shield"></use></svg>
            Tu acceso está protegido.
        </p>
    </section>
</main>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
</body>
</html>
