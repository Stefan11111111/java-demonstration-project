package com.example.erp.profiling;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;

/** Bounded, deterministic inputs for the integrated profiling scenario. */
public record ProfilingConfiguration(
    int productCount, int customerCount, int orderCount, int orderQuantity, Duration delay) {
  private static final int MAX_PRODUCTS = 1_000;
  private static final int MAX_CUSTOMERS = 1_000;
  private static final int MAX_ORDERS = 100_000;
  private static final int MAX_QUANTITY = 1_000;
  private static final int MAX_DELAY_MILLIS = 100;

  public ProfilingConfiguration {
    requireRange(productCount, 1, MAX_PRODUCTS, "productCount");
    requireRange(customerCount, 1, MAX_CUSTOMERS, "customerCount");
    requireRange(orderCount, 1, MAX_ORDERS, "orderCount");
    requireRange(orderQuantity, 1, MAX_QUANTITY, "orderQuantity");
    Objects.requireNonNull(delay, "delay");
    requireRange(delay.toMillis(), 0, MAX_DELAY_MILLIS, "delayMillis");
  }

  public static ProfilingConfiguration load(Path file) {
    Objects.requireNonNull(file, "file");
    Properties properties = new Properties();
    try (Reader reader = Files.newBufferedReader(file)) {
      properties.load(reader);
    } catch (IOException failure) {
      throw new IllegalArgumentException("could not read profiling configuration " + file, failure);
    }
    rejectUnknown(properties);
    return new ProfilingConfiguration(
        integer(properties, "productCount"),
        integer(properties, "customerCount"),
        integer(properties, "orderCount"),
        integer(properties, "orderQuantity"),
        Duration.ofMillis(integer(properties, "delayMillis")));
  }

  private static int integer(Properties properties, String name) {
    String value = properties.getProperty(name);
    if (value == null) {
      throw new IllegalArgumentException("missing profiling property: " + name);
    }
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException failure) {
      throw new IllegalArgumentException("profiling property must be an integer: " + name, failure);
    }
  }

  private static void rejectUnknown(Properties properties) {
    var known =
        java.util.Set.of(
            "productCount", "customerCount", "orderCount", "orderQuantity", "delayMillis");
    properties.stringPropertyNames().stream()
        .filter(name -> !known.contains(name))
        .findFirst()
        .ifPresent(
            name -> {
              throw new IllegalArgumentException("unknown profiling property: " + name);
            });
  }

  private static void requireRange(long value, long minimum, long maximum, String name) {
    if (value < minimum || value > maximum) {
      throw new IllegalArgumentException(name + " must be between " + minimum + " and " + maximum);
    }
  }
}
