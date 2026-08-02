# Java ERP Demonstration Project

## Vision

This repository is a learning-oriented Java 25 project built around a small but coherent enterprise resource planning (ERP) application. Its purpose is to demonstrate idiomatic Java engineering in a domain large enough to exercise modeling, testing, persistence, tooling, and profiling without becoming a production ERP system.

The intended learner is an experienced C++ developer. The project should therefore explain Java concepts that differ materially from C++—including garbage collection, reference semantics, records and value types, exceptions, collections, build conventions, and JVM tooling—while still favoring idiomatic Java rather than translating C++ patterns mechanically.

## Product Goal

The application will model a single-user, local order-and-inventory workflow. A user should be able to:

- create and find products and customers;
- record and inspect available stock;
- create a sales order containing one or more products;
- allocate the required stock to an order; and
- fulfill an allocated order and observe the resulting inventory state.

Together, these capabilities must form one complete demonstration: create master data, receive stock, place an order, allocate inventory, fulfill the order, persist the result, and load it again.

This is deliberately a simple ERP. Business rules should be realistic enough to make the design meaningful, but teaching clear Java code takes priority over reproducing every feature of a commercial system.

## Architecture

The project will separate business behavior from delivery and infrastructure concerns.

### Domain and application core

The core will contain the ERP concepts, invariants, and use cases. It must be framework-independent and usable without the command-line interface or direct knowledge of JSON or Jackson.

Domain concepts should be modeled explicitly instead of being represented by unrelated strings and primitive values. Public APIs should be small, null behavior should be unambiguous, and mutable state should be contained behind operations that preserve business invariants.

### Command-line interface

A thin CLI will demonstrate the complete workflow. It may translate command-line input into application calls and render results, but it must not contain business rules. The CLI is a learning and demonstration adapter, not the primary architecture of the application.

### Persistence

Persistence will sit behind replaceable interfaces owned by the application core. The initial implementation will store state in human-readable JSON files using Jackson. Jackson-specific models, configuration, and exceptions must remain in the persistence adapter rather than leaking into the domain API.

The persisted representation should be inspectable by a learner and support saving and restoring a complete application state. This is local, single-user storage; concurrent writers, distributed consistency, and database migration infrastructure are outside the initial scope.

## Business Rules and Failure Behavior

The model must make invalid states and failed operations visible and predictable.

- Identifiers and required text values must not be null or blank.
- Product quantities must be whole, positive values when stock is received or an order line is created.
- An order may contain only known products and must belong to a known customer.
- Stock allocation must fail without partially changing state when available inventory cannot satisfy the complete request.
- Fulfilling an order must be allowed only after its stock has been allocated.
- Order state transitions must be explicit. At minimum, the model must distinguish a newly created order, an allocated order, and a fulfilled order; invalid or repeated transitions must fail clearly.
- Lookups for missing products, customers, or orders must produce a documented absence or domain error rather than an accidental null dereference.
- Malformed, missing, or inaccessible persistence files must produce actionable errors. Failed loading or saving must not silently discard or corrupt the in-memory state.

The implementation may refine the exact exception and return types, but callers must be able to distinguish invalid input, missing data, invalid business transitions, insufficient stock, and persistence failures.

## Learning Goals

By completing the core project, the learner should be able to:

- organize a Maven-based Java 25 application;
- model a domain with classes, records, enums, interfaces, and collections;
- use encapsulation and immutability to protect invariants;
- separate application logic from CLI and persistence adapters;
- handle invalid input, expected absence, and exceptional failures deliberately;
- write focused unit and integration tests with JUnit 5;
- serialize application state with Jackson without coupling the domain to JSON; and
- use automated formatting and static analysis as part of the normal development loop.

## Engineering Standards

The project will use:

- Java 25 as the language and runtime baseline;
- Maven as the build and dependency-management tool;
- JUnit 5 for automated tests;
- Spotless for deterministic source formatting;
- SpotBugs for static code analysis; and
- Jackson for JSON persistence.

Production code should prefer composition, explicit dependencies, narrow interfaces, immutable values, and standard-library facilities. Third-party dependencies should be introduced only when they serve an identified project goal.

Tests are part of the design rather than an afterthought. They must be deterministic, independent of execution order, and focused on externally observable behavior. Unit tests should cover domain rules and application services, while integration tests should cover JSON persistence and the complete CLI workflow.

Before an agent finishes an implementation task, it must:

1. run `mvn spotless:apply` to format the project;
2. run `mvn verify` to compile production and test code, execute the full JUnit suite, and run configured static analysis; and
3. report any remaining failures, including whether they were introduced by the task or depend on the local environment.

The Maven lifecycle must be configured so that `mvn verify` is the authoritative quality gate. Formatting checks and SpotBugs analysis must not rely solely on an IDE or an undocumented manual step.

## Delivery Milestones

### 1. Project foundation

Create the Java 25 Maven project, establish the package structure, and configure JUnit 5, Spotless, and SpotBugs. The empty project must already pass the normal quality gate.

### 2. ERP core

Implement products, customers, inventory, sales orders, allocation, and fulfillment. Add tests for construction rules, state transitions, stock changes, insufficient stock, missing records, and atomic failure behavior.

### 3. JSON persistence

Introduce persistence interfaces and a Jackson-backed local-file adapter. Verify complete save/load round trips as well as malformed input, missing files, inaccessible paths, and failed writes.

### 4. CLI demonstration

Add a thin command-line adapter that exercises the full create-to-fulfill workflow. Provide an acceptance-level test proving that the components work together without moving domain decisions into the CLI.

### 5. Profiling laboratory

After the correct, tested core is complete, add one configurable, deterministic ERP scenario that
uses the real domain, application, and adapter paths. Its standard run must exercise the complete
workflow with all three intentional performance problems active at the same time:

- **CPU hotspot:** real order or inventory processing performs an unnecessary calculation far too
  often.
- **Simulated latency:** a core-owned port and deterministic local adapter introduce controlled
  delays so elapsed time and blocking behavior can be inspected without network access.
- **Allocation pressure:** a real adapter path creates avoidable temporary objects so allocation
  rate and garbage-collection effects are visible.

The intentional inefficiencies must be embedded in genuine application, domain, or adapter paths,
not isolated in a profiling-only namespace or synthetic substitute for the ERP. They must preserve
the architecture's inward dependency direction: the core may own a port, but it must not depend on
the CLI, Jackson, filesystem details, or adapter implementations.

The scenario must use bounded configuration, fixed inputs or a fixed random seed, a checked-in
default configuration file, and a simple launcher. It must print a stable business-result checksum
or summary that prevents work from being optimized away and confirms equivalent results after each
optimization. It must use no network and must be excluded from ordinary tests so `mvn verify`
remains fast and deterministic.

### 6. Profiling guide and optimization

Document how to warm up and run the integrated scenario, capture a baseline, and navigate a profiler
without being told where the overlapping problems are located. Teach the learner to distinguish CPU
time, elapsed and blocked time, allocation rate, and garbage-collection activity before optimizing
the CPU, latency, and allocation problems one at a time. Repeat the same measurement after every
focused change. Business tests and the scenario's stable result checks must continue to pass after
each optimization.

## Completion Criteria

The initial ERP project is complete when:

- the CLI can demonstrate a complete create-to-fulfill order workflow;
- application state can be saved as readable JSON and restored in a later run;
- the core can be used independently of both the CLI and Jackson adapter;
- domain rules, order transitions, inventory effects, persistence round trips, persistence failures, and the end-to-end workflow are covered by automated tests;
- `mvn spotless:apply` completes successfully;
- `mvn verify` compiles the application, passes the full test suite, and completes SpotBugs analysis; and
- project documentation explains how to build, test, run, and inspect the demonstration.

The later profiling work is complete when the integrated scenario is repeatable, exposes all three
performance problems to JVM profiling tools in one standard run, and is accompanied by comparable
before-and-after instructions for each focused optimization. Its observable business results and
stable checksum or summary must remain equivalent throughout.

## Non-Goals

The initial project will not include:

- a web or graphical user interface;
- Spring, an HTTP API, or remote services;
- authentication, authorization, or multi-user access;
- a relational database or distributed persistence;
- concurrent order processing or distributed transactions;
- production accounting, taxation, billing, payments, or regulatory reporting;
- a comprehensive purchasing, supplier, warehouse, or manufacturing system; or
- the feature breadth, scalability, availability, or security guarantees of an enterprise ERP product.

These boundaries keep the application small enough to understand as a whole. Features may be added later only when they support a specific Java learning objective.

## Documentation Boundary

This document defines the project's direction, constraints, and acceptance criteria. Detailed package designs, lesson sequencing, task breakdowns, and implementation order beyond the milestones belong in a future roadmap. The vision should remain stable enough to guide that roadmap without prescribing every class or method in advance.
