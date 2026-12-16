package co.fixelevator.web;

import co.fixelevator.model.Usuario;
import co.fixelevator.persistence.UsuarioDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final UsuarioDao usuarioDao = new UsuarioDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String correo = request.getParameter("correo");
        String clave = request.getParameter("clave");
        if (correo == null || correo.length() > 190 || !EMAIL_PATTERN.matcher(correo.trim()).matches()
                || clave == null || clave.isEmpty() || clave.length() > 256) {
            request.setAttribute("error", "Correo o contraseña inválidos.");
            doGet(request, response);
            return;
        }

        try {
            Optional<Usuario> usuario = usuarioDao.autenticar(correo, clave);
            if (usuario.isEmpty()) {
                request.setAttribute("error", "Correo o contraseña inválidos.");
                doGet(request, response);
                return;
            }
            AccessFilter.establishSession(request, usuario.get());
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (SQLException | IllegalStateException exception) {
            LOGGER.log(Level.SEVERE, "No fue posible autenticar al usuario", exception);
            response.sendError(
                    HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No fue posible conectar con el servicio de autenticación.");
        }
    }
}
