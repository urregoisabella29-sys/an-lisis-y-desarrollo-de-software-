package co.fixelevator.web;

import co.fixelevator.model.Rol;
import co.fixelevator.model.Usuario;
import co.fixelevator.persistence.CatalogDao;
import co.fixelevator.persistence.CatalogWriteDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AdminServlet.class.getName());
    private static final Map<String, String> TITLES = Map.of(
            "usuarios", "Usuarios",
            "tecnicos", "Técnicos",
            "clientes", "Clientes",
            "ascensores", "Ascensores",
            "mantenimientos", "Mantenimientos",
            "repuestos", "Repuestos");
    private final CatalogDao catalogDao = new CatalogDao();
    private final CatalogWriteDao writeDao = new CatalogWriteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String entity = entity(request);
        if (entity == null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        try {
            String action = request.getParameter("action");
            if ("new".equals(action)) {
                request.setAttribute("values", Map.of());
                request.setAttribute("editing", false);
                forwardForm(request, response, entity);
                return;
            }
            if ("edit".equals(action)) {
                Map<String, String> values = catalogDao.buscar(entity, request.getParameter("id"));
                if (values == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el registro.");
                    return;
                }
                request.setAttribute("values", values);
                request.setAttribute("editing", true);
                setSelectedTechnicians(request, entity, values);
                forwardForm(request, response, entity);
                return;
            }

            request.setAttribute("entity", entity);
            request.setAttribute("title", TITLES.get(entity));
            request.setAttribute("columns", columns(entity));
            request.setAttribute("rows", catalogDao.listar(entity));
            request.setAttribute("idField", idField(entity));
            request.setAttribute("csrfToken", AccessFilter.csrfToken(request));
            request.getRequestDispatcher("/WEB-INF/views/admin/list.jsp").forward(request, response);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudo consultar el catálogo " + entity, exception);
            response.sendError(
                    HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No se pudo consultar la base de datos.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String entity = entity(request);
        if (entity == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            if ("delete".equals(request.getParameter("action"))) {
                writeDao.eliminar(entity, request.getParameter("id"));
                response.sendRedirect(request.getContextPath() + "/admin/" + entity + "?message=deleted");
                return;
            }

            Map<String, String> data = formData(request);
            writeDao.guardar(
                    entity,
                    data,
                    request.getParameterValues("tecnicoIds"),
                    request.getParameterValues("repuestoCodes"),
                    AccessFilter.currentUser(request));
            response.sendRedirect(request.getContextPath() + "/admin/" + entity + "?message=saved");
        } catch (IllegalArgumentException exception) {
            request.setAttribute("error", exception.getMessage());
            request.setAttribute("values", formData(request));
            request.setAttribute("editing", request.getParameter("id") != null
                    && !request.getParameter("id").isBlank());
            try {
                forwardForm(request, response, entity);
            } catch (SQLException sqlException) {
                LOGGER.log(Level.SEVERE, "No se pudieron cargar opciones del formulario " + entity, sqlException);
                response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "No se pudieron cargar los datos del formulario.");
            }
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudo guardar el catálogo " + entity, exception);
            int status = exception.getSQLState() != null && exception.getSQLState().startsWith("23")
                    ? HttpServletResponse.SC_CONFLICT
                    : HttpServletResponse.SC_SERVICE_UNAVAILABLE;
            response.sendError(status, status == HttpServletResponse.SC_CONFLICT
                    ? "El registro ya existe o está relacionado con otros datos."
                    : "No se pudo completar la operación en la base de datos.");
        }
    }

    private void forwardForm(HttpServletRequest request, HttpServletResponse response, String entity)
            throws ServletException, IOException, SQLException {
        request.setAttribute("entity", entity);
        request.setAttribute("title", TITLES.get(entity));
        request.setAttribute("idField", idField(entity));
        request.setAttribute("csrfToken", AccessFilter.csrfToken(request));
        request.setAttribute("fields", fields(request, entity));
        request.getRequestDispatcher("/WEB-INF/views/admin/form.jsp").forward(request, response);
    }

    private List<Map<String, Object>> fields(HttpServletRequest request, String entity) throws SQLException {
        List<Map<String, Object>> fields = new ArrayList<>();
        switch (entity) {
            case "usuarios" -> {
                add(fields, "nombre", "Nombre", "text", true);
                add(fields, "correo", "Correo", "email", true);
                addSelect(fields, "rol", "Rol", true, List.of(
                        option("ADMINISTRADOR", "Administrador", false),
                        option("ASESOR_COMERCIAL", "Asesor Comercial", false)));
                add(fields, "clave", "Contraseña (mínimo 12 caracteres)", "password", !isEditing(request));
            }
            case "tecnicos" -> {
                add(fields, "nombre", "Nombre", "text", true);
                add(fields, "correo", "Correo", "email", true);
                add(fields, "clave", "Contraseña (mínimo 12 caracteres)", "password", !isEditing(request));
                add(fields, "especialidad", "Especialidad", "text", true);
                addSelect(fields, "disponibilidad", "Disponibilidad", true, List.of(
                        option("true", "Disponible", false),
                        option("false", "No disponible", false)));
            }
            case "clientes" -> {
                add(fields, "nombre", "Nombre", "text", true);
                add(fields, "correo", "Correo", "email", true);
                add(fields, "clave", "Contraseña (mínimo 12 caracteres)", "password", !isEditing(request));
                add(fields, "direccionFacturacion", "Dirección de facturación", "text", true);
                add(fields, "telefono", "Teléfono", "text", true);
                add(fields, "nitCedula", "NIT o cédula", "text", true);
                if (!Boolean.TRUE.equals(request.getAttribute("editing"))) {
                    add(fields, "ascensorSerial", "Serial del primer ascensor", "text", true);
                    add(fields, "ascensorModelo", "Modelo del primer ascensor", "text", true);
                    add(fields, "ascensorUbicacion", "Ubicación del primer ascensor", "text", true);
                    add(fields, "ascensorEstado", "Estado del primer ascensor", "text", true);
                    add(fields, "ascensorCapacidad", "Capacidad del primer ascensor", "number", true);
                    add(fields, "ascensorFechaInstalacion", "Fecha de instalación", "date", true);
                }
            }
            case "ascensores" -> {
                add(fields, "serial", "Serial", "text", true);
                add(fields, "modelo", "Modelo", "text", true);
                add(fields, "ubicacion", "Ubicación", "text", true);
                add(fields, "estado", "Estado", "text", true);
                add(fields, "capacidad", "Capacidad", "number", true);
                add(fields, "fechaInstalacion", "Fecha de instalación", "date", true);
                addSelect(fields, "clienteId", "Cliente", true, catalogDao.opciones("clientes"));
                List<Map<String, String>> technicianOptions = catalogDao.opciones("tecnicos");
                String originalSerial = request.getParameter("id");
                if (originalSerial == null) {
                    Object values = request.getAttribute("values");
                    if (values instanceof Map<?, ?> map) {
                        originalSerial = (String) map.get("serial");
                    }
                }
                Set<String> selected = new HashSet<>();
                if (originalSerial != null && !originalSerial.isBlank()) {
                    for (Map<String, String> row : catalogDao.tecnicosDelAscensor(originalSerial)) {
                        selected.add(row.get("valor"));
                    }
                }
                List<Map<String, String>> options = new ArrayList<>();
                for (Map<String, String> technician : technicianOptions) {
                    options.add(option(
                            technician.get("valor"),
                            technician.get("etiqueta"),
                            selected.contains(technician.get("valor"))));
                }
                addSelect(fields, "tecnicoIds", "Técnicos asociados", false, options, true);
            }
            case "mantenimientos" -> {
                add(fields, "fecha", "Fecha", "date", true);
                add(fields, "descripcion", "Descripción", "textarea", true);
                add(fields, "tipo", "Tipo", "text", true);
                add(fields, "stockMinimo", "Stock mínimo", "number", true);
                if (AccessFilter.currentUser(request).getRol() == Rol.ADMINISTRADOR) {
                    addSelect(fields, "tecnicoId", "Técnico", true, catalogDao.opciones("tecnicos"));
                }
                addSelect(fields, "ascensorSerial", "Ascensor", true, catalogDao.opciones("ascensores"));
                Set<String> selectedSpares = new HashSet<>();
                String[] submittedCodes = request.getParameterValues("repuestoCodes");
                if (submittedCodes != null) {
                    selectedSpares.addAll(List.of(submittedCodes));
                } else if ("GET".equalsIgnoreCase(request.getMethod())) {
                    Object values = request.getAttribute("values");
                    if (values instanceof Map<?, ?> map && map.get("idTicket") != null) {
                        String ticketId = (String) map.get("idTicket");
                        if (ticketId.matches("[0-9]+")) {
                            for (Map<String, String> row
                                    : catalogDao.repuestosDelMantenimiento(Integer.parseInt(ticketId))) {
                                selectedSpares.add(row.get("valor"));
                            }
                        }
                    }
                }
                List<Map<String, String>> spareOptions = new ArrayList<>();
                for (Map<String, String> spare : catalogDao.opciones("repuestos")) {
                    spareOptions.add(option(
                            spare.get("valor"),
                            spare.get("etiqueta"),
                            selectedSpares.contains(spare.get("valor"))));
                }
                addSelect(fields, "repuestoCodes", "Repuestos asociados", false, spareOptions, true);
            }
            case "repuestos" -> {
                add(fields, "codigo", "Código", "text", true);
                add(fields, "cantidadStock", "Cantidad en stock", "number", true);
            }
            default -> throw new IllegalArgumentException("Entidad desconocida.");
        }
        return fields;
    }

    private List<Map<String, Object>> columns(String entity) {
        List<Map<String, Object>> columns = new ArrayList<>();
        switch (entity) {
            case "usuarios" -> {
                column(columns, "id", "ID");
                column(columns, "nombre", "Nombre");
                column(columns, "correo", "Correo");
                column(columns, "rol", "Rol");
            }
            case "tecnicos" -> {
                column(columns, "id", "ID");
                column(columns, "nombre", "Nombre");
                column(columns, "correo", "Correo");
                column(columns, "especialidad", "Especialidad");
                column(columns, "disponibilidad", "Disponible");
            }
            case "clientes" -> {
                column(columns, "id", "ID");
                column(columns, "nombre", "Nombre");
                column(columns, "correo", "Correo");
                column(columns, "direccionFacturacion", "Dirección");
                column(columns, "telefono", "Teléfono");
                column(columns, "nitCedula", "NIT/Cédula");
            }
            case "ascensores" -> {
                column(columns, "serial", "Serial");
                column(columns, "modelo", "Modelo");
                column(columns, "ubicacion", "Ubicación");
                column(columns, "estado", "Estado");
                column(columns, "capacidad", "Capacidad");
                column(columns, "fechaInstalacion", "Instalación");
                column(columns, "clienteNombre", "Cliente");
            }
            case "mantenimientos" -> {
                column(columns, "idTicket", "Ticket");
                column(columns, "fecha", "Fecha");
                column(columns, "tipo", "Tipo");
                column(columns, "tecnicoNombre", "Técnico");
                column(columns, "ascensorSerial", "Ascensor");
                column(columns, "descripcion", "Descripción");
                column(columns, "stockMinimo", "Stock mínimo");
            }
            case "repuestos" -> {
                column(columns, "codigo", "Código");
                column(columns, "cantidadStock", "Cantidad");
            }
            default -> throw new IllegalArgumentException("Entidad desconocida.");
        }
        return columns;
    }

    private Map<String, String> formData(HttpServletRequest request) {
        Map<String, String> data = new LinkedHashMap<>();
        for (String name : List.of(
                "id", "nombre", "correo", "clave", "rol", "especialidad", "disponibilidad",
                "direccionFacturacion", "telefono", "nitCedula", "ascensorSerial", "ascensorModelo",
                "ascensorUbicacion", "ascensorEstado", "ascensorCapacidad", "ascensorFechaInstalacion",
                "serial", "originalSerial", "modelo", "ubicacion", "estado", "capacidad",
                "fechaInstalacion", "clienteId", "idTicket", "fecha", "descripcion", "tipo",
                "stockMinimo", "tecnicoId", "ascensorSerial", "codigo", "originalCodigo",
                "cantidadStock")) {
            String value = request.getParameter(name);
            if (value != null) {
                data.put(name, value);
            }
        }
        String id = data.get("id");
        if (id != null && !id.isBlank()) {
            String entity = entity(request);
            if ("ascensores".equals(entity) && !data.containsKey("originalSerial")) {
                data.put("originalSerial", id);
            } else if ("repuestos".equals(entity) && !data.containsKey("originalCodigo")) {
                data.put("originalCodigo", id);
            } else if ("mantenimientos".equals(entity) && !data.containsKey("idTicket")) {
                data.put("idTicket", id);
            } else if (("tecnicos".equals(entity) || "clientes".equals(entity))
                    && !data.containsKey("id")) {
                data.put("id", id);
            }
        }
        return data;
    }

    private void setSelectedTechnicians(
            HttpServletRequest request, String entity, Map<String, String> values) throws SQLException {
        request.setAttribute("values", values);
        if ("ascensores".equals(entity)) {
            request.setAttribute("editing", true);
        }
    }

    private String entity(HttpServletRequest request) {
        String path = request.getPathInfo();
        if (path == null || "/".equals(path)) {
            return null;
        }
        String value = path.substring(1);
        return TITLES.containsKey(value) ? value : null;
    }

    private boolean isEditing(HttpServletRequest request) {
        return Boolean.TRUE.equals(request.getAttribute("editing"));
    }

    private String idField(String entity) {
        return switch (entity) {
            case "usuarios", "tecnicos", "clientes" -> "id";
            case "ascensores" -> "serial";
            case "mantenimientos" -> "idTicket";
            case "repuestos" -> "codigo";
            default -> throw new IllegalArgumentException("Entidad desconocida.");
        };
    }

    private void add(List<Map<String, Object>> fields, String name, String label, String type, boolean required) {
        Map<String, Object> field = new LinkedHashMap<>();
        field.put("name", name);
        field.put("label", label);
        field.put("type", type);
        field.put("required", required);
        fields.add(field);
    }

    private void addSelect(
            List<Map<String, Object>> fields,
            String name,
            String label,
            boolean required,
            List<Map<String, String>> options) {
        addSelect(fields, name, label, required, options, false);
    }

    private void addSelect(
            List<Map<String, Object>> fields,
            String name,
            String label,
            boolean required,
            List<Map<String, String>> options,
            boolean multiple) {
        Map<String, Object> field = new LinkedHashMap<>();
        field.put("name", name);
        field.put("label", label);
        field.put("type", "select");
        field.put("required", required);
        field.put("multiple", multiple);
        field.put("options", options);
        fields.add(field);
    }

    private Map<String, String> option(String value, String label, boolean selected) {
        Map<String, String> option = new LinkedHashMap<>();
        option.put("valor", value);
        option.put("etiqueta", label);
        option.put("selected", Boolean.toString(selected));
        return option;
    }

    private void column(List<Map<String, Object>> columns, String key, String label) {
        Map<String, Object> column = new LinkedHashMap<>();
        column.put("key", key);
        column.put("label", label);
        columns.add(column);
    }
}
