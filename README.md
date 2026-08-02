# Java ERP Demonstration

This repository builds a small, framework-independent ERP demonstration while teaching idiomatic
Java to an experienced C++ developer. The project currently contains the Java 25 and Maven
foundation; ERP behavior will be added in later milestones.

## Prerequisites

- JDK 25 (not merely a Java runtime)
- Maven 3.9 or newer

Confirm that Maven uses the intended JDK:

```shell
java -version
mvn -version
```

Unlike a typical C++ build, Maven derives most build steps and paths from conventions rather than a
handwritten build graph. The `pom.xml` declares the Java release, test dependency, and build plugins.

## Build and quality commands

Run these commands from the repository root:

```shell
# Compile production code.
mvn compile

# Run the JUnit test suite (compiling tests first).
mvn test

# Rewrite Java, POM, and Markdown files into the configured format.
mvn spotless:apply

# Run the authoritative gate: formatting check, compilation, tests, and SpotBugs.
mvn verify
```

`mvn spotless:check` checks formatting without changing files. Maven runs lifecycle phases in order,
so `verify` also performs earlier phases such as `compile` and `test`. SpotBugs inspects compiled JVM
bytecode for suspicious patterns; it is closer to adding a static-analysis stage to a C++ build than
to a compiler warning level.

## Project layout

Maven's standard directories keep inputs separate from generated output:

```text
pom.xml                         build and dependency configuration
src/main/java/                  production Java source
src/test/java/                  JUnit test source
target/                         generated classes, reports, and packaged artifacts
```

The package root is `com.example.erp`. Java package names correspond to source directories:

```text
com.example.erp.domain          business concepts and invariants
com.example.erp.application     use cases and core-owned ports
com.example.erp.adapter.cli     command-line adapter
com.example.erp.adapter.json    Jackson and filesystem adapter
```

Dependencies point inward. Adapters may call the application core, and the application layer may use
the domain. The domain and application packages must not import CLI, JSON, Jackson, or filesystem
details. This keeps the core usable and testable without either adapter.

Maven creates `target/`; do not edit or commit it. It is analogous to an out-of-source C++ build
directory and can be removed and recreated with `mvn clean verify`.
