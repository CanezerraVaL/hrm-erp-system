package com.hrm.erp.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
// REMOVED: import org.springframework.http.HttpStatus; (unused)

@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS(200, "SUCCESS", "Operation successful"),
    BAD_REQUEST(400, "BAD_REQUEST", "Invalid input parameters"),
    UNAUTHORIZED(401, "UNAUTHORIZED", "Authentication required"),
    FORBIDDEN(403, "FORBIDDEN", "Access denied"),
    NOT_FOUND(404, "NOT_FOUND", "Resource not found"),
    CONFLICT(409, "CONFLICT", "Resource already exists"),
    VALIDATION_ERROR(422, "VALIDATION_ERROR", "Input validation failed"),
    BUSINESS_ERROR(400, "BUSINESS_ERROR", "Business rule violation"),
    INTERNAL_ERROR(500, "INTERNAL_ERROR", "Unexpected server error");

    private final int code;
    private final String type;
    private final String message;
}