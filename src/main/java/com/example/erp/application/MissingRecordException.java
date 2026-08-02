package com.example.erp.application;

public final class MissingRecordException extends IllegalArgumentException {
  public MissingRecordException(String recordType, String identifier) {
    super(recordType + " does not exist: " + identifier);
  }
}
