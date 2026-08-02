package com.example.erp.application;

/** An actionable failure at the persistence boundary, with the adapter cause retained. */
public final class PersistenceException extends RuntimeException {
  public PersistenceException(String message, Throwable cause) {
    super(message, cause);
  }
}
