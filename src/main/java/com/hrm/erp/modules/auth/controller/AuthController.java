package com.hrm.erp.modules.auth.controller;

import com.hrm.erp.common.dto.ApiResponse;
import com.hrm.erp.common.dto.AuthResponse;
import com.hrm.erp.common.dto.LoginRequest;
import com.hrm.erp.modules.auth.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")  // ✅ FIXED: Removed /api (context-path already adds it)
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = authenticationService.login(request);
            return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
        } catch (Exception e) {
            return ResponseEntity.status(401)
                .body(ApiResponse.error("AUTH_FAILED", "Invalid credentials: " + e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@RequestBody Object request) {
        return ResponseEntity.ok(ApiResponse.success("Registration pending implementation", "PENDING"));
    }
}