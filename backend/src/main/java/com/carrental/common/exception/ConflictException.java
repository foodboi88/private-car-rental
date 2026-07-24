package com.carrental.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConflictException extends RuntimeException {
    private static final Logger log = LoggerFactory.getLogger(ConflictException.class);

    public ConflictException(String message) {
        super(message);
        log.warn("ConflictException initialized: {}", message);
    }
}
