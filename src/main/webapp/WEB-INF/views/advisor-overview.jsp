<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Consulta comercial | FIX ELEVATOR SAS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<c:set var="activeNav" value="asesor-clientes"/>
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
                    <p class="page-eyebrow">Gestión comercial</p>
                    <h1>Consulta de clientes</h1>
                    <p>Información de clientes y equipos disponible para tu perfil.</p>
                </div>
            </div>
            <div class="two-tables">
                <section aria-labelledby="advisor-clients-title">
                    <div class="section-heading">
                        <h2 id="advisor-clients-title">Clientes</h2>
                    </div>
                    <div class="table-card">
                        <div class="table-scroll">
                            <table class="data-table">
                                <thead>
                                <tr><th>Nombre</th><th>Correo</th><th>NIT/Cédula</th><th>Teléfono</th><th>Dirección</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="item" items="${clientes}">
                                    <tr>
                                        <td data-label="Nombre"><c:out value="${item.nombre}"/></td>
                                        <td data-label="Correo"><c:out value="${item.correo}"/></td>
                                        <td data-label="NIT/Cédula"><c:out value="${item.nitCedula}"/></td>
                                        <td data-label="Teléfono"><c:out value="${item.telefono}"/></td>
                                        <td data-label="Dirección"><c:out value="${item.direccionFacturacion}"/></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty clientes}">
                                    <tr><td class="empty-cell" colspan="5">No hay clientes registrados.</td></tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </section>
                <section aria-labelledby="advisor-elevators-title">
                    <div class="section-heading">
                        <h2 id="advisor-elevators-title">Ascensores</h2>
                    </div>
                    <div class="table-card">
                        <div class="table-scroll">
                            <table class="data-table">
                                <thead>
                                <tr><th>Serial</th><th>Modelo</th><th>Estado</th><th>Cliente</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="item" items="${ascensores}">
                                    <tr>
                                        <td data-label="Serial"><c:out value="${item.serial}"/></td>
                                        <td data-label="Modelo"><c:out value="${item.modelo}"/></td>
                                        <td data-label="Estado"><span class="status-pill"><c:out value="${item.estado}"/></span></td>
                                        <td data-label="Cliente"><c:out value="${item.clienteNombre}"/></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty ascensores}">
                                    <tr><td class="empty-cell" colspan="4">No hay ascensores registrados.</td></tr>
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
