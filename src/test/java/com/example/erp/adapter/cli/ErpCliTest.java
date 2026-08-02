package com.example.erp.adapter.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ErpCliTest {
  @TempDir Path temporaryDirectory;

  @Test
  void completesAndReloadsTheCreateToFulfillWorkflow() throws IOException {
    Path stateFile = temporaryDirectory.resolve("erp-state.json");
    var output = new StringWriter();
    var errors = new StringWriter();
    var cli = new ErpCli(new PrintWriter(output), new PrintWriter(errors));

    assertEquals(ErpCli.SUCCESS, cli.run("demo", stateFile.toString()));
    assertEquals(ErpCli.SUCCESS, cli.run("show", stateFile.toString()));

    String rendered = output.toString();
    assertTrue(rendered.contains("state=NEW"));
    assertTrue(rendered.contains("Allocated order: O-100; available stock=7"));
    assertTrue(rendered.contains("state=FULFILLED"));
    assertTrue(rendered.contains("Loaded state successfully"));
    assertTrue(rendered.contains("Available stock: product=P-100 quantity=7"));
    assertTrue(rendered.contains("State: products=1 customers=1 orders=1"));
    assertTrue(errors.toString().isEmpty());
    assertTrue(Files.readString(stateFile).contains("\"state\" : \"FULFILLED\""));
  }

  @Test
  void reportsMalformedInputWithAStableUsageExit() {
    var result = run("demo");

    assertEquals(ErpCli.USAGE_ERROR, result.exitCode());
    assertTrue(result.errors().contains("Input error: expected: demo <state-file>"));
    assertTrue(result.errors().contains("Usage:"));
  }

  @Test
  void reportsPersistenceFailureWithoutAnAdapterStackTrace() throws IOException {
    Path malformed = temporaryDirectory.resolve("malformed.json");
    Files.writeString(malformed, "not JSON");

    var result = run("show", malformed.toString());

    assertEquals(ErpCli.PERSISTENCE_ERROR, result.exitCode());
    assertTrue(result.errors().contains("Persistence error: could not load ERP state"));
  }

  @Test
  void reportsDomainFailureWithAnActionableMessage() {
    Path stateFile = temporaryDirectory.resolve("erp-state.json");
    assertEquals(ErpCli.SUCCESS, run("demo", stateFile.toString()).exitCode());

    var result = run("stock", stateFile.toString(), "UNKNOWN");

    assertEquals(ErpCli.DOMAIN_ERROR, result.exitCode());
    assertTrue(result.errors().contains("ERP error: product does not exist: UNKNOWN"));
  }

  private Result run(String... arguments) {
    var output = new StringWriter();
    var errors = new StringWriter();
    int exitCode = new ErpCli(new PrintWriter(output), new PrintWriter(errors)).run(arguments);
    return new Result(exitCode, output.toString(), errors.toString());
  }

  private record Result(int exitCode, String output, String errors) {}
}
