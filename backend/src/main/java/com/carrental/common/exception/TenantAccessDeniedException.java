package com.carrental.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TenantAccessDeniedException extends RuntimeException {
    private static final Logger log = LoggerFactory.getLogger(TenantAccessDeniedException.class);

    public TenantAccessDeniedException(String message) {
        super(message);
        log.warn("TenantAccessDeniedException initialized: {}", message);
    }
}
