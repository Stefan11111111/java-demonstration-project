package com.example.erp.adapter.json;

import com.example.erp.application.ErpState;
import com.example.erp.application.ErpStateStore;
import com.example.erp.application.PersistenceException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/** Human-readable JSON storage using a temporary file and atomic replacement when supported. */
public final class JacksonFileErpStateStore implements ErpStateStore {
  private final Path file;
  private final Path directory;
  private final String fileName;
  private final ObjectMapper objectMapper;
  private final JsonStateMapper mapper = new JsonStateMapper();

  public JacksonFileErpStateStore(Path file) {
    this.file = Objects.requireNonNull(file, "file").toAbsolutePath();
    directory = Objects.requireNonNull(this.file.getParent(), "file must have a parent directory");
    fileName = Objects.requireNonNull(this.file.getFileName(), "file must have a name").toString();
    objectMapper =
        new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
  }

  @Override
  public ErpState load() {
    try {
      JsonState jsonState = objectMapper.readValue(file.toFile(), JsonState.class);
      return mapper.toCore(jsonState);
    } catch (IOException | RuntimeException failure) {
      throw new PersistenceException("could not load ERP state from " + file, failure);
    }
  }

  @Override
  public void save(ErpState state) {
    Objects.requireNonNull(state, "state");
    Path temporary = null;
    try {
      temporary = Files.createTempFile(directory, fileName, ".tmp");
      objectMapper.writeValue(temporary.toFile(), mapper.toJson(state));
      replace(temporary);
    } catch (IOException | RuntimeException failure) {
      throw new PersistenceException("could not save ERP state to " + file, failure);
    } finally {
      deleteTemporary(temporary);
    }
  }

  private void replace(Path temporary) throws IOException {
    try {
      Files.move(
          temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (AtomicMoveNotSupportedException ignored) {
      Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
    }
  }

  private static void deleteTemporary(Path temporary) {
    if (temporary == null) {
      return;
    }
    try {
      Files.deleteIfExists(temporary);
    } catch (IOException ignored) {
      // The primary save failure is more useful than a best-effort cleanup failure.
    }
  }
}
