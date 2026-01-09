package com.ruralaid.service;

import com.ruralaid.dao.ResourceDAO;
import com.ruralaid.exception.InvalidInputException;
import com.ruralaid.exception.ResourceNotAvailableException;
import com.ruralaid.model.Resource;
import com.ruralaid.util.InputValidator;

import java.util.List;
import java.util.Optional;

public class ResourceService {
    private final ResourceDAO resourceDAO;

    public ResourceService(ResourceDAO resourceDAO) {
        this.resourceDAO = resourceDAO;
    }

    public Resource create(Resource resource) {
        validate(resource);
        return resourceDAO.create(resource);
    }

    public Optional<Resource> findById(long id) {
        return resourceDAO.findById(id);
    }

    public List<Resource> findAll() {
        return resourceDAO.findAll();
    }

    public Resource update(Resource resource) {
        validate(resource);
        return resourceDAO.update(resource);
    }

    public boolean delete(long id) {
        return resourceDAO.delete(id);
    }

    public void ensureAvailable(long resourceId, int quantity) {
        Resource resource = resourceDAO.findById(resourceId)
            .orElseThrow(() -> new ResourceNotAvailableException("Resource not found"));
        if (resource.getQuantityAvailable() < quantity) {
            throw new ResourceNotAvailableException("Insufficient quantity available");
        }
    }

    private void validate(Resource resource) {
        InputValidator.requireNonNull(resource, "resource");
        InputValidator.requireNonEmpty(resource.getName(), "name");
        InputValidator.requireNonEmpty(resource.getCategory(), "category");
        InputValidator.requirePositive(resource.getQuantityAvailable(), "quantityAvailable");
        InputValidator.requireNonEmpty(resource.getUnit(), "unit");
        InputValidator.requireNonEmpty(resource.getLocation(), "location");
    }
}
