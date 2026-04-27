package com.hrm.erp.modules.audit.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditLog {
    String action() default "UNKNOWN";
    String entityType() default "UNKNOWN";
    boolean logRequest() default true;
    boolean logResponse() default false;
}