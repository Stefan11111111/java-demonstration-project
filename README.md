# Java ERP Demonstration

This repository builds a small, framework-independent ERP demonstration while teaching idiomatic
Java to an experienced C++ developer. The framework-independent core supports products, customers,
inventory, sales orders, atomic stock allocation, and fulfillment. A Jackson adapter saves and
loads complete ERP state as local JSON, while a thin CLI demonstrates the complete workflow.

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

## JSON persistence

`ErpState` is an immutable snapshot of products, customers, non-zero stock balances, orders, lines,
and order states. `ErpStateStore` is the core-owned persistence interface. The core has no Jackson or
filesystem imports; `JacksonFileErpStateStore` in the JSON adapter implements that interface and
owns all JSON mapping and file handling.

The caller selects the state-file location by passing a `Path` to the adapter. Its parent directory
must already exist. Saving writes indented JSON to a temporary file beside the destination and then
replaces the destination atomically when the filesystem supports it. Loading returns a snapshot;
`ErpService.restore(snapshot)` constructs and validates an entirely fresh core before it is exposed.
This means a malformed or inconsistent file cannot partially modify an already-running core.

Typical application composition is:

```java
Path stateFile = Path.of("erp-state.json");
ErpStateStore store = new JacksonFileErpStateStore(stateFile);
store.save(erp.snapshot());
ErpService restored = ErpService.restore(store.load());
```

The JSON deliberately uses plain identifiers, names, integer quantities, and enum state names so it
is easy to inspect. Do not edit it while saving. A missing file, malformed JSON, invalid restored
domain data, inaccessible path, or failed write throws `PersistenceException`; its message names the
operation and absolute path, and its cause retains the lower-level diagnosis. Recovery is explicit:
correct permissions or the path, repair/restore the JSON from a known-good copy, then load again.

Java's try-with-resources/resource APIs and exception causes fill roles often handled with RAII and
nested `std::exception` types in C++. Here Jackson owns its streams internally, NIO performs the
move, and exception translation keeps adapter details out of the core-facing API.

## Command-line demonstration

Package the application first, then launch its configured main class through Maven:

```shell
mvn package
mvn exec:java -Dexec.args="help"
```

The CLI syntax is:

```text
demo <state-file>                 run, save, and reload the complete sample workflow
show <state-file>                 load and summarize persisted state
stock <state-file> <product-id>   load and inspect one product's available stock
help                              print command syntax
```

Run this copyable demonstration from the repository root. The destination's parent directory must
already exist:

```shell
mvn exec:java -Dexec.args="demo target/demo-state.json"
mvn exec:java -Dexec.args="show target/demo-state.json"
cat target/demo-state.json
```

The demo creates product `P-100` and customer `C-100`, receives 10 units, and creates order `O-100`
for 3 units. Its output shows the order moving from `NEW` to `FULFILLED`, stock falling from 10 to 7,
the JSON save location, and the same values after loading into a fresh core. The second command
proves a separate CLI invocation can load and inspect the file; the final command exposes the
learner-readable JSON directly.

The CLI only parses arguments, composes adapters and core objects, invokes `ErpService`, and renders
results. Product references, positive quantities, stock allocation, and order transitions remain
core rules. Exit code 2 denotes invalid command syntax, 3 a domain failure, and 4 a persistence
failure. Messages go to standard error for failures and name the corrective context without printing
an implementation stack trace. `ErpMain` is the JVM entry point; unlike a C++ executable, Maven runs
the compiled Java class with its dependency classpath assembled from `pom.xml`.

## Profiling laboratory

The independently launched profiling scenario composes the real core, deterministic local service
adapter, and Jackson file adapter. It creates master data, receives stock, allocates and fulfills
orders, saves the complete state under `target/profiling/erp-state.json`, reloads it, and prints a
stable business summary. It uses no network and is never launched by `mvn verify`.

Run the checked-in standard workload from the repository root:

```shell
./run-profiling.sh
```

The expected result is:

```text
ProfilingSummary[products=32, customers=8, orders=3000, fulfilledOrders=3000, remainingStock=328, externalChecks=3000, checksum=afb9946a573bcb819238307bfc4ad9cee8ee83d4fe4437575f4cc06d36ba36ee]
```

Run it repeatedly with the same configuration to confirm that the business values and checksum do
not change. The launcher builds without running tests, then starts `ProfilingMain`; ordinary quality
verification remains the separate `mvn verify` command.

`config/profiling.properties` controls `productCount` (1–1000), `customerCount` (1–1000),
`orderCount` (1–100000), `orderQuantity` (1–1000), and `delayMillis` (0–100). Every property is
required, unknown properties fail fast, and all identifiers are derived deterministically from these
values. To use another bounded configuration, pass its path to `./run-profiling.sh`.

All three performance problems are intentional teaching fixtures and are active together in the
standard run:

- inventory allocation repeats a CPU calculation in real order processing;
- a core-owned fulfillment-check port calls a deterministic local adapter that blocks for the
  configured delay and preserves Java thread interruption; and
- JSON mapping creates avoidable temporary strings in the real save path, producing allocation and
  garbage-collection pressure.

These inefficiencies deliberately remain in Milestone 5. Milestone 6 records profiler evidence
before locating and optimizing each one while preserving this exact observable result.
