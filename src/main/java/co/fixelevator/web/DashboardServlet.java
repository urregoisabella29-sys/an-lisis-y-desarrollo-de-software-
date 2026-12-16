package co.fixelevator.web;

import co.fixelevator.model.Rol;
import co.fixelevator.persistence.CatalogDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(DashboardServlet.class.getName());
    private final CatalogDao catalogDao = new CatalogDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var usuario = AccessFilter.currentUser(request);
        request.setAttribute("usuario", usuario);
        request.setAttribute("csrfToken", AccessFilter.csrfToken(request));
        if (usuario.getRol() == Rol.ADMINISTRADOR) {
            try {
                request.setAttribute("clientesCount", catalogDao.listar("clientes").size());
                request.setAttribute("tecnicosCount", catalogDao.listar("tecnicos").size());
                request.setAttribute("ascensoresCount", catalogDao.listar("ascensores").size());
                request.setAttribute("mantenimientosCount", catalogDao.listar("mantenimientos").size());
            } catch (SQLException exception) {
                LOGGER.log(Level.SEVERE, "No se pudieron cargar los indicadores del panel.", exception);
                response.sendError(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "No se pudieron cargar los datos del panel.");
                return;
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
