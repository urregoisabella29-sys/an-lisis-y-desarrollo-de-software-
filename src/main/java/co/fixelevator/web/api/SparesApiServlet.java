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

@WebServlet("/api/spares/*")
public class SparesApiServlet extends HttpServlet {
    private final CatalogDao catalogDao = new CatalogDao();
    private final CatalogWriteDao writeDao = new CatalogWriteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR, Rol.TECNICO)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "No tiene permiso para consultar repuestos."));
            return;
        }
        try {
            String code = ApiSupport.pathId(request);
            if (code == null) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                        ApiSupport.normalizeList(catalogDao.listar("repuestos"), "repuestos"));
            } else {
                Map<String, String> row = catalogDao.buscar("repuestos", code);
                if (row == null) {
                    ApiSupport.writeJson(response, HttpServletResponse.SC_NOT_FOUND,
                            ApiSupport.error("NOT_FOUND", "Repuesto no encontrado."));
                } else {
                    ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                            ApiSupport.normalizeMap(row, "repuestos"));
                }
            }
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede crear repuestos."));
            return;
        }
        try {
            writeDao.guardar("repuestos", ApiSupport.stringMap(ApiSupport.readJsonObject(request)),
                    null, null, user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_CREATED,
                    Map.of("message", "Repuesto creado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede modificar repuestos."));
            return;
        }
        String code = ApiSupport.pathId(request);
        if (code == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el código del repuesto."));
            return;
        }
        try {
            Map<String, Object> input = ApiSupport.readJsonObject(request);
            Map<String, String> data = ApiSupport.stringMap(input);
            data.putIfAbsent("codigo", code);
            data.put("originalCodigo", code);
            writeDao.guardar("repuestos", data, null, null, user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Repuesto actualizado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede eliminar repuestos."));
            return;
        }
        String code = ApiSupport.pathId(request);
        if (code == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el código del repuesto."));
            return;
        }
        try {
            writeDao.eliminar("repuestos", code);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Repuesto eliminado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }
}
