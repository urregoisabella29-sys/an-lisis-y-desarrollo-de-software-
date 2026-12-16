package co.fixelevator.persistence;

import co.fixelevator.model.Rol;
import co.fixelevator.model.Usuario;
import co.fixelevator.security.PasswordHasher;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public class UsuarioDao {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public Optional<Usuario> autenticar(String correo, String password) throws SQLException {
        String sql = "SELECT id, nombre, correo, clave, rol FROM usuario WHERE correo = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, correo.trim().toLowerCase(Locale.ROOT));
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next() || !PasswordHasher.verify(password, results.getString("clave"))) {
                    return Optional.empty();
                }
                Usuario usuario = new Usuario(
                        results.getInt("id"),
                        results.getString("nombre"),
                        results.getString("correo"),
                        Rol.valueOf(results.getString("rol")));
                return Optional.of(usuario);
            }
        }
    }

    public void crearAdministradorInicial() throws SQLException {
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM usuario WHERE rol = 'ADMINISTRADOR'");
             ResultSet results = statement.executeQuery()) {
            if (results.next() && results.getLong(1) > 0) {
                return;
            }
        }

        String nombre = requiredBootstrapValue("FIX_ELEVATOR_ADMIN_NAME");
        String correo = requiredBootstrapValue("FIX_ELEVATOR_ADMIN_EMAIL");
        String password = requiredBootstrapValue("FIX_ELEVATOR_ADMIN_PASSWORD");
        if (nombre.trim().length() > 120 || correo.trim().length() > 190
                || !EMAIL_PATTERN.matcher(correo.trim()).matches()) {
            throw new IllegalStateException("El nombre o correo de la cuenta Administrador no es válido.");
        }
        String sql = "INSERT INTO usuario (nombre, correo, clave, rol) VALUES (?, ?, ?, 'ADMINISTRADOR')";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombre.trim());
            statement.setString(2, correo.trim().toLowerCase(Locale.ROOT));
            statement.setString(3, PasswordHasher.hash(password));
            statement.executeUpdate();
        }
    }

    public List<Usuario> listar() throws SQLException {
        String sql = "SELECT id, nombre, correo, rol FROM usuario ORDER BY nombre, id";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                usuarios.add(new Usuario(
                        results.getInt("id"),
                        results.getString("nombre"),
                        results.getString("correo"),
                        Rol.valueOf(results.getString("rol"))));
            }
        }
        return usuarios;
    }

    private String requiredBootstrapValue(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "No existe un Administrador. Configure " + name + " para crear la cuenta inicial.");
        }
        return value;
    }
}
