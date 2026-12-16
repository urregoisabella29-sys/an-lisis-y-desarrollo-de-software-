package co.fixelevator.persistence;

import co.fixelevator.model.Rol;
import co.fixelevator.model.Usuario;
import co.fixelevator.security.PasswordHasher;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class CatalogWriteDao {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public void guardar(
            String entidad,
            Map<String, String> datos,
            String[] tecnicoIds,
            String[] repuestoCodes,
            Usuario actor) throws SQLException {
        try (Connection connection = ConnectionProvider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                switch (entidad) {
                    case "usuarios" -> guardarUsuario(connection, datos);
                    case "tecnicos" -> guardarTecnico(connection, datos);
                    case "clientes" -> guardarCliente(connection, datos);
                    case "ascensores" -> guardarAscensor(connection, datos, tecnicoIds);
                    case "mantenimientos" -> guardarMantenimiento(connection, datos, repuestoCodes, actor);
                    case "repuestos" -> guardarRepuesto(connection, datos);
                    default -> throw new IllegalArgumentException("Entidad desconocida: " + entidad);
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public void eliminar(String entidad, String id) throws SQLException {
        try (Connection connection = ConnectionProvider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                switch (entidad) {
                    case "usuarios" -> eliminarUsuario(connection, positiveInt(id, "id"), null);
                    case "tecnicos" ->
                            eliminarUsuario(connection, positiveInt(id, "id"), Rol.TECNICO);
                    case "clientes" ->
                            eliminarUsuario(connection, positiveInt(id, "id"), Rol.CLIENTE);
                    case "ascensores" -> eliminarAscensor(connection, required(id, "serial", 80));
                    case "mantenimientos" ->
                            eliminarPorId(connection, "mantenimiento", positiveInt(id, "idTicket"));
                    case "repuestos" -> eliminarRepuesto(connection, required(id, "codigo", 80));
                    default -> throw new IllegalArgumentException("Entidad desconocida: " + entidad);
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public void actualizarEstadoAscensorDeTecnico(int tecnicoId, String serial, String estado)
            throws SQLException {
        String cleanSerial = required(serial, "serial", 80);
        String cleanState = required(estado, "estado", 80);
        try (Connection connection = ConnectionProvider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement ownership = connection.prepareStatement(
                        "SELECT 1 FROM tecnico_ascensor "
                                + "WHERE tecnico_id = ? AND ascensor_serial = ? FOR UPDATE")) {
                    ownership.setInt(1, tecnicoId);
                    ownership.setString(2, cleanSerial);
                    try (ResultSet results = ownership.executeQuery()) {
                        if (!results.next()) {
                            throw new IllegalArgumentException(
                                    "El ascensor no existe o no está asociado al técnico.");
                        }
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE ascensor SET estado = ? WHERE serial = ?")) {
                    statement.setString(1, cleanState);
                    statement.setString(2, cleanSerial);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    private void guardarUsuario(Connection connection, Map<String, String> data) throws SQLException {
        String id = data.get("id");
        String roleValue = required(data.get("rol"), "rol", 32);
        Rol rol;
        try {
            rol = Rol.valueOf(roleValue);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("El rol seleccionado no es válido.", exception);
        }
        if (rol != Rol.ADMINISTRADOR && rol != Rol.ASESOR_COMERCIAL) {
            throw new IllegalArgumentException(
                    "Técnicos y clientes deben administrarse desde su módulo para conservar la herencia.");
        }

        String nombre = required(data.get("nombre"), "nombre", 120);
        String correo = email(data.get("correo"));
        String password = data.get("clave");
        if (id == null || id.isBlank()) {
            insertUsuario(connection, nombre, correo, PasswordHasher.hash(requiredPassword(password)), rol);
            return;
        }

        int userId = positiveInt(id, "id");
        Rol currentRole = requireCurrentRole(connection, userId);
        if (currentRole != Rol.ADMINISTRADOR && currentRole != Rol.ASESOR_COMERCIAL) {
            throw new IllegalArgumentException(
                    "Técnicos y clientes deben administrarse desde su módulo para conservar la herencia.");
        }
        if (currentRole == Rol.ADMINISTRADOR && rol != Rol.ADMINISTRADOR
                && contarAdministradores(connection, userId) == 0) {
            throw new IllegalArgumentException("Debe conservarse al menos un Administrador.");
        }
        updateUsuario(connection, userId, nombre, correo, password, rol, currentRole);
    }

    private void guardarTecnico(Connection connection, Map<String, String> data) throws SQLException {
        String id = data.get("id");
        String nombre = required(data.get("nombre"), "nombre", 120);
        String correo = email(data.get("correo"));
        String especialidad = required(data.get("especialidad"), "especialidad", 120);
        boolean disponibilidad = bool(data.get("disponibilidad"), "disponibilidad");
        String password = data.get("clave");

        if (id == null || id.isBlank()) {
            int userId = insertUsuario(
                    connection, nombre, correo, PasswordHasher.hash(requiredPassword(password)), Rol.TECNICO);
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO tecnico (id, especialidad, disponibilidad) VALUES (?, ?, ?)")) {
                statement.setInt(1, userId);
                statement.setString(2, especialidad);
                statement.setBoolean(3, disponibilidad);
                statement.executeUpdate();
            }
            return;
        }

        int userId = positiveInt(id, "id");
        requireExists(connection, "SELECT 1 FROM tecnico WHERE id = ?", id);
        updateUsuario(
                connection, userId, nombre, correo, password, Rol.TECNICO, Rol.TECNICO);
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE tecnico SET especialidad = ?, disponibilidad = ? WHERE id = ?")) {
            statement.setString(1, especialidad);
            statement.setBoolean(2, disponibilidad);
            statement.setInt(3, userId);
            statement.executeUpdate();
        }
    }

    private void guardarCliente(Connection connection, Map<String, String> data) throws SQLException {
        String id = data.get("id");
        String nombre = required(data.get("nombre"), "nombre", 120);
        String correo = email(data.get("correo"));
        String direccion = required(data.get("direccionFacturacion"), "direccionFacturacion", 255);
        String telefono = required(data.get("telefono"), "telefono", 40);
        String documento = required(data.get("nitCedula"), "nitCedula", 40);
        String password = data.get("clave");

        if (id == null || id.isBlank()) {
            int userId = insertUsuario(
                    connection, nombre, correo, PasswordHasher.hash(requiredPassword(password)), Rol.CLIENTE);
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO cliente (id, direccion_facturacion, telefono, nit_cedula) "
                            + "VALUES (?, ?, ?, ?)")) {
                statement.setInt(1, userId);
                statement.setString(2, direccion);
                statement.setString(3, telefono);
                statement.setString(4, documento);
                statement.executeUpdate();
            }
            insertarAscensorInicial(connection, userId, data);
            return;
        }

        int userId = positiveInt(id, "id");
        requireExists(connection, "SELECT 1 FROM cliente WHERE id = ?", id);
        updateUsuario(connection, userId, nombre, correo, password, Rol.CLIENTE, Rol.CLIENTE);
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE cliente SET direccion_facturacion = ?, telefono = ?, nit_cedula = ? WHERE id = ?")) {
            statement.setString(1, direccion);
            statement.setString(2, telefono);
            statement.setString(3, documento);
            statement.setInt(4, userId);
            statement.executeUpdate();
        }
    }

    private void insertarAscensorInicial(Connection connection, int clienteId, Map<String, String> data)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO ascensor (serial, modelo, ubicacion, estado, capacidad, fecha_instalacion, cliente_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, required(data.get("ascensorSerial"), "serial del primer ascensor", 80));
            statement.setString(2, required(data.get("ascensorModelo"), "modelo del primer ascensor", 120));
            statement.setString(3, required(data.get("ascensorUbicacion"), "ubicación del primer ascensor", 255));
            statement.setString(4, required(data.get("ascensorEstado"), "estado del primer ascensor", 80));
            statement.setInt(5, positiveInt(data.get("ascensorCapacidad"), "capacidad"));
            statement.setDate(6, java.sql.Date.valueOf(date(data.get("ascensorFechaInstalacion"))));
            statement.setInt(7, clienteId);
            statement.executeUpdate();
        }
    }

    private void guardarAscensor(Connection connection, Map<String, String> data, String[] tecnicoIds)
            throws SQLException {
        String serial = required(data.get("serial"), "serial", 80);
        String modelo = required(data.get("modelo"), "modelo", 120);
        String ubicacion = required(data.get("ubicacion"), "ubicacion", 255);
        String estado = required(data.get("estado"), "estado", 80);
        int capacidad = positiveInt(data.get("capacidad"), "capacidad");
        LocalDate fecha = date(data.get("fechaInstalacion"));
        int clienteId = positiveInt(data.get("clienteId"), "clienteId");
        String originalSerial = data.get("originalSerial");

        if (originalSerial == null || originalSerial.isBlank()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO ascensor "
                            + "(serial, modelo, ubicacion, estado, capacidad, fecha_instalacion, cliente_id) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                bindElevator(statement, serial, modelo, ubicacion, estado, capacidad, fecha, clienteId);
                statement.executeUpdate();
            }
        } else {
            preventDetachingLastElevator(connection, originalSerial, clienteId);
            requireExists(connection, "SELECT 1 FROM ascensor WHERE serial = ?", originalSerial);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE ascensor SET serial = ?, modelo = ?, ubicacion = ?, estado = ?, "
                            + "capacidad = ?, fecha_instalacion = ?, cliente_id = ? WHERE serial = ?")) {
                bindElevator(statement, serial, modelo, ubicacion, estado, capacidad, fecha, clienteId);
                statement.setString(8, required(originalSerial, "serial original", 80));
                statement.executeUpdate();
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM tecnico_ascensor WHERE ascensor_serial = ?")) {
                statement.setString(1, originalSerial);
                statement.executeUpdate();
            }
        }

        if (tecnicoIds != null) {
            for (String technicianId : tecnicoIds) {
                int parsedId = positiveInt(technicianId, "técnico");
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO tecnico_ascensor (tecnico_id, ascensor_serial) VALUES (?, ?)")) {
                    statement.setInt(1, parsedId);
                    statement.setString(2, serial);
                    statement.executeUpdate();
                }
            }
        }
    }

    private void guardarMantenimiento(
            Connection connection,
            Map<String, String> data,
            String[] repuestoCodes,
            Usuario actor) throws SQLException {
        String id = data.get("idTicket");
        LocalDate fecha = date(data.get("fecha"));
        String descripcion = required(data.get("descripcion"), "descripcion", 4_000);
        String tipo = required(data.get("tipo"), "tipo", 80);
        int stockMinimo = nonNegativeInt(data.get("stockMinimo"), "stockMinimo");
        int tecnicoId = actor.getRol() == Rol.TECNICO
                ? actor.getId()
                : positiveInt(data.get("tecnicoId"), "tecnicoId");
        String serial = required(data.get("ascensorSerial"), "ascensorSerial", 80);

        if (id == null || id.isBlank()) {
            if (actor.getRol() == Rol.TECNICO) {
                requireTechnicianElevatorLink(connection, tecnicoId, serial);
            }
            int ticketId;
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO mantenimiento "
                            + "(fecha, descripcion, tipo, stock_minimo, tecnico_id, ascensor_serial) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                bindMaintenance(statement, fecha, descripcion, tipo, stockMinimo, tecnicoId, serial);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("La base de datos no devolvió el ticket creado.");
                    }
                    ticketId = keys.getInt(1);
                }
            }
            asignarRepuestos(connection, ticketId, repuestoCodes);
        } else {
            int ticketId = positiveInt(id, "idTicket");
            if (actor.getRol() == Rol.TECNICO) {
                String assignedSerial = mantenimientoAsignadoA(connection, ticketId, actor.getId());
                if (!assignedSerial.equals(serial)) {
                    requireTechnicianElevatorLink(connection, tecnicoId, serial);
                }
            }
            String ownershipSql = "SELECT 1 FROM mantenimiento WHERE id_ticket = ?"
                    + (actor.getRol() == Rol.TECNICO ? " AND tecnico_id = ?" : "");
            try (PreparedStatement ownership = connection.prepareStatement(ownershipSql)) {
                ownership.setInt(1, ticketId);
                if (actor.getRol() == Rol.TECNICO) {
                    ownership.setInt(2, actor.getId());
                }
                try (ResultSet results = ownership.executeQuery()) {
                    if (!results.next()) {
                        throw new IllegalArgumentException("No se encontró el mantenimiento autorizado.");
                    }
                }
            }
            String sql = "UPDATE mantenimiento SET fecha = ?, descripcion = ?, tipo = ?, stock_minimo = ?, "
                    + "tecnico_id = ?, ascensor_serial = ? WHERE id_ticket = ?"
                    + (actor.getRol() == Rol.TECNICO ? " AND tecnico_id = ?" : "");
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bindMaintenance(statement, fecha, descripcion, tipo, stockMinimo, tecnicoId, serial);
                statement.setInt(7, ticketId);
                if (actor.getRol() == Rol.TECNICO) {
                    statement.setInt(8, actor.getId());
                }
                statement.executeUpdate();
            }
            asignarRepuestos(connection, ticketId, repuestoCodes);
        }
    }

    private String mantenimientoAsignadoA(Connection connection, int ticketId, int tecnicoId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT ascensor_serial FROM mantenimiento "
                        + "WHERE id_ticket = ? AND tecnico_id = ? FOR UPDATE")) {
            statement.setInt(1, ticketId);
            statement.setInt(2, tecnicoId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("No se encontró el mantenimiento asignado.");
                }
                return results.getString("ascensor_serial");
            }
        }
    }

    private void asignarRepuestos(Connection connection, int ticketId, String[] repuestoCodes)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM mantenimiento_repuesto WHERE id_ticket = ?")) {
            statement.setInt(1, ticketId);
            statement.executeUpdate();
        }
        if (repuestoCodes == null) {
            return;
        }
        for (String code : repuestoCodes) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO mantenimiento_repuesto (id_ticket, codigo_repuesto) VALUES (?, ?)")) {
                statement.setInt(1, ticketId);
                statement.setString(2, required(code, "código de repuesto", 80));
                statement.executeUpdate();
            }
        }
    }

    private void guardarRepuesto(Connection connection, Map<String, String> data) throws SQLException {
        String codigo = required(data.get("codigo"), "codigo", 80);
        int cantidad = nonNegativeInt(data.get("cantidadStock"), "cantidadStock");
        String originalCodigo = data.get("originalCodigo");
        if (originalCodigo == null || originalCodigo.isBlank()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO repuesto (codigo, cantidad_stock) VALUES (?, ?)")) {
                statement.setString(1, codigo);
                statement.setInt(2, cantidad);
                statement.executeUpdate();
            }
        } else {
            requireExists(connection, "SELECT 1 FROM repuesto WHERE codigo = ?", originalCodigo);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE repuesto SET codigo = ?, cantidad_stock = ? WHERE codigo = ?")) {
                statement.setString(1, codigo);
                statement.setInt(2, cantidad);
                statement.setString(3, required(originalCodigo, "código original", 80));
                statement.executeUpdate();
            }
        }
    }

    private int insertUsuario(Connection connection, String nombre, String correo, String clave, Rol rol)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO usuario (nombre, correo, clave, rol) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, nombre);
            statement.setString(2, correo);
            statement.setString(3, clave);
            statement.setString(4, rol.name());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("La base de datos no devolvió el id del usuario creado.");
                }
                return keys.getInt(1);
            }
        }
    }

    private void updateUsuario(
            Connection connection,
            int id,
            String nombre,
            String correo,
            String password,
            Rol rol,
            Rol expectedRole) throws SQLException {
        Rol currentRole = requireCurrentRole(connection, id);
        if (currentRole != expectedRole
                && !(expectedRole == null
                && (currentRole == Rol.ADMINISTRADOR || currentRole == Rol.ASESOR_COMERCIAL))) {
            throw new IllegalArgumentException(
                    "El rol del usuario no corresponde al módulo de edición seleccionado.");
        }
        boolean changePassword = password != null && !password.isEmpty();
        String sql = "UPDATE usuario SET nombre = ?, correo = ?, rol = ?"
                + (changePassword ? ", clave = ?" : "") + " WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombre);
            statement.setString(2, correo);
            statement.setString(3, rol.name());
            int parameter = 4;
            if (changePassword) {
                statement.setString(parameter++, PasswordHasher.hash(password));
            }
            statement.setInt(parameter, id);
            statement.executeUpdate();
        }
    }

    private Rol requireCurrentRole(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT rol FROM usuario WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("No se encontró el usuario.");
                }
                return Rol.valueOf(results.getString("rol"));
            }
        }
    }

    private int contarAdministradores(Connection connection, int excludeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM usuario WHERE rol = 'ADMINISTRADOR' AND id <> ?")) {
            statement.setInt(1, excludeId);
            try (ResultSet results = statement.executeQuery()) {
                results.next();
                return results.getInt(1);
            }
        }
    }

    private void eliminarUsuario(Connection connection, int id, Rol expectedRole) throws SQLException {
        try (PreparedStatement roleStatement = connection.prepareStatement(
                "SELECT rol FROM usuario WHERE id = ?")) {
            roleStatement.setInt(1, id);
            try (ResultSet results = roleStatement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("No se encontró el usuario.");
                }
                Rol currentRole = Rol.valueOf(results.getString("rol"));
                if (expectedRole != null && currentRole != expectedRole) {
                    throw new IllegalArgumentException(
                            "El rol del usuario no corresponde al módulo de eliminación seleccionado.");
                }
                if (expectedRole == null
                        && currentRole != Rol.ADMINISTRADOR
                        && currentRole != Rol.ASESOR_COMERCIAL) {
                    throw new IllegalArgumentException(
                            "Técnicos y clientes deben eliminarse desde su módulo.");
                }
                if (currentRole == Rol.ADMINISTRADOR
                        && contarAdministradores(connection, id) == 0) {
                    throw new IllegalArgumentException("No se puede eliminar el último Administrador.");
                }
            }
        }
        eliminarPorId(connection, "usuario", id);
    }

    private void eliminarAscensor(Connection connection, String serial) throws SQLException {
        int clientId = lockClientForElevator(connection, serial);
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM ascensor WHERE cliente_id = ?")) {
            statement.setInt(1, clientId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next() || results.getInt(1) == 0) {
                    throw new IllegalArgumentException("No se encontró el ascensor.");
                }
                if (results.getInt(1) == 1) {
                    throw new IllegalArgumentException(
                            "No se puede retirar el último ascensor asociado a un cliente.");
                }
            }
        }
        eliminarPorId(connection, "ascensor", serial);
    }

    private void eliminarRepuesto(Connection connection, String codigo) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM repuesto WHERE codigo = ?")) {
            statement.setString(1, codigo);
            requireUpdated(statement.executeUpdate(), "No se encontró el repuesto.");
        }
    }

    private void eliminarPorId(Connection connection, String table, int id) throws SQLException {
        String idColumn = switch (table) {
            case "usuario", "tecnico", "cliente" -> "id";
            case "mantenimiento" -> "id_ticket";
            default -> throw new IllegalArgumentException("Tabla desconocida.");
        };
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM " + table + " WHERE " + idColumn + " = ?")) {
            statement.setInt(1, id);
            requireUpdated(statement.executeUpdate(), "No se encontró el registro.");
        }
    }

    private void eliminarPorId(Connection connection, String table, String id) throws SQLException {
        String idColumn = switch (table) {
            case "ascensor" -> "serial";
            default -> throw new IllegalArgumentException("Tabla desconocida.");
        };
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM " + table + " WHERE " + idColumn + " = ?")) {
            statement.setString(1, id);
            requireUpdated(statement.executeUpdate(), "No se encontró el registro.");
        }
    }

    private void bindElevator(
            PreparedStatement statement,
            String serial,
            String modelo,
            String ubicacion,
            String estado,
            int capacidad,
            LocalDate fecha,
            int clienteId) throws SQLException {
        statement.setString(1, serial);
        statement.setString(2, modelo);
        statement.setString(3, ubicacion);
        statement.setString(4, estado);
        statement.setInt(5, capacidad);
        statement.setDate(6, java.sql.Date.valueOf(fecha));
        statement.setInt(7, clienteId);
    }

    private void bindMaintenance(
            PreparedStatement statement,
            LocalDate fecha,
            String descripcion,
            String tipo,
            int stockMinimo,
            int tecnicoId,
            String serial) throws SQLException {
        statement.setDate(1, java.sql.Date.valueOf(fecha));
        statement.setString(2, descripcion);
        statement.setString(3, tipo);
        statement.setInt(4, stockMinimo);
        statement.setInt(5, tecnicoId);
        statement.setString(6, serial);
    }

    private void requireTechnicianElevatorLink(Connection connection, int technicianId, String serial)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM tecnico_ascensor "
                        + "WHERE tecnico_id = ? AND ascensor_serial = ? FOR UPDATE")) {
            statement.setInt(1, technicianId);
            statement.setString(2, serial);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException(
                            "El ascensor no está asociado al técnico. Solicite la asociación al Administrador.");
                }
            }
        }
    }

    private void requireExists(Connection connection, String sql, String id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, required(id, "identificador", 190));
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("No se encontró el registro que se quiere actualizar.");
                }
            }
        }
    }

    private void preventDetachingLastElevator(
            Connection connection, String serial, int newClientId) throws SQLException {
        int oldClientId = lockClientForElevator(connection, serial);
        if (oldClientId == newClientId) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM ascensor WHERE cliente_id = ?")) {
            statement.setInt(1, oldClientId);
            try (ResultSet results = statement.executeQuery()) {
                results.next();
                if (results.getInt(1) <= 1) {
                    throw new IllegalArgumentException(
                            "No se puede reasignar el último ascensor asociado a un cliente.");
                }
            }
        }
    }

    private int lockClientForElevator(Connection connection, String serial) throws SQLException {
        int clientId;
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT cliente_id FROM ascensor WHERE serial = ? FOR UPDATE")) {
            statement.setString(1, required(serial, "serial", 80));
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("No se encontró el ascensor.");
                }
                clientId = results.getInt(1);
            }
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM cliente WHERE id = ? FOR UPDATE")) {
            statement.setInt(1, clientId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("No se encontró el cliente asociado.");
                }
            }
        }
        return clientId;
    }

    private String email(String value) {
        String email = required(value, "correo", 190).toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("El correo no tiene un formato válido.");
        }
        return email;
    }

    private String requiredPassword(String value) {
        if (value == null || value.length() < 12 || value.length() > 256) {
            throw new IllegalArgumentException("La contraseña debe tener entre 12 y 256 caracteres.");
        }
        return value;
    }

    private String required(String value, String field, int maxLength) {
        String cleaned = value == null ? "" : value.trim();
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("El campo " + field + " es obligatorio.");
        }
        if (cleaned.length() > maxLength) {
            throw new IllegalArgumentException("El campo " + field + " excede " + maxLength + " caracteres.");
        }
        return cleaned;
    }

    private int positiveInt(String value, String field) {
        int parsed = integer(value, field);
        if (parsed <= 0) {
            throw new IllegalArgumentException("El campo " + field + " debe ser mayor que cero.");
        }
        return parsed;
    }

    private int nonNegativeInt(String value, String field) {
        int parsed = integer(value, field);
        if (parsed < 0) {
            throw new IllegalArgumentException("El campo " + field + " no puede ser negativo.");
        }
        return parsed;
    }

    private int integer(String value, String field) {
        try {
            return Integer.parseInt(required(value, field, 10));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("El campo " + field + " debe ser un número entero.", exception);
        }
    }

    private boolean bool(String value, String field) {
        if ("true".equals(value)) {
            return true;
        }
        if ("false".equals(value)) {
            return false;
        }
        throw new IllegalArgumentException("El campo " + field + " debe ser verdadero o falso.");
    }

    private LocalDate date(String value) {
        try {
            return LocalDate.parse(required(value, "fecha", 10));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("La fecha debe tener el formato AAAA-MM-DD.", exception);
        }
    }

    private void requireUpdated(int updated, String message) {
        if (updated != 1) {
            throw new IllegalArgumentException(message);
        }
    }

    private void rollback(Connection connection, Exception failure) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            failure.addSuppressed(rollbackFailure);
        }
    }
}
