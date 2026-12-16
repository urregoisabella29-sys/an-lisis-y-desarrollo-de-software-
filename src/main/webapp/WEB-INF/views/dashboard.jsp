<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Panel de control | FIX ELEVATOR SAS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<c:set var="activeNav" value="dashboard"/>
<div class="app-layout">
    <%@ include file="fragments/sidebar.jspf" %>
    <div class="app-main">
        <%@ include file="fragments/topbar.jspf" %>
        <main class="page-content">
            <div class="page-heading">
                <div>
                    <p class="page-eyebrow">Panel de control</p>
                    <h1>Bienvenida/o, <c:out value="${usuario.nombre}"/></h1>
                    <p>Resumen operativo y accesos de acuerdo con tu perfil.</p>
                </div>
            </div>
            <div id="react-dashboard"
                 data-role="<c:out value='${usuario.rol}'/>"
                 data-context-path="<c:out value='${pageContext.request.contextPath}'/>"
                 data-clients-count="<c:out value='${clientesCount}'/>"
                 data-technicians-count="<c:out value='${tecnicosCount}'/>"
                 data-elevators-count="<c:out value='${ascensoresCount}'/>"
                 data-maintenance-count="<c:out value='${mantenimientosCount}'/>"
                 aria-label="Panel de control"></div>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
<script type="module" src="${pageContext.request.contextPath}/assets/react/dashboard.js"></script>
</body>
</html>
