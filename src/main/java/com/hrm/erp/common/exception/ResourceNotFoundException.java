package com.hrm.erp.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ResourceNotFoundException extends RuntimeException {
    
    private final String resourceName;
    private final Object identifier;
    private final HttpStatus status;
    
    // ✅ Constructor with resource name and ID
    public ResourceNotFoundException(String resourceName, Object identifier) {
        super(String.format("%s not found with id: %s", resourceName, identifier));
        this.resourceName = resourceName;
        this.identifier = identifier;
        this.status = HttpStatus.NOT_FOUND;
    }
    
    // ✅ Constructor with custom message
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = "Resource";
        this.identifier = null;
        this.status = HttpStatus.NOT_FOUND;
    }
    
    // ✅ Constructor with message and status
    public ResourceNotFoundException(String message, HttpStatus status) {
        super(message);
        this.resourceName = "Resource";
        this.identifier = null;
        this.status = status;
    }
}