package com.hrm.erp.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    private boolean success;
    private String code;
    private String message;
    private T data;
    private int statusCode;
    
    // ✅ Success with data only
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "SUCCESS", "Operation successful", data, HttpStatus.OK.value());
    }
    
    // ✅ Success with data and message
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, "SUCCESS", message, data, HttpStatus.OK.value());
    }
    
    // ✅ Success with no data (Void)
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(true, "SUCCESS", "Operation successful", null, HttpStatus.OK.value());
    }
    
    // ✅ Success with message only (for Void operations)
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, "SUCCESS", message, null, HttpStatus.OK.value());
    }
    
    // ✅ Error with code and message (NO data)
    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>(false, code, message, null, HttpStatus.BAD_REQUEST.value());
    }
    
    // ✅ Error with code, message, and status
    public static <T> ApiResponse<T> error(String code, String message, HttpStatus status) {
        return new ApiResponse<>(false, code, message, null, status.value());
    }
    
    // ✅ Error with code, message, and data (for validation errors)
    public static <T> ApiResponse<T> error(String code, String message, T data) {
        return new ApiResponse<>(false, code, message, data, HttpStatus.BAD_REQUEST.value());
    }
    
    // ✅ Error with code, message, data, and status
    public static <T> ApiResponse<T> error(String code, String message, T data, HttpStatus status) {
        return new ApiResponse<>(false, code, message, data, status.value());
    }
    
    // ✅ Error with message and status code (int)
    public static <T> ApiResponse<T> error(String message, int statusCode) {
        return new ApiResponse<>(false, "ERROR", message, null, statusCode);
    }
    
    // ✅ Error with message and HttpStatus
    public static <T> ApiResponse<T> error(String message, HttpStatus status) {
        return new ApiResponse<>(false, "ERROR", message, null, status.value());
    }
}