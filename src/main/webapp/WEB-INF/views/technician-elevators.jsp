<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ascensores asignados | FIX ELEVATOR SAS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<c:set var="activeNav" value="tecnico-ascensores"/>
<div class="app-layout">
    <%@ include file="fragments/sidebar.jspf" %>
    <div class="app-main">
        <%@ include file="fragments/topbar.jspf" %>
        <main class="page-content">
            <a class="back-link" href="${pageContext.request.contextPath}/dashboard">
                <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-arrow-left"></use></svg>
                Volver al panel
            </a>
            <div class="page-heading">
                <div>
                    <p class="page-eyebrow">Operación técnica</p>
                    <h1>Ascensores asignados</h1>
                    <p>Consulta los equipos vinculados a tu perfil y actualiza su estado.</p>
                </div>
            </div>
            <c:if test="${param.saved == '1'}">
                <div class="notice notice-success" role="status">
                    <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-check"></use></svg>
                    <p>Estado actualizado correctamente.</p>
                </div>
            </c:if>
            <section class="table-card" aria-label="Ascensores asignados">
                <div class="table-scroll">
                    <table class="data-table">
                        <thead>
                        <tr><th>Serial</th><th>Modelo</th><th>Ubicación</th><th>Estado</th><th>Actualizar estado</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${ascensores}" varStatus="loop">
                            <tr>
                                <td data-label="Serial"><c:out value="${item.serial}"/></td>
                                <td data-label="Modelo"><c:out value="${item.modelo}"/></td>
                                <td data-label="Ubicación"><c:out value="${item.ubicacion}"/></td>
                                <td data-label="Estado"><span class="status-pill"><c:out value="${item.estado}"/></span></td>
                                <td data-label="Actualizar estado">
                                    <form class="maintenance-inline-form" method="post" action="${pageContext.request.contextPath}/tecnico/ascensores">
                                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                                        <input type="hidden" name="serial" value="<c:out value='${item.serial}'/>">
                                        <label for="estado-${loop.index}">Nuevo estado</label>
                                        <input id="estado-${loop.index}" name="estado" type="text" maxlength="80"
                                               value="<c:out value='${item.estado}'/>" required>
                                        <button class="button button-primary button-small" type="submit">Actualizar</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty ascensores}">
                            <tr><td class="empty-cell" colspan="5">No hay ascensores asociados.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </section>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
</body>
</html>
