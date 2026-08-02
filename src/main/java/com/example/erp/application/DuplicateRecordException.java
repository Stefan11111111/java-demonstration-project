package com.example.erp.application;

public final class DuplicateRecordException extends IllegalArgumentException {
  public DuplicateRecordException(String recordType, String identifier) {
    super(recordType + " already exists: " + identifier);
  }
}
