<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | FIX ELEVATOR SAS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<c:set var="activeNav" value="${entity}"/>
<div class="app-layout">
    <%@ include file="../fragments/sidebar.jspf" %>
    <div class="app-main">
        <%@ include file="../fragments/topbar.jspf" %>
        <main class="page-content">
            <a class="back-link" href="${pageContext.request.contextPath}/dashboard">
                <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-arrow-left"></use></svg>
                Volver al panel
            </a>
            <div class="page-heading">
                <div>
                    <p class="page-eyebrow">Administración de catálogos</p>
                    <h1><c:out value="${title}"/></h1>
                    <p>Consulta y gestiona la información registrada en el sistema.</p>
                </div>
                <div class="page-actions">
                    <a class="button button-primary" href="${pageContext.request.contextPath}/admin/${entity}?action=new">
                        <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-plus"></use></svg>
                        Crear registro
                    </a>
                </div>
            </div>
            <c:if test="${param.message == 'saved'}">
                <div class="notice notice-success" role="status">
                    <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-check"></use></svg>
                    <p>Registro guardado correctamente.</p>
                </div>
            </c:if>
            <c:if test="${param.message == 'deleted'}">
                <div class="notice notice-success" role="status">
                    <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-check"></use></svg>
                    <p>Registro eliminado correctamente.</p>
                </div>
            </c:if>
            <section class="table-card" aria-label="Listado de registros">
                <div class="table-scroll">
                    <table class="data-table">
                        <thead>
                        <tr>
                            <c:forEach var="column" items="${columns}">
                                <th scope="col"><c:out value="${column.label}"/></th>
                            </c:forEach>
                            <th scope="col">Acciones</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="row" items="${rows}">
                            <c:url var="editUrl" value="/admin/${entity}">
                                <c:param name="action" value="edit"/>
                                <c:param name="id" value="${row[idField]}"/>
                            </c:url>
                            <tr>
                                <c:forEach var="column" items="${columns}">
                                    <td data-label="<c:out value='${column.label}'/>">
                                        <c:choose>
                                            <c:when test="${column.key == 'disponibilidad'}">
                                                <span class="status-pill ${row[column.key] == 'true' ? 'is-available' : 'is-unavailable'}">
                                                    <c:out value="${row[column.key] == 'true' ? 'Disponible' : 'No disponible'}"/>
                                                </span>
                                            </c:when>
                                            <c:when test="${column.key == 'estado'}">
                                                <span class="status-pill"><c:out value="${row[column.key]}"/></span>
                                            </c:when>
                                            <c:otherwise><c:out value="${row[column.key]}"/></c:otherwise>
                                        </c:choose>
                                    </td>
                                </c:forEach>
                                <td class="actions-cell" data-label="Acciones">
                                    <div class="action-group">
                                        <a class="button button-secondary button-small" href="<c:out value='${editUrl}'/>">
                                            <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-edit"></use></svg>
                                            Editar
                                        </a>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/${entity}"
                                              onsubmit="return confirm('¿Eliminar este registro?');">
                                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="<c:out value='${row[idField]}'/>">
                                            <button class="button button-danger button-small" type="submit">
                                                <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-trash"></use></svg>
                                                Eliminar
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty rows}">
                            <tr><td class="empty-cell" colspan="${fn:length(columns) + 1}">No hay registros.</td></tr>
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
