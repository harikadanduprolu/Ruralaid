package com.ruralaid.dao;

import com.ruralaid.exception.DatabaseOperationException;
import com.ruralaid.model.RequestStatus;
import com.ruralaid.model.ResourceRequest;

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

public class RequestDAO implements CrudOperations<ResourceRequest> {
    private final DataSource dataSource;

    public RequestDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public ResourceRequest create(ResourceRequest request) {
        String sql = "INSERT INTO resource_requests(resource_id, requester_id, quantity_requested, status, requested_at, updated_at, approved_by, notes) " +
            "VALUES (?, ?, ?, ?, NOW(), NOW(), ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, request.getResourceId());
            ps.setLong(2, request.getRequesterId());
            ps.setInt(3, request.getQuantityRequested());
            ps.setString(4, request.getStatus().name());
            if (request.getApprovedBy() != null) {
                ps.setLong(5, request.getApprovedBy());
            } else {
                ps.setNull(5, java.sql.Types.BIGINT);
            }
            ps.setString(6, request.getNotes());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    request.setId(rs.getLong(1));
                }
            }
            return request;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create request", e);
        }
    }

    @Override
    public Optional<ResourceRequest> findById(long id) {
        String sql = "SELECT id, resource_id, requester_id, quantity_requested, status, requested_at, updated_at, approved_by, notes " +
            "FROM resource_requests WHERE id = ?";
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
            throw new DatabaseOperationException("Failed to find request", e);
        }
    }

    @Override
    public List<ResourceRequest> findAll() {
        String sql = "SELECT id, resource_id, requester_id, quantity_requested, status, requested_at, updated_at, approved_by, notes FROM resource_requests";
        List<ResourceRequest> requests = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                requests.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to list requests", e);
        }
        return requests;
    }

    @Override
    public ResourceRequest update(ResourceRequest request) {
        String sql = "UPDATE resource_requests SET resource_id = ?, requester_id = ?, quantity_requested = ?, status = ?, " +
            "updated_at = NOW(), approved_by = ?, notes = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, request.getResourceId());
            ps.setLong(2, request.getRequesterId());
            ps.setInt(3, request.getQuantityRequested());
            ps.setString(4, request.getStatus().name());
            if (request.getApprovedBy() != null) {
                ps.setLong(5, request.getApprovedBy());
            } else {
                ps.setNull(5, java.sql.Types.BIGINT);
            }
            ps.setString(6, request.getNotes());
            ps.setLong(7, request.getId());
            ps.executeUpdate();
            return request;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update request", e);
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM resource_requests WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to delete request", e);
        }
    }

    public boolean updateStatus(long requestId, RequestStatus status, Long adminId, String note, Connection externalConnection) throws SQLException {
        String sql = "UPDATE resource_requests SET status = ?, approved_by = ?, notes = ?, updated_at = NOW() WHERE id = ?";
        PreparedStatement ps = (externalConnection != null)
            ? externalConnection.prepareStatement(sql)
            : dataSource.getConnection().prepareStatement(sql);
        try (ps) {
            ps.setString(1, status.name());
            if (adminId != null) {
                ps.setLong(2, adminId);
            } else {
                ps.setNull(2, java.sql.Types.BIGINT);
            }
            ps.setString(3, note);
            ps.setLong(4, requestId);
            return ps.executeUpdate() > 0;
        }
    }

    private ResourceRequest mapRow(ResultSet rs) throws SQLException {
        ResourceRequest request = new ResourceRequest();
        request.setId(rs.getLong("id"));
        request.setResourceId(rs.getLong("resource_id"));
        request.setRequesterId(rs.getLong("requester_id"));
        request.setQuantityRequested(rs.getInt("quantity_requested"));
        request.setStatus(RequestStatus.valueOf(rs.getString("status")));
        request.setRequestedAt(rs.getTimestamp("requested_at").toLocalDateTime());
        request.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        long approvedBy = rs.getLong("approved_by");
        if (!rs.wasNull()) {
            request.setApprovedBy(approvedBy);
        }
        request.setNotes(rs.getString("notes"));
        return request;
    }
}
