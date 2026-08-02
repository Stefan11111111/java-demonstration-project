# Java ERP Demonstration

This repository builds a small, framework-independent ERP demonstration while teaching idiomatic
Java to an experienced C++ developer. The framework-independent core supports products, customers,
inventory, sales orders, atomic stock allocation, and fulfillment. Persistence and CLI adapters are
added in later milestones.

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

## ERP core

The `domain` package contains immutable identifiers and values, master-data records, order lines,
and the stateful `SalesOrder`. Java records give identifiers and other values generated value-based
equality; unlike a C++ value object, a record variable still holds a reference, so constructors and
collection boundaries reject `null` explicitly. `SalesOrder` copies its line list and exposes an
unmodifiable view so callers cannot bypass its invariants by mutating a shared collection.

The `application` package owns in-memory catalogs, inventory, the order book, and `ErpService`, the
narrow facade used to run the core workflow. Lookups that may legitimately miss use `Optional` on
catalog `find` methods. Operations that require a record throw `MissingRecordException`; duplicate
creation, insufficient stock, and invalid order transitions have distinct exception types.

Stock is deducted during allocation, not fulfillment. Allocation first validates and aggregates the
complete set of order lines, then checks every product balance before changing any balance. A
shortage therefore leaves both all inventory entries and the order's `NEW` state unchanged.
