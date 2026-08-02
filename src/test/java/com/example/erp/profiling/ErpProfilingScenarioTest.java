package com.example.erp.profiling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ErpProfilingScenarioTest {
  @TempDir Path temporaryDirectory;

  @Test
  void tinyIntegratedScenarioIsDeterministicAndPreservesBusinessResults() {
    var configuration = new ProfilingConfiguration(2, 2, 4, 2, Duration.ZERO);
    var scenario = new ErpProfilingScenario();

    ProfilingSummary first = scenario.run(configuration, temporaryDirectory.resolve("first.json"));
    ProfilingSummary second =
        scenario.run(configuration, temporaryDirectory.resolve("second.json"));

    assertEquals(first, second);
    assertEquals(2, first.products());
    assertEquals(2, first.customers());
    assertEquals(4, first.orders());
    assertEquals(4, first.fulfilledOrders());
    assertEquals(24, first.remainingStock());
    assertEquals(4, first.externalChecks());
    assertEquals(64, first.checksum().length());
  }

  @Test
  void rejectsConfigurationOutsideExplicitBounds() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new ProfilingConfiguration(1, 1, 100_001, 1, Duration.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> new ProfilingConfiguration(1, 1, 1, 1, Duration.ofMillis(101)));
  }
}
