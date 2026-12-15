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

@WebServlet("/api/users/*")
public class UsersApiServlet extends HttpServlet {
    private final CatalogDao catalogDao = new CatalogDao();
    private final CatalogWriteDao writeDao = new CatalogWriteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede consultar usuarios."));
            return;
        }
        try {
            String id = ApiSupport.pathId(request);
            if (id == null) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                        ApiSupport.normalizeList(catalogDao.listar("usuarios"), "usuarios"));
                return;
            }
            Map<String, String> row = catalogDao.buscar("usuarios", id);
            if (row == null) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiSupport.error("NOT_FOUND", "Usuario no encontrado."));
                return;
            }
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    ApiSupport.normalizeMap(row, "usuarios"));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede crear usuarios."));
            return;
        }
        try {
            Map<String, Object> input = ApiSupport.readJsonObject(request);
            writeDao.guardar("usuarios", ApiSupport.stringMap(input), null, null, user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_CREATED,
                    Map.of("message", "Usuario creado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede modificar usuarios."));
            return;
        }
        String id = ApiSupport.pathId(request);
        if (id == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el id del usuario."));
            return;
        }
        try {
            Map<String, Object> input = ApiSupport.readJsonObject(request);
            Map<String, String> data = ApiSupport.stringMap(input);
            data.put("id", id);
            writeDao.guardar("usuarios", data, null, null, user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Usuario actualizado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede eliminar usuarios."));
            return;
        }
        String id = ApiSupport.pathId(request);
        if (id == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el id del usuario."));
            return;
        }
        try {
            writeDao.eliminar("usuarios", id);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Usuario eliminado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }
}
