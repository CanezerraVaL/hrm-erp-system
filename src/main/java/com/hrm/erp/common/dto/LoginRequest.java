package com.hrm.erp.common.dto;

public record LoginRequest(
    String email,
    String password
) {}