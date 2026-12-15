package co.fixelevator.web.api;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/elevators/*")
public class ElevatorsApiServlet extends HttpServlet {
    private final CatalogDao catalogDao = new CatalogDao();
    private final CatalogWriteDao writeDao = new CatalogWriteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR, Rol.ASESOR_COMERCIAL,
                Rol.TECNICO, Rol.CLIENTE)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "No tiene permiso para consultar ascensores."));
            return;
        }
        try {
            String id = ApiSupport.pathId(request);
            if (id == null) {
                List<Map<String, String>> rows = catalogDao.listarParaRol(
                        "ascensores", user.getRol(), user.getId());
                ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                        ApiSupport.normalizeList(rows, "ascensores"));
                return;
            }
            Map<String, String> row;
            if (user.getRol() == Rol.ADMINISTRADOR || user.getRol() == Rol.ASESOR_COMERCIAL) {
                row = catalogDao.buscar("ascensores", id);
            } else {
                row = catalogDao.buscar("ascensores", id);
                if (row != null) {
                    List<Map<String, String>> allowed = catalogDao.listarParaRol(
                            "ascensores", user.getRol(), user.getId());
                    boolean visible = allowed.stream()
                            .anyMatch(item -> id.equals(item.get("serial")));
                    if (!visible) {
                        row = null;
                    }
                }
            }
            if (row == null) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiSupport.error("NOT_FOUND", "Ascensor no encontrado o no autorizado."));
                return;
            }
            Map<String, Object> responseBody = ApiSupport.normalizeMap(row, "ascensores");
            if (user.getRol() == Rol.ADMINISTRADOR) {
                responseBody.put("technicianIds",
                        catalogDao.tecnicosDelAscensor(id).stream()
                                .map(item -> item.get("valor"))
                                .toList());
            }
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK, responseBody);
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede crear ascensores."));
            return;
        }
        try {
            Map<String, Object> input = ApiSupport.readJsonObject(request);
            writeDao.guardar("ascensores", ApiSupport.stringMap(input),
                    ApiSupport.stringArray(input, "tecnicoIds"), null, user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_CREATED,
                    Map.of("message", "Ascensor creado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede modificar ascensores."));
            return;
        }
        String serial = ApiSupport.pathId(request);
        if (serial == null || ApiSupport.statusAction(request)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el serial del ascensor."));
            return;
        }
        try {
            Map<String, Object> input = ApiSupport.readJsonObject(request);
            Map<String, String> data = ApiSupport.stringMap(input);
            data.putIfAbsent("serial", serial);
            data.put("originalSerial", serial);
            writeDao.guardar("ascensores", data,
                    ApiSupport.stringArray(input, "tecnicoIds"), null, user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Ascensor actualizado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("PATCH".equalsIgnoreCase(request.getMethod())) {
            handlePatch(request, response);
            return;
        }
        super.service(request, response);
    }

    private void handlePatch(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.TECNICO)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo un Técnico puede cambiar el estado."));
            return;
        }
        String serial = ApiSupport.pathId(request);
        if (serial == null || !ApiSupport.statusAction(request)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_NOT_FOUND,
                    ApiSupport.error("NOT_FOUND", "Ruta de estado no encontrada."));
            return;
        }
        try {
            Map<String, Object> input = ApiSupport.readJsonObject(request);
            Object estado = input.get("estado");
            if (estado == null) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiSupport.error("VALIDATION_ERROR", "Se requiere el campo estado."));
                return;
            }
            writeDao.actualizarEstadoAscensorDeTecnico(
                    user.getId(), serial, estado.toString());
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Estado del ascensor actualizado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede eliminar ascensores."));
            return;
        }
        String serial = ApiSupport.pathId(request);
        if (serial == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el serial del ascensor."));
            return;
        }
        try {
            writeDao.eliminar("ascensores", serial);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Ascensor eliminado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }
}
