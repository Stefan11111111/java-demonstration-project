package com.example.erp.application;

/** Reports that fulfillment could not complete its external precondition check. */
public final class FulfillmentCheckException extends IllegalStateException {
  public FulfillmentCheckException(String message, Throwable cause) {
    super(message, cause);
  }
}
