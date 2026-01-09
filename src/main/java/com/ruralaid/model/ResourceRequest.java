package com.ruralaid.model;

import java.time.LocalDateTime;

public class ResourceRequest {
    private long id;
    private long resourceId;
    private long requesterId;
    private int quantityRequested;
    private RequestStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime updatedAt;
    private Long approvedBy;
    private String notes;

    public ResourceRequest() {
    }

    public ResourceRequest(long id, long resourceId, long requesterId, int quantityRequested, RequestStatus status,
                           LocalDateTime requestedAt, LocalDateTime updatedAt, Long approvedBy, String notes) {
        this.id = id;
        this.resourceId = resourceId;
        this.requesterId = requesterId;
        this.quantityRequested = quantityRequested;
        this.status = status;
        this.requestedAt = requestedAt;
        this.updatedAt = updatedAt;
        this.approvedBy = approvedBy;
        this.notes = notes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getResourceId() {
        return resourceId;
    }

    public void setResourceId(long resourceId) {
        this.resourceId = resourceId;
    }

    public long getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(long requesterId) {
        this.requesterId = requesterId;
    }

    public int getQuantityRequested() {
        return quantityRequested;
    }

    public void setQuantityRequested(int quantityRequested) {
        this.quantityRequested = quantityRequested;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
