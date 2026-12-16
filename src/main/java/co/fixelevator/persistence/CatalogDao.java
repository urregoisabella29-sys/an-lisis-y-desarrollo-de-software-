package co.fixelevator.persistence;

import co.fixelevator.model.Rol;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CatalogDao {
    public List<Map<String, String>> listar(String entidad) throws SQLException {
        return consultar(entidad, null, null);
    }

    public List<Map<String, String>> listarParaRol(String entidad, Rol rol, int usuarioId)
            throws SQLException {
        if (rol == Rol.TECNICO && "mantenimientos".equals(entidad)) {
            return consultar(entidad, "WHERE m.tecnico_id = ?", usuarioId);
        }
        if (rol == Rol.TECNICO && "ascensores".equals(entidad)) {
            return consultar(entidad, "JOIN tecnico_ascensor ta ON ta.ascensor_serial = a.serial "
                    + "WHERE ta.tecnico_id = ?", usuarioId);
        }
        if (rol == Rol.CLIENTE && "ascensores".equals(entidad)) {
            return consultar(entidad, "WHERE a.cliente_id = ?", usuarioId);
        }
        if (rol == Rol.CLIENTE && "mantenimientos".equals(entidad)) {
            return consultar(entidad, "JOIN ascensor filtro_cliente ON filtro_cliente.serial = m.ascensor_serial "
                    + "WHERE filtro_cliente.cliente_id = ?", usuarioId);
        }
        return listar(entidad);
    }

    public Map<String, String> buscar(String entidad, String id) throws SQLException {
        if (id == null || id.isBlank()) {
            return null;
        }
        String idField = idField(entidad);
        for (Map<String, String> row : listar(entidad)) {
            if (id.equals(row.get(idField))) {
                return row;
            }
        }
        return null;
    }

    public Map<String, String> buscarMantenimiento(String id, Rol rol, int usuarioId)
            throws SQLException {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (Map<String, String> row : listarParaRol("mantenimientos", rol, usuarioId)) {
            if (id.equals(row.get("idTicket"))) {
                return row;
            }
        }
        return null;
    }

    public List<Map<String, String>> opciones(String entidad) throws SQLException {
        String sql = switch (entidad) {
            case "clientes" -> "SELECT id AS valor, nombre AS etiqueta FROM usuario "
                    + "WHERE rol = 'CLIENTE' ORDER BY nombre";
            case "tecnicos" -> "SELECT u.id AS valor, u.nombre AS etiqueta FROM usuario u "
                    + "JOIN tecnico t ON t.id = u.id ORDER BY u.nombre";
            case "tecnicosDisponibles" -> "SELECT u.id AS valor, u.nombre AS etiqueta FROM usuario u "
                    + "JOIN tecnico t ON t.id = u.id WHERE t.disponibilidad = TRUE ORDER BY u.nombre";
            case "ascensores" -> "SELECT serial AS valor, serial AS etiqueta FROM ascensor ORDER BY serial";
            case "repuestos" -> "SELECT codigo AS valor, codigo AS etiqueta FROM repuesto ORDER BY codigo";
            default -> throw new IllegalArgumentException("Catálogo de opciones desconocido: " + entidad);
        };
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            return readRows(results);
        }
    }

    public List<Map<String, String>> ascensoresDelTecnico(int tecnicoId) throws SQLException {
        String sql = "SELECT serial AS valor, serial AS etiqueta FROM ("
                + "SELECT a.serial FROM ascensor a JOIN tecnico_ascensor ta "
                + "ON ta.ascensor_serial = a.serial WHERE ta.tecnico_id = ? "
                + "UNION SELECT ascensor_serial FROM mantenimiento WHERE tecnico_id = ?"
                + ") AS ascensores_tecnico ORDER BY serial";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, tecnicoId);
            statement.setInt(2, tecnicoId);
            try (ResultSet results = statement.executeQuery()) {
                return readRows(results);
            }
        }
    }

    public List<Map<String, String>> tecnicosDelAscensor(String serial) throws SQLException {
        String sql = "SELECT tecnico_id AS valor FROM tecnico_ascensor WHERE ascensor_serial = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, serial);
            try (ResultSet results = statement.executeQuery()) {
                return readRows(results);
            }
        }
    }

    public List<Map<String, String>> repuestosDelMantenimiento(int idTicket) throws SQLException {
        String sql = "SELECT codigo_repuesto AS valor FROM mantenimiento_repuesto WHERE id_ticket = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idTicket);
            try (ResultSet results = statement.executeQuery()) {
                return readRows(results);
            }
        }
    }

    private List<Map<String, String>> consultar(String entidad, String filter, Integer value)
            throws SQLException {
        String baseSql = switch (entidad) {
            case "usuarios" -> "SELECT id, nombre, correo, rol FROM usuario "
                    + "WHERE rol IN ('ADMINISTRADOR', 'ASESOR_COMERCIAL')";
            case "tecnicos" -> "SELECT u.id, u.nombre, u.correo, t.especialidad, "
                    + "IF(t.disponibilidad, 'true', 'false') AS disponibilidad "
                    + "FROM usuario u JOIN tecnico t ON t.id = u.id";
            case "clientes" -> "SELECT u.id, u.nombre, u.correo, c.direccion_facturacion AS direccionFacturacion, "
                    + "c.telefono, c.nit_cedula AS nitCedula FROM usuario u "
                    + "JOIN cliente c ON c.id = u.id";
            case "ascensores" -> "SELECT a.serial, a.modelo, a.ubicacion, a.estado, a.capacidad, "
                    + "a.fecha_instalacion AS fechaInstalacion, a.cliente_id AS clienteId, "
                    + "u.nombre AS clienteNombre FROM ascensor a JOIN cliente c ON c.id = a.cliente_id "
                    + "JOIN usuario u ON u.id = c.id";
            case "mantenimientos" -> "SELECT m.id_ticket AS idTicket, m.fecha, m.descripcion, m.tipo, "
                    + "m.stock_minimo AS stockMinimo, m.tecnico_id AS tecnicoId, "
                    + "ut.nombre AS tecnicoNombre, m.ascensor_serial AS ascensorSerial "
                    + "FROM mantenimiento m JOIN usuario ut ON ut.id = m.tecnico_id "
                    + "JOIN ascensor a ON a.serial = m.ascensor_serial";
            case "repuestos" -> "SELECT codigo, cantidad_stock AS cantidadStock FROM repuesto";
            default -> throw new IllegalArgumentException("Entidad desconocida: " + entidad);
        };

        String orderBy = switch (entidad) {
            case "usuarios" -> " ORDER BY nombre, id";
            case "tecnicos", "clientes" -> " ORDER BY u.nombre, u.id";
            case "ascensores" -> " ORDER BY a.serial";
            case "mantenimientos" -> " ORDER BY m.fecha DESC, m.id_ticket DESC";
            case "repuestos" -> " ORDER BY codigo";
            default -> throw new IllegalArgumentException("Entidad desconocida: " + entidad);
        };
        String sql = baseSql + (filter == null ? "" : " " + filter) + orderBy;

        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (value != null) {
                statement.setInt(1, value);
            }
            try (ResultSet results = statement.executeQuery()) {
                return readRows(results);
            }
        }
    }

    private List<Map<String, String>> readRows(ResultSet results) throws SQLException {
        List<Map<String, String>> rows = new ArrayList<>();
        ResultSetMetaData metadata = results.getMetaData();
        int columnCount = metadata.getColumnCount();
        while (results.next()) {
            Map<String, String> row = new LinkedHashMap<>();
            for (int column = 1; column <= columnCount; column++) {
                row.put(metadata.getColumnLabel(column), results.getString(column));
            }
            rows.add(row);
        }
        return rows;
    }

    private String idField(String entidad) {
        return switch (entidad) {
            case "usuarios", "tecnicos", "clientes" -> "id";
            case "ascensores" -> "serial";
            case "mantenimientos" -> "idTicket";
            case "repuestos" -> "codigo";
            default -> throw new IllegalArgumentException("Entidad desconocida: " + entidad);
        };
    }
}
