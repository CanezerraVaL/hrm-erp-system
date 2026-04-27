package com.hrm.erp.modules.auth.service;

import com.hrm.erp.modules.auth.user.EmployeeSecurityUser;
import com.hrm.erp.modules.employee.repository.EmployeeRepository; // Assumed existing repo
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return employeeRepository.findByEmail(email)
                .map(EmployeeSecurityUser::new)
                .orElseThrow(() -> {
                    log.warn("Login failed for unknown email: {}", email);
                    return new UsernameNotFoundException("User not found with email: " + email);
                });
    }
}