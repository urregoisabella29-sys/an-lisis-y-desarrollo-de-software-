
package co.fixelevator.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionProvider {
    private static final String URL_VARIABLE = "FIX_ELEVATOR_DB_URL";
    private static final String USER_VARIABLE = "FIX_ELEVATOR_DB_USER";
    private static final String PASSWORD_VARIABLE = "FIX_ELEVATOR_DB_PASSWORD";

    private ConnectionProvider() {
    }

    public static Connection getConnection() throws SQLException {
        String url = requiredEnvironmentVariable(URL_VARIABLE);
        String user = requiredEnvironmentVariable(USER_VARIABLE);
        String password = requiredEnvironmentVariable(PASSWORD_VARIABLE);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new SQLException(
                    "No se pudo cargar el controlador JDBC de MySQL.",
                    exception
            );
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Falta configurar la variable de entorno " + name
            );
        }

        return value;
    }
}
