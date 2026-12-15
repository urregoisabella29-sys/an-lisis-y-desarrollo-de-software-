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

@WebServlet("/api/clients/*")
public class ClientsApiServlet extends HttpServlet {
    private final CatalogDao catalogDao = new CatalogDao();
    private final CatalogWriteDao writeDao = new CatalogWriteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR, Rol.ASESOR_COMERCIAL, Rol.CLIENTE)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "No tiene permiso para consultar clientes."));
            return;
        }
        try {
            String id = ApiSupport.pathId(request);
            if (id == null) {
                if (user.getRol() == Rol.CLIENTE) {
                    Map<String, String> ownRow =
                            catalogDao.buscar("clientes", String.valueOf(user.getId()));
                    if (ownRow == null) {
                        ApiSupport.writeJson(response, HttpServletResponse.SC_NOT_FOUND,
                                ApiSupport.error("NOT_FOUND", "Cliente no encontrado."));
                    } else {
                        ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                                java.util.List.of(ApiSupport.normalizeMap(ownRow, "clientes")));
                    }
                } else {
                    ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                            ApiSupport.normalizeList(catalogDao.listar("clientes"), "clientes"));
                }
                return;
            }
            if (user.getRol() == Rol.CLIENTE && !id.equals(String.valueOf(user.getId()))) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                        ApiSupport.error("FORBIDDEN", "Solo puede consultar su propio registro."));
                return;
            }
            Map<String, String> row = catalogDao.buscar("clientes", id);
            if (row == null) {
                ApiSupport.writeJson(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiSupport.error("NOT_FOUND", "Cliente no encontrado."));
            } else {
                ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                        ApiSupport.normalizeMap(row, "clientes"));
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
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede crear clientes."));
            return;
        }
        try {
            writeDao.guardar("clientes", ApiSupport.stringMap(ApiSupport.readJsonObject(request)),
                    null, null, user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_CREATED,
                    Map.of("message", "Cliente creado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede modificar clientes."));
            return;
        }
        String id = ApiSupport.pathId(request);
        if (id == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el id del cliente."));
            return;
        }
        try {
            Map<String, String> data = ApiSupport.stringMap(ApiSupport.readJsonObject(request));
            data.put("id", id);
            writeDao.guardar("clientes", data, null, null, user);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Cliente actualizado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario user = ApiSupport.currentUser(request);
        if (!ApiSupport.isAllowed(user, Rol.ADMINISTRADOR)) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiSupport.error("FORBIDDEN", "Solo Administrador puede eliminar clientes."));
            return;
        }
        String id = ApiSupport.pathId(request);
        if (id == null) {
            ApiSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiSupport.error("VALIDATION_ERROR", "Se requiere el id del cliente."));
            return;
        }
        try {
            writeDao.eliminar("clientes", id);
            ApiSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("message", "Cliente eliminado."));
        } catch (SQLException | RuntimeException exception) {
            ApiSupport.handleError(response, exception);
        }
    }
}
