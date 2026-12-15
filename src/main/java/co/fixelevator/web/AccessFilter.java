package co.fixelevator.web;

import co.fixelevator.model.Rol;
import co.fixelevator.model.Usuario;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@WebFilter("/*")
public class AccessFilter implements Filter {
    private static final String USER_ATTRIBUTE = "usuarioAutenticado";
    private static final String CSRF_ATTRIBUTE = "csrfToken";
    private static final Map<String, Set<Rol>> ACCESS = Map.of(
            "/admin", EnumSet.of(Rol.ADMINISTRADOR),
            "/tecnico", EnumSet.of(Rol.ADMINISTRADOR, Rol.TECNICO),
            "/asesor", EnumSet.of(Rol.ADMINISTRADOR, Rol.ASESOR_COMERCIAL),
            "/cliente", EnumSet.of(Rol.ADMINISTRADOR, Rol.CLIENTE));

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "same-origin");

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("/login".equals(path) || path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        Usuario usuario = session == null ? null : (Usuario) session.getAttribute(USER_ATTRIBUTE);
        if (usuario == null) {
            if (path.startsWith("/api/")) {
                writeApiError(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "Se requiere una sesión autenticada.");
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }

        if (!isAuthorized(path, usuario.getRol())) {
            if (path.startsWith("/api/")) {
                writeApiError(response, HttpServletResponse.SC_FORBIDDEN,
                        "No tiene permisos para realizar esta operación.");
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
            return;
        }

        if (isStateChanging(request.getMethod())) {
            String expectedToken = (String) session.getAttribute(CSRF_ATTRIBUTE);
            String providedToken = request.getHeader("X-CSRF-Token");
            if (providedToken == null || providedToken.isBlank()) {
                providedToken = request.getParameter(CSRF_ATTRIBUTE);
            }
            if (expectedToken == null || !expectedToken.equals(providedToken)) {
                if (path.startsWith("/api/")) {
                    writeApiError(response, HttpServletResponse.SC_FORBIDDEN,
                            "Token de seguridad inválido.");
                } else {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token de seguridad inválido.");
                }
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private boolean isStateChanging(String method) {
        return "POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method);
    }

    private void writeApiError(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":{\"code\":" + status + ",\"message\":\""
                + message.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}}");
    }

    static void establishSession(HttpServletRequest request, Usuario usuario) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(USER_ATTRIBUTE, usuario);
        session.setAttribute(CSRF_ATTRIBUTE, UUID.randomUUID().toString());
    }

    public static Usuario currentUser(HttpServletRequest request) {
        return (Usuario) request.getSession().getAttribute(USER_ATTRIBUTE);
    }

    public static String csrfToken(HttpServletRequest request) {
        return (String) request.getSession().getAttribute(CSRF_ATTRIBUTE);
    }

    private boolean isAuthorized(String path, Rol rol) {
        if (path.startsWith("/api/")) {
            return true;
        }
        if ("/dashboard".equals(path) || "/logout".equals(path)) {
            return true;
        }
        for (Map.Entry<String, Set<Rol>> rule : ACCESS.entrySet()) {
            if (path.equals(rule.getKey()) || path.startsWith(rule.getKey() + "/")) {
                return rule.getValue().contains(rol);
            }
        }
        return false;
    }
}
