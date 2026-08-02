package com.example.erp.adapter.cli;

import java.io.PrintWriter;

/** JVM entry point; all testable command behavior lives in {@link ErpCli}. */
public final class ErpMain {
  private ErpMain() {}

  public static void main(String[] arguments) {
    int exitCode =
        new ErpCli(new PrintWriter(System.out, true), new PrintWriter(System.err, true))
            .run(arguments);
    if (exitCode != ErpCli.SUCCESS) {
      System.exit(exitCode);
    }
  }
}
