package com.example.erp.application;

/** Replaceable persistence port owned by the application core. */
public interface ErpStateStore {
  ErpState load() throws PersistenceException;

  void save(ErpState state) throws PersistenceException;
}
