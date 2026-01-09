package com.ruralaid.service;

import com.ruralaid.dao.RequestDAO;
import com.ruralaid.dao.ResourceDAO;
import com.ruralaid.exception.DatabaseOperationException;
import com.ruralaid.exception.InvalidInputException;
import com.ruralaid.exception.ResourceNotAvailableException;
import com.ruralaid.model.RequestStatus;
import com.ruralaid.model.Resource;
import com.ruralaid.model.ResourceRequest;
import com.ruralaid.util.InputValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class RequestService implements RequestWorkflow {
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestService.class);

    private final RequestDAO requestDAO;
    private final ResourceDAO resourceDAO;
    private final DataSource dataSource;

    public RequestService(RequestDAO requestDAO, ResourceDAO resourceDAO, DataSource dataSource) {
        this.requestDAO = requestDAO;
        this.resourceDAO = resourceDAO;
        this.dataSource = dataSource;
    }

    public List<ResourceRequest> findAll() {
        return requestDAO.findAll();
    }

    public Optional<ResourceRequest> findById(long id) {
        return requestDAO.findById(id);
    }

    @Override
    public ResourceRequest submitRequest(ResourceRequest request) {
        validateRequest(request);
        Resource resource = resourceDAO.findById(request.getResourceId())
            .orElseThrow(() -> new ResourceNotAvailableException("Resource not found"));
        if (resource.getQuantityAvailable() < request.getQuantityRequested()) {
            throw new ResourceNotAvailableException("Insufficient quantity available");
        }
        request.setStatus(RequestStatus.PENDING);
        return requestDAO.create(request);
    }

    @Override
    public ResourceRequest approveRequest(long requestId, long adminId, String note) {
        ResourceRequest request = loadRequestOrThrow(requestId);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidInputException("Only pending requests can be approved");
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            boolean decremented = resourceDAO.decrementQuantity(request.getResourceId(), request.getQuantityRequested(), connection);
            if (!decremented) {
                connection.rollback();
                throw new ResourceNotAvailableException("Insufficient resource quantity");
            }
            boolean updated = requestDAO.updateStatus(requestId, RequestStatus.APPROVED, adminId, note, connection);
            if (!updated) {
                connection.rollback();
                throw new DatabaseOperationException("Failed to update request status", null);
            }
            connection.commit();
            request.setStatus(RequestStatus.APPROVED);
            request.setApprovedBy(adminId);
            request.setNotes(note);
            return request;
        } catch (SQLException e) {
            LOGGER.error("Error approving request", e);
            throw new DatabaseOperationException("Error approving request", e);
        }
    }

    @Override
    public ResourceRequest rejectRequest(long requestId, long adminId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new InvalidInputException("Rejection reason is required");
        }
        ResourceRequest request = loadRequestOrThrow(requestId);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidInputException("Only pending requests can be rejected");
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            boolean updated = requestDAO.updateStatus(requestId, RequestStatus.REJECTED, adminId, reason, connection);
            if (!updated) {
                connection.rollback();
                throw new DatabaseOperationException("Failed to reject request", null);
            }
            connection.commit();
            request.setStatus(RequestStatus.REJECTED);
            request.setApprovedBy(adminId);
            request.setNotes(reason);
            return request;
        } catch (SQLException e) {
            LOGGER.error("Error rejecting request", e);
            throw new DatabaseOperationException("Error rejecting request", e);
        }
    }

    @Override
    public ResourceRequest fulfillRequest(long requestId) {
        ResourceRequest request = loadRequestOrThrow(requestId);
        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new InvalidInputException("Only approved requests can be fulfilled");
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            boolean updated = requestDAO.updateStatus(requestId, RequestStatus.FULFILLED, request.getApprovedBy(), request.getNotes(), connection);
            if (!updated) {
                connection.rollback();
                throw new DatabaseOperationException("Failed to fulfill request", null);
            }
            connection.commit();
            request.setStatus(RequestStatus.FULFILLED);
            return request;
        } catch (SQLException e) {
            LOGGER.error("Error fulfilling request", e);
            throw new DatabaseOperationException("Error fulfilling request", e);
        }
    }

    public boolean delete(long id) {
        return requestDAO.delete(id);
    }

    private void validateRequest(ResourceRequest request) {
        InputValidator.requireNonNull(request, "request");
        InputValidator.requirePositive(request.getQuantityRequested(), "quantityRequested");
        if (request.getResourceId() <= 0) {
            throw new InvalidInputException("resourceId is required");
        }
        if (request.getRequesterId() <= 0) {
            throw new InvalidInputException("requesterId is required");
        }
    }

    private ResourceRequest loadRequestOrThrow(long requestId) {
        return requestDAO.findById(requestId)
            .orElseThrow(() -> new InvalidInputException("Request not found"));
    }
}
