package com.carrental.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuotaExceededException extends RuntimeException{
  private static final Logger log = LoggerFactory.getLogger(QuotaExceededException.class);

  public QuotaExceededException(String message) {
    super(message);
    log.warn("QuotaExceededException initialized: {}", message);
  }
}
