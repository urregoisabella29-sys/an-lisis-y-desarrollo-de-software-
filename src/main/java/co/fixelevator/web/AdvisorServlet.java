package co.fixelevator.web;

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

@WebServlet("/asesor/clientes")
public class AdvisorServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AdvisorServlet.class.getName());
    private final CatalogDao catalogDao = new CatalogDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("clientes", catalogDao.listar("clientes"));
            request.setAttribute("ascensores", catalogDao.listar("ascensores"));
            request.getRequestDispatcher("/WEB-INF/views/advisor-overview.jsp").forward(request, response);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudo consultar la información comercial", exception);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No se pudo consultar la base de datos.");
        }
    }
}
