package com.hrm.erp.modules.auth.service;

import com.hrm.erp.common.dto.AuthResponse;
import com.hrm.erp.common.dto.LoginRequest;
import com.hrm.erp.common.utils.JwtUtils;
import com.hrm.erp.modules.auth.user.EmployeeSecurityUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    // private final EmployeeUserDetailsService userDetailsService;  // ❌ REMOVE (not used)

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        EmployeeSecurityUser userDetails = (EmployeeSecurityUser) authentication.getPrincipal();
        String accessToken = jwtUtils.generateToken(userDetails);
        String refreshToken = jwtUtils.generateRefreshToken(userDetails);

        log.info("User logged in successfully: {}", request.email());

        return AuthResponse.of(
                accessToken, 
                refreshToken, 
                jwtUtils.extractExpiration(accessToken).getTime() - System.currentTimeMillis(),  // ✅ Ensure this is public in JwtUtils
                userDetails.getAuthorities().stream()
                        .map(auth -> auth.getAuthority())
                        .toList()
        );
    }
}