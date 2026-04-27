package com.hrm.erp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAspectJAutoProxy
@EnableAsync
public class AuditConfig {
    // AspectJ is enabled via annotation. 
    // Async enabled for potential future async audit logging improvements.
}