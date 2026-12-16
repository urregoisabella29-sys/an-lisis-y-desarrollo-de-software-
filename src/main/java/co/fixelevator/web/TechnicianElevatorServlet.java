package co.fixelevator.web;

import co.fixelevator.model.Usuario;
import co.fixelevator.model.Rol;
import co.fixelevator.persistence.CatalogDao;
import co.fixelevator.persistence.CatalogWriteDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/tecnico/ascensores")
public class TechnicianElevatorServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(TechnicianElevatorServlet.class.getName());
    private final CatalogDao catalogDao = new CatalogDao();
    private final CatalogWriteDao writeDao = new CatalogWriteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario actor = AccessFilter.currentUser(request);
        if (actor.getRol() != Rol.TECNICO) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        try {
            request.setAttribute("ascensores",
                    catalogDao.listarParaRol("ascensores", actor.getRol(), actor.getId()));
            request.setAttribute("csrfToken", AccessFilter.csrfToken(request));
            request.getRequestDispatcher("/WEB-INF/views/technician-elevators.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudieron consultar los ascensores del técnico", exception);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No se pudo consultar la base de datos.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario actor = AccessFilter.currentUser(request);
        if (actor.getRol() != Rol.TECNICO) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            writeDao.actualizarEstadoAscensorDeTecnico(
                    actor.getId(), request.getParameter("serial"), request.getParameter("estado"));
            response.sendRedirect(request.getContextPath() + "/tecnico/ascensores?saved=1");
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudo actualizar el estado del ascensor", exception);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No se pudo actualizar el estado en la base de datos.");
        }
    }
}
