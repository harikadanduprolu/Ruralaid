package com.ruralaid.dao;

import com.ruralaid.exception.DatabaseOperationException;
import com.ruralaid.model.Resource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ResourceDAO implements CrudOperations<Resource> {
    private final DataSource dataSource;

    public ResourceDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Resource create(Resource resource) {
        String sql = "INSERT INTO resources(name, category, description, quantity_available, unit, location, created_at, updated_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, resource.getName());
            ps.setString(2, resource.getCategory());
            ps.setString(3, resource.getDescription());
            ps.setInt(4, resource.getQuantityAvailable());
            ps.setString(5, resource.getUnit());
            ps.setString(6, resource.getLocation());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    resource.setId(rs.getLong(1));
                }
            }
            return resource;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create resource", e);
        }
    }

    @Override
    public Optional<Resource> findById(long id) {
        String sql = "SELECT id, name, category, description, quantity_available, unit, location, created_at, updated_at FROM resources WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to find resource", e);
        }
    }

    @Override
    public List<Resource> findAll() {
        String sql = "SELECT id, name, category, description, quantity_available, unit, location, created_at, updated_at FROM resources";
        List<Resource> resources = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resources.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to list resources", e);
        }
        return resources;
    }

    @Override
    public Resource update(Resource resource) {
        String sql = "UPDATE resources SET name = ?, category = ?, description = ?, quantity_available = ?, unit = ?, location = ?, updated_at = NOW() WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, resource.getName());
            ps.setString(2, resource.getCategory());
            ps.setString(3, resource.getDescription());
            ps.setInt(4, resource.getQuantityAvailable());
            ps.setString(5, resource.getUnit());
            ps.setString(6, resource.getLocation());
            ps.setLong(7, resource.getId());
            ps.executeUpdate();
            return resource;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update resource", e);
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM resources WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to delete resource", e);
        }
    }

    public boolean decrementQuantity(long resourceId, int quantity, Connection externalConnection) throws SQLException {
        String sql = "UPDATE resources SET quantity_available = quantity_available - ?, updated_at = NOW() WHERE id = ? AND quantity_available >= ?";
        PreparedStatement ps = (externalConnection != null)
            ? externalConnection.prepareStatement(sql)
            : dataSource.getConnection().prepareStatement(sql);
        try (ps) {
            ps.setInt(1, quantity);
            ps.setLong(2, resourceId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean incrementQuantity(long resourceId, int quantity, Connection externalConnection) throws SQLException {
        String sql = "UPDATE resources SET quantity_available = quantity_available + ?, updated_at = NOW() WHERE id = ?";
        PreparedStatement ps = (externalConnection != null)
            ? externalConnection.prepareStatement(sql)
            : dataSource.getConnection().prepareStatement(sql);
        try (ps) {
            ps.setInt(1, quantity);
            ps.setLong(2, resourceId);
            return ps.executeUpdate() > 0;
        }
    }

    private Resource mapRow(ResultSet rs) throws SQLException {
        Resource resource = new Resource();
        resource.setId(rs.getLong("id"));
        resource.setName(rs.getString("name"));
        resource.setCategory(rs.getString("category"));
        resource.setDescription(rs.getString("description"));
        resource.setQuantityAvailable(rs.getInt("quantity_available"));
        resource.setUnit(rs.getString("unit"));
        resource.setLocation(rs.getString("location"));
        resource.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        resource.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return resource;
    }
}
