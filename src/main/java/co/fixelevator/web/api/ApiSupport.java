package co.fixelevator.web.api;

import co.fixelevator.model.Rol;
import co.fixelevator.model.Usuario;
import co.fixelevator.web.AccessFilter;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ApiSupport {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ApiSupport() {
    }

    public static Map<String, Object> readJsonObject(HttpServletRequest request) throws IOException {
        try {
            Map<String, Object> value = MAPPER.readValue(request.getInputStream(),
                    new TypeReference<Map<String, Object>>() { });
            return value == null ? new LinkedHashMap<>() : value;
        } catch (IOException exception) {
            throw new IllegalArgumentException("El cuerpo JSON no es válido.", exception);
        }
    }

    public static Map<String, String> stringMap(Map<String, Object> input) {
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : input.entrySet()) {
            Object value = entry.getValue();
            if (value != null) {
                result.put(entry.getKey(), value.toString());
            }
        }
        return result;
    }

    public static String[] stringArray(Map<String, Object> input, String name) {
        Object value = input.get(name);
        if (value == null) {
            return null;
        }
        if (!(value instanceof List<?> values)) {
            throw new IllegalArgumentException("El campo " + name + " debe ser una lista.");
        }
        List<String> result = new ArrayList<>();
        for (Object item : values) {
            if (item == null) {
                throw new IllegalArgumentException("El campo " + name + " contiene valores nulos.");
            }
            result.add(item.toString());
        }
        return result.toArray(String[]::new);
    }

    public static String pathId(HttpServletRequest request) {
        String path = request.getPathInfo();
        if (path == null || "/".equals(path)) {
            return null;
        }
        String[] parts = path.substring(1).split("/");
        return parts.length == 0 ? null : parts[0];
    }

    public static boolean statusAction(HttpServletRequest request) {
        String path = request.getPathInfo();
        return path != null && path.endsWith("/status");
    }

    public static Usuario currentUser(HttpServletRequest request) {
        return AccessFilter.currentUser(request);
    }

    public static boolean isAllowed(Usuario user, Rol... roles) {
        if (user == null) {
            return false;
        }
        for (Rol role : roles) {
            if (user.getRol() == role) {
                return true;
            }
        }
        return false;
    }

    public static void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        MAPPER.writeValue(response.getWriter(), body);
    }

    public static void handleError(HttpServletResponse response, Exception exception) throws IOException {
        if (exception instanceof IllegalArgumentException) {
            writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    error("VALIDATION_ERROR", exception.getMessage()));
        } else if (exception instanceof SQLException) {
            SQLException sql = (SQLException) exception;
            int status = sql.getSQLState() != null && sql.getSQLState().startsWith("23")
                    ? HttpServletResponse.SC_CONFLICT
                    : HttpServletResponse.SC_SERVICE_UNAVAILABLE;
            writeJson(response, status,
                    error(status == HttpServletResponse.SC_CONFLICT
                            ? "CONFLICT"
                            : "DATABASE_ERROR",
                            status == HttpServletResponse.SC_CONFLICT
                                    ? "El registro ya existe o está relacionado con otros datos."
                                    : "No fue posible completar la operación con la base de datos."));
        } else {
            writeJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    error("INTERNAL_ERROR", "Ocurrió un error interno."));
        }
    }

    public static Map<String, Object> error(String code, String message) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("code", code);
        detail.put("message", message);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", detail);
        return body;
    }

    public static Map<String, Object> normalizeMap(Map<String, String> row, String entity) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : row.entrySet()) {
            result.put(entry.getKey(), normalizeValue(entity, entry.getKey(), entry.getValue()));
        }
        return result;
    }

    public static List<Map<String, Object>> normalizeList(List<Map<String, String>> rows, String entity) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, String> row : rows) {
            result.add(normalizeMap(row, entity));
        }
        return result;
    }

    private static Object normalizeValue(String entity, String field, String value) {
        if (value == null) {
            return null;
        }
        if ("disponibilidad".equals(field)
                || "cantidadStock".equals(field)
                || "stockMinimo".equals(field)
                || "capacidad".equals(field)
                || "id".equals(field)
                || "clienteId".equals(field)
                || "tecnicoId".equals(field)
                || "idTicket".equals(field)) {
            if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
                return Boolean.parseBoolean(value);
            }
            try {
                return Integer.valueOf(value);
            } catch (NumberFormatException ignored) {
                return value;
            }
        }
        return value;
    }
}
