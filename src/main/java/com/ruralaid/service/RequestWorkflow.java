package com.ruralaid.service;

import com.ruralaid.model.ResourceRequest;

public interface RequestWorkflow {
    ResourceRequest submitRequest(ResourceRequest request);

    ResourceRequest approveRequest(long requestId, long adminId, String note);

    ResourceRequest rejectRequest(long requestId, long adminId, String reason);

    ResourceRequest fulfillRequest(long requestId);
}
