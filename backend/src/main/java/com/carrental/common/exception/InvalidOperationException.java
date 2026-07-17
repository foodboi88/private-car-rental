package com.carrental.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InvalidOperationException extends RuntimeException {
    private static final Logger log = LoggerFactory.getLogger(InvalidOperationException.class);

    public InvalidOperationException(String message) {
        super(message);
        log.warn("InvalidOperationException initialized: {}", message);
    }
}
