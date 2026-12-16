package co.fixelevator.web;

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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/tecnico/mantenimientos")
public class TechnicianMaintenanceServlet extends HttpServlet {
    private static final Logger LOGGER =
            Logger.getLogger(TechnicianMaintenanceServlet.class.getName());
    private final CatalogDao catalogDao = new CatalogDao();
    private final CatalogWriteDao writeDao = new CatalogWriteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario actor = AccessFilter.currentUser(request);
        if (actor.getRol() == Rol.ADMINISTRADOR) {
            response.sendRedirect(request.getContextPath() + "/admin/mantenimientos");
            return;
        }

        try {
            request.setAttribute("mantenimientos",
                    catalogDao.listarParaRol("mantenimientos", actor.getRol(), actor.getId()));
            request.setAttribute("ascensores", catalogDao.ascensoresDelTecnico(actor.getId()));
            request.setAttribute("repuestoOptions", catalogDao.opciones("repuestos"));
            request.setAttribute("csrfToken", AccessFilter.csrfToken(request));
            request.setAttribute("values", Map.of());
            if ("edit".equals(request.getParameter("action"))) {
                Map<String, String> values = catalogDao.buscarMantenimiento(
                        request.getParameter("id"), actor.getRol(), actor.getId());
                if (values == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No se encontró un mantenimiento asignado a este técnico.");
                    return;
                }
                request.setAttribute("values", values);
                request.setAttribute("editing", true);
            }
            setSelectedSpares(request);
            request.getRequestDispatcher("/WEB-INF/views/technician-maintenance.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudieron consultar los mantenimientos del técnico", exception);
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

        Map<String, String> data = formData(request);
        try {
            writeDao.guardar(
                    "mantenimientos", data, null, request.getParameterValues("repuestoCodes"), actor);
            response.sendRedirect(request.getContextPath() + "/tecnico/mantenimientos?saved=1");
        } catch (IllegalArgumentException exception) {
            request.setAttribute("error", exception.getMessage());
            request.setAttribute("values", data);
            request.setAttribute("editing", !data.getOrDefault("idTicket", "").isBlank());
            showFormAgain(request, response, actor);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudo guardar el mantenimiento del técnico", exception);
            response.sendError(
                    exception.getSQLState() != null && exception.getSQLState().startsWith("23")
                            ? HttpServletResponse.SC_CONFLICT
                            : HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No se pudo guardar el mantenimiento. Verifique las referencias relacionadas.");
        }
    }

    private void showFormAgain(
            HttpServletRequest request,
            HttpServletResponse response,
            Usuario actor) throws ServletException, IOException {
        try {
            request.setAttribute("mantenimientos",
                    catalogDao.listarParaRol("mantenimientos", actor.getRol(), actor.getId()));
            request.setAttribute("ascensores", catalogDao.ascensoresDelTecnico(actor.getId()));
            request.setAttribute("repuestoOptions", catalogDao.opciones("repuestos"));
            request.setAttribute("csrfToken", AccessFilter.csrfToken(request));
            setSelectedSpares(request);
            request.getRequestDispatcher("/WEB-INF/views/technician-maintenance.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "No se pudieron cargar las opciones de mantenimiento", exception);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No se pudieron cargar los datos del formulario.");
        }
    }

    private void setSelectedSpares(HttpServletRequest request) throws SQLException {
        Set<String> selectedCodes = new HashSet<>();
        String[] submittedCodes = request.getParameterValues("repuestoCodes");
        if (submittedCodes != null) {
            selectedCodes.addAll(List.of(submittedCodes));
        } else if ("GET".equalsIgnoreCase(request.getMethod())) {
            String ticketId = request.getParameter("id");
            if (ticketId == null) {
                Object values = request.getAttribute("values");
                if (values instanceof Map<?, ?> map && map.get("idTicket") != null) {
                    ticketId = (String) map.get("idTicket");
                }
            }
            if (ticketId != null && !ticketId.isBlank()) {
                if (ticketId.matches("[0-9]+")) {
                    int parsedTicket = Integer.parseInt(ticketId);
                    for (Map<String, String> row : catalogDao.repuestosDelMantenimiento(parsedTicket)) {
                        selectedCodes.add(row.get("valor"));
                    }
                }
            }
        }
        request.setAttribute("selectedSpareCodes", selectedCodes);
    }

    private Map<String, String> formData(HttpServletRequest request) {
        Map<String, String> data = new LinkedHashMap<>();
        for (String name : List.of(
                "idTicket", "fecha", "descripcion", "tipo", "stockMinimo", "ascensorSerial")) {
            String value = request.getParameter(name);
            if (value != null) {
                data.put(name, value);
            }
        }
        return data;
    }
}
