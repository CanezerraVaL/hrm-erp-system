package com.hrm.erp.modules.auth.user;

import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.domain.Role;  // ✅ ADD THIS IMPORT
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
@AllArgsConstructor
public class EmployeeSecurityUser implements UserDetails {

    private final Employee employee;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Role role = employee.getRole();
        if (role != null) {
            return List.of(new SimpleGrantedAuthority(role.getName()));
        }
        return Collections.emptyList();
    }

    @Override
    public String getPassword() {
        return employee.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return employee.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return "ACTIVE".equals(employee.getStatus());
    }

    @Override
    public boolean isAccountNonLocked() {
        return "ACTIVE".equals(employee.getStatus());
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return "ACTIVE".equals(employee.getStatus());
    }
}