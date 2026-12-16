package co.fixelevator.web;

import co.fixelevator.model.Usuario;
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

@WebServlet("/cliente/ascensores")
public class ClientServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ClientServlet.class.getName());
    private final CatalogDao catalogDao = new CatalogDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario client = AccessFilter.currentUser(request);
        try {
            request.setAttribute("ascensores",
                    catalogDao.listarParaRol("ascensores", client.getRol(), client.getId()));
            request.setAttribute("mantenimientos",
                    catalogDao.listarParaRol("mantenimientos", client.getRol(), client.getId()));
            request.getRequestDispatcher("/WEB-INF/views/client-overview.jsp").forward(request, response);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudo consultar la información del cliente", exception);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No se pudo consultar la base de datos.");
        }
    }
}
