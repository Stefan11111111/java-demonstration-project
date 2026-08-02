package com.example.erp.profiling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** JVM entry point for the independently launched profiling laboratory. */
public final class ProfilingMain {
  private ProfilingMain() {}

  public static void main(String[] args) throws IOException {
    if (args.length > 1) {
      throw new IllegalArgumentException("usage: ProfilingMain [configuration-file]");
    }
    Path configurationFile =
        args.length == 0 ? Path.of("config", "profiling.properties") : Path.of(args[0]);
    Path outputDirectory = Path.of("target", "profiling");
    Files.createDirectories(outputDirectory);
    ProfilingSummary summary =
        new ErpProfilingScenario()
            .run(
                ProfilingConfiguration.load(configurationFile),
                outputDirectory.resolve("erp-state.json"));
    System.out.println(summary);
  }
}
