package co.fixelevator.web.api;

import co.fixelevator.model.Rol;
import co.fixelevator.model.Usuario;
import co.fixelevator.persistence.CatalogDao;
import co.fixelevator.persistence.CatalogWriteDao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/maintenance/*")
public class MaintenanceApiServlet extends HttpServlet {
    private final CatalogDao catalogDao = new CatalogDao();
    private final CatalogWriteDao writeDao = new CatalogWriteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR, Rol.TECNICO, Rol.CLIENTE)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "No tiene permiso para consultar mantenimientos."));
            return;
        }
        try {
            String id = ApiSupport.pathId(request);
            if (id == null) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                        ApiSupport.normalizeList(catalogDao.listarParaRol(
                                "mantenimientos", user.getRol(), user.getId()), "mantenimientos"));
                return;
            }
            Map<String, String> row = catalogDao.buscarMantenimiento(
                    id, user.getRol(), user.getId());
            if (row == null) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiSupport.error("NOT_FOUND", "Mantenimiento no encontrado o no autorizado."));
                return;
            }
            Map<String, Object> body = ApiSupport.normalizeMap(row, "mantenimientos");
            body.put("repuestoCodes",
                    catalogDao.repuestosDelMantenimiento(Integer.parseInt(id)).stream()
                            .map(item -> item.get("valor"))
                            .toList());
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK, body);
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR, Rol.TECNICO)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador o Técnico pueden crear mantenimientos."));
            return;
        }
        try {
            Map<String, Object> input = ApiSupport.readJsonObject(request);
            writeDao.guardar("mantenimientos", ApiSupport.stringMap(input), null,
                    ApiSupport.stringArray(input, "repuestoCodes"), user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_CREATED,
                    Map.of("message", "Mantenimiento creado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR, Rol.TECNICO)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador o Técnico pueden modificar mantenimientos."));
            return;
        }
        String id = ApiSupport.pathId(request);
        if (id == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el id del mantenimiento."));
            return;
        }
        try {
            Map<String, Object> input = ApiSupport.readJsonObject(request);
            Map<String, String> data = ApiSupport.stringMap(input);
            data.put("idTicket", id);
            writeDao.guardar("mantenimientos", data, null,
                    ApiSupport.stringArray(input, "repuestoCodes"), user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Mantenimiento actualizado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede eliminar mantenimientos."));
            return;
        }
        String id = ApiSupport.pathId(request);
        if (id == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el id del mantenimiento."));
            return;
        }
        try {
            writeDao.eliminar("mantenimientos", id);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Mantenimiento eliminado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }
}
