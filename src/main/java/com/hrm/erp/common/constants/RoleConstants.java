package com.hrm.erp.common.constants;

public final class RoleConstants {
    private RoleConstants() {}

    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String HR_ADMIN = "HR_ADMIN";
    public static final String MANAGER = "MANAGER";
    public static final String EMPLOYEE = "EMPLOYEE";

    // Spring Security expects ROLE_ prefix for hasRole() checks
    public static final String ROLE_SUPER_ADMIN = "ROLE_" + SUPER_ADMIN;
    public static final String ROLE_HR_ADMIN = "ROLE_" + HR_ADMIN;
    public static final String ROLE_MANAGER = "ROLE_" + MANAGER;
    public static final String ROLE_EMPLOYEE = "ROLE_" + EMPLOYEE;
}