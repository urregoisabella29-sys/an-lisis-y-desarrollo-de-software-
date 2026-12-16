<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mis equipos | FIX ELEVATOR SAS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<c:set var="activeNav" value="cliente-ascensores"/>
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
                    <p class="page-eyebrow">Mi cuenta</p>
                    <h1>Mis ascensores</h1>
                    <p>Consulta tus equipos registrados y su historial de mantenimientos.</p>
                </div>
            </div>
            <div class="two-tables">
                <section aria-labelledby="client-elevators-title">
                    <div class="section-heading">
                        <h2 id="client-elevators-title">Equipos asociados</h2>
                    </div>
                    <div class="table-card">
                        <div class="table-scroll">
                            <table class="data-table">
                                <thead>
                                <tr><th>Serial</th><th>Modelo</th><th>Ubicación</th><th>Estado</th><th>Capacidad</th><th>Instalación</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="item" items="${ascensores}">
                                    <tr>
                                        <td data-label="Serial"><c:out value="${item.serial}"/></td>
                                        <td data-label="Modelo"><c:out value="${item.modelo}"/></td>
                                        <td data-label="Ubicación"><c:out value="${item.ubicacion}"/></td>
                                        <td data-label="Estado"><span class="status-pill"><c:out value="${item.estado}"/></span></td>
                                        <td data-label="Capacidad"><c:out value="${item.capacidad}"/></td>
                                        <td data-label="Instalación"><c:out value="${item.fechaInstalacion}"/></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty ascensores}">
                                    <tr><td class="empty-cell" colspan="6">No hay ascensores asociados.</td></tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </section>
                <section aria-labelledby="client-maintenance-title">
                    <div class="section-heading">
                        <h2 id="client-maintenance-title">Mantenimientos asociados</h2>
                    </div>
                    <div class="table-card">
                        <div class="table-scroll">
                            <table class="data-table">
                                <thead>
                                <tr><th>Ticket</th><th>Fecha</th><th>Tipo</th><th>Ascensor</th><th>Descripción</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="item" items="${mantenimientos}">
                                    <tr>
                                        <td data-label="Ticket"><c:out value="${item.idTicket}"/></td>
                                        <td data-label="Fecha"><c:out value="${item.fecha}"/></td>
                                        <td data-label="Tipo"><c:out value="${item.tipo}"/></td>
                                        <td data-label="Ascensor"><c:out value="${item.ascensorSerial}"/></td>
                                        <td data-label="Descripción"><c:out value="${item.descripcion}"/></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty mantenimientos}">
                                    <tr><td class="empty-cell" colspan="5">No hay mantenimientos asociados.</td></tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </section>
            </div>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
</body>
</html>
