<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:choose><c:when test="${editing}">Editar</c:when><c:otherwise>Crear</c:otherwise></c:choose>
        <c:out value="${title}"/> | FIX ELEVATOR SAS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<c:set var="activeNav" value="${entity}"/>
<div class="app-layout">
    <%@ include file="../fragments/sidebar.jspf" %>
    <div class="app-main">
        <%@ include file="../fragments/topbar.jspf" %>
        <main class="page-content">
            <a class="back-link" href="${pageContext.request.contextPath}/admin/${entity}">
                <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-arrow-left"></use></svg>
                Volver al listado
            </a>
            <div class="page-heading">
                <div>
                    <p class="page-eyebrow">Administración de catálogos</p>
                    <h1><c:choose><c:when test="${editing}">Editar</c:when><c:otherwise>Crear</c:otherwise></c:choose>
                        <c:out value="${title}"/></h1>
                    <p>Completa la información del registro y guarda los cambios.</p>
                </div>
            </div>
            <c:if test="${not empty error}">
                <div class="notice notice-error" role="alert">
                    <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-info"></use></svg>
                    <p><c:out value="${error}"/></p>
                </div>
            </c:if>
            <form class="form-card" method="post" action="${pageContext.request.contextPath}/admin/${entity}">
                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                <input type="hidden" name="id" value="<c:out value='${values[idField]}'/>">
                <c:if test="${entity == 'ascensores' and editing}">
                    <input type="hidden" name="originalSerial" value="<c:out value='${values.serial}'/>">
                </c:if>
                <c:if test="${entity == 'repuestos' and editing}">
                    <input type="hidden" name="originalCodigo" value="<c:out value='${values.codigo}'/>">
                </c:if>
                <div class="form-grid">
                    <c:forEach var="field" items="${fields}">
                        <c:set var="fieldValue" value="${values[field.name]}"/>
                        <div class="${field.type == 'textarea' or field.multiple ? 'form-field field-full' : 'form-field'}">
                            <label for="${field.name}"><c:out value="${field.label}"/></label>
                            <c:choose>
                                <c:when test="${field.type == 'select'}">
                                    <select id="${field.name}" name="${field.name}"
                                            <c:if test="${field.multiple}">multiple</c:if>
                                            <c:if test="${field.required}">required</c:if>>
                                        <c:if test="${not field.multiple}">
                                            <option value="">Seleccione...</option>
                                        </c:if>
                                        <c:forEach var="option" items="${field.options}">
                                            <option value="<c:out value='${option.valor}'/>"
                                                <c:if test="${option.selected == 'true' or fieldValue == option.valor}">selected</c:if>>
                                                <c:out value="${option.etiqueta}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                </c:when>
                                <c:when test="${field.type == 'textarea'}">
                                    <textarea id="${field.name}" name="${field.name}" maxlength="4000"
                                              <c:if test="${field.required}">required</c:if>><c:out value="${fieldValue}"/></textarea>
                                </c:when>
                                <c:otherwise>
                                    <input id="${field.name}" name="${field.name}" type="${field.type}"
                                           <c:if test="${field.type != 'password'}">value="<c:out value='${fieldValue}'/>"</c:if>
                                           <c:if test="${field.required}">required</c:if>
                                           <c:if test="${field.type == 'password'}">maxlength="256"</c:if>
                                           <c:if test="${field.type == 'number' and (field.name == 'capacidad' or field.name == 'ascensorCapacidad')}">min="1"</c:if>
                                           <c:if test="${field.type == 'number' and field.name != 'capacidad' and field.name != 'ascensorCapacidad'}">min="0"</c:if>
                                           <c:if test="${field.type == 'email'}">maxlength="190"</c:if>>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </c:forEach>
                </div>
                <c:if test="${entity == 'ascensores'}">
                    <p class="form-callout">
                        <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-info"></use></svg>
                        La asociación Técnico–Ascensor admite los técnicos que selecciones; no se fija una multiplicidad máxima.
                    </p>
                </c:if>
                <c:if test="${entity == 'mantenimientos'}">
                    <p class="form-callout">
                        <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-info"></use></svg>
                        La asociación con repuestos no descuenta existencias; los movimientos y alertas están aplazados.
                    </p>
                </c:if>
                <c:if test="${entity == 'clientes' and not editing}">
                    <p class="form-callout">
                        <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-info"></use></svg>
                        El alta inicial incluye el primer ascensor asociado al cliente.
                    </p>
                </c:if>
                <div class="form-actions">
                    <a class="button button-secondary" href="${pageContext.request.contextPath}/admin/${entity}">Cancelar</a>
                    <button class="button button-primary" type="submit">
                        <svg class="icon" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons.svg#icon-check"></use></svg>
                        Guardar
                    </button>
                </div>
            </form>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
</body>
</html>
