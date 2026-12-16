<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mantenimientos | FIX ELEVATOR SAS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<c:set var="activeNav" value="tecnico-mantenimientos"/>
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
                    <h1>Mis mantenimientos</h1>
                    <p>Consulta tus servicios asignados o registra una intervención.</p>
                </div>
            </div>
            <c:if test="${param.saved == '1'}">
                <div class="notice notice-success" role="status">
                    <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-check"></use></svg>
                    <p>Mantenimiento guardado correctamente.</p>
                </div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="notice notice-error" role="alert">
                    <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-info"></use></svg>
                    <p><c:out value="${error}"/></p>
                </div>
            </c:if>
            <section aria-labelledby="maintenance-list-title">
                <div class="section-heading">
                    <h2 id="maintenance-list-title">Servicios asignados</h2>
                </div>
                <div class="table-card">
                    <div class="table-scroll">
                        <table class="data-table">
                            <thead>
                            <tr><th>Ticket</th><th>Fecha</th><th>Tipo</th><th>Ascensor</th><th>Descripción</th><th>Acción</th></tr>
                            </thead>
                            <tbody>
                            <c:forEach var="item" items="${mantenimientos}">
                                <c:url var="editUrl" value="/tecnico/mantenimientos">
                                    <c:param name="action" value="edit"/>
                                    <c:param name="id" value="${item.idTicket}"/>
                                </c:url>
                                <tr>
                                    <td data-label="Ticket"><c:out value="${item.idTicket}"/></td>
                                    <td data-label="Fecha"><c:out value="${item.fecha}"/></td>
                                    <td data-label="Tipo"><c:out value="${item.tipo}"/></td>
                                    <td data-label="Ascensor"><c:out value="${item.ascensorSerial}"/></td>
                                    <td data-label="Descripción"><c:out value="${item.descripcion}"/></td>
                                    <td class="actions-cell" data-label="Acción">
                                        <a class="button button-secondary button-small" href="<c:out value='${editUrl}'/>">
                                            <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-edit"></use></svg>
                                            Editar
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty mantenimientos}">
                                <tr><td class="empty-cell" colspan="6">No hay mantenimientos asignados.</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </section>

            <section class="form-card maintenance-form-card" aria-labelledby="maintenance-form-title">
                <div class="section-heading">
                    <h2 id="maintenance-form-title">
                        <c:choose><c:when test="${editing}">Editar mantenimiento</c:when><c:otherwise>Registrar mantenimiento</c:otherwise></c:choose>
                    </h2>
                </div>
                <form method="post" action="${pageContext.request.contextPath}/tecnico/mantenimientos">
                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                    <input type="hidden" name="idTicket" value="<c:out value='${values.idTicket}'/>">
                    <div class="form-grid">
                        <div class="form-field">
                            <label for="fecha">Fecha</label>
                            <input id="fecha" name="fecha" type="date" value="<c:out value='${values.fecha}'/>" required>
                        </div>
                        <div class="form-field">
                            <label for="tipo">Tipo</label>
                            <input id="tipo" name="tipo" type="text" maxlength="80" value="<c:out value='${values.tipo}'/>" required>
                        </div>
                        <div class="form-field field-full">
                            <label for="descripcion">Descripción</label>
                            <textarea id="descripcion" name="descripcion" maxlength="4000" required><c:out value="${values.descripcion}"/></textarea>
                        </div>
                        <div class="form-field">
                            <label for="stockMinimo">Stock mínimo</label>
                            <input id="stockMinimo" name="stockMinimo" type="number" min="0"
                                   value="<c:out value='${values.stockMinimo}'/>" required>
                        </div>
                        <div class="form-field">
                            <label for="ascensorSerial">Ascensor asociado</label>
                            <select id="ascensorSerial" name="ascensorSerial" required>
                                <option value="">Seleccione...</option>
                                <c:forEach var="elevator" items="${ascensores}">
                                    <option value="<c:out value='${elevator.valor}'/>"
                                        <c:if test="${values.ascensorSerial == elevator.valor}">selected</c:if>>
                                        <c:out value="${elevator.etiqueta}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-field field-full">
                            <label for="repuestoCodes">Repuestos asociados</label>
                            <select id="repuestoCodes" name="repuestoCodes" multiple>
                                <c:forEach var="spare" items="${repuestoOptions}">
                                    <option value="<c:out value='${spare.valor}'/>"
                                        <c:if test="${selectedSpareCodes.contains(spare.valor)}">selected</c:if>>
                                        <c:out value="${spare.etiqueta}"/>
                                    </option>
                                </c:forEach>
                            </select>
                            <p class="form-help">Usa Ctrl o Cmd para seleccionar varios repuestos.</p>
                        </div>
                    </div>
                    <p class="form-callout">
                        <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-info"></use></svg>
                        La asociación no descuenta inventario; los movimientos y alertas están aplazados.
                    </p>
                    <div class="form-actions">
                        <button class="button button-primary" type="submit">
                            <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-check"></use></svg>
                            Guardar mantenimiento
                        </button>
                    </div>
                </form>
            </section>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
</body>
</html>
