package co.fixelevator.web;

import co.fixelevator.persistence.UsuarioDao;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebListener
public class BootstrapListener implements ServletContextListener {
    private static final Logger LOGGER = Logger.getLogger(BootstrapListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            new UsuarioDao().crearAdministradorInicial();
        } catch (SQLException | IllegalStateException exception) {
            LOGGER.log(Level.SEVERE, "No se pudo preparar la cuenta inicial del sistema", exception);
            throw new IllegalStateException("No se pudo inicializar FIX ELEVATOR SAS", exception);
        }
    }
}
