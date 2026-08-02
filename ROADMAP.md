# ERP Demonstration Delivery Roadmap

## How to Use This Roadmap

`VISION.md` is the source of truth for product scope, architecture, non-goals, and
completion criteria. This roadmap turns its six delivery milestones into ordered,
executable tasks. If the two documents conflict, preserve `VISION.md` and correct
this roadmap.

Before starting work, inspect the repository, read `VISION.md` and `AGENTS.md`, and
identify the earliest unfinished task in the current milestone. Work on the smallest
coherent unchecked task whose prerequisites are complete. Checked tasks are context:
verify assumptions that affect the current work, but do not reimplement them. Do not
start a later milestone while the current milestone exit task is unchecked.

A task may be changed from `[ ]` to `[x]` only when its implementation, focused tests,
acceptance criteria, and documentation are complete. Run the focused checks stated by
the task, then run the repository quality gate required by `AGENTS.md`. If work is
partial or blocked, leave the task unchecked and report the exact remaining work or
failure. After completing roadmap work, update the current branch's cumulative file in
`doc/changelog/` as specified in `AGENTS.md`.

Each task is an AI prompt: implement only the stated outcome and boundaries, preserve
all earlier verified behavior, and stop before beginning the next checkbox.

## Milestone 1: Project Foundation

- [x] **1.1 Create the Maven and Java 25 foundation.** Add the minimal Maven project,
  compiler configuration, and conventional source/test directories with a stable root
  package for the ERP demonstration. Keep the application framework-independent and
  add no production feature yet. Acceptance: Maven compiles an empty production source
  set and the configured release is Java 25.
- [x] **1.2 Establish architectural package boundaries.** Create only the minimal
  package markers or representative types needed to communicate separate domain,
  application, CLI, and JSON-persistence adapter areas. Document the dependency rule:
  adapters may depend inward, while the core knows neither CLI nor Jackson. Acceptance:
  the package layout and documentation agree, with no adapter dependency in the core.
- [x] **1.3 Configure the automated quality gate.** Configure JUnit 5, Spotless, and
  SpotBugs in Maven so `mvn verify` compiles production and tests, runs JUnit, checks
  formatting, and performs static analysis. Add the smallest passing test that proves
  JUnit discovery. Acceptance: a formatting violation or failing test would fail the
  lifecycle, and the clean project passes `mvn verify`.
- [x] **1.4 Add foundation documentation.** Explain prerequisites and the exact build,
  format, test, and verify commands for a C++ developer new to Maven. Explain the
  standard Maven layout and generated-output location without adding later-milestone
  behavior. Acceptance: a learner can clone the repository and run the quality gate
  from the documented instructions.
- [x] **Milestone 1 exit.** Confirm every Milestone 1 task and its documentation is
  complete, then run `mvn spotless:apply` and `mvn verify` successfully. Record the
  completed work in the branch changelog before checking this item.

## Milestone 2: ERP Core

- [x] **2.1 Model identifiers and validated values.** Introduce explicit immutable
  product, customer, and order identifiers plus the smallest required text and positive
  whole-quantity values. Reject null, blank, zero, and negative inputs deliberately.
  Add focused value-semantics and validation tests. Keep JSON and CLI concerns out.
  Acceptance: invalid construction fails predictably and equal values compare by value.
- [x] **2.2 Implement product and customer master data.** Add core-owned product and
  customer models and application operations for creation and lookup. Define duplicate
  and missing-record behavior explicitly, return no mutable internal collections, and
  test successful creation, duplicates, lookup, and absence. Do not add persistence.
- [x] **2.3 Implement inventory behavior.** Model stock by known product and add receipt
  and inspection operations. Enforce positive receipts and reject unknown products.
  Encapsulate mutable quantities and test stock changes, missing products, and defensive
  boundaries. Do not implement order allocation in this task.
- [x] **2.4 Implement sales-order creation.** Model non-empty order lines and a sales
  order belonging to a known customer, containing only known products and positive
  quantities. Define the initial order state and reject duplicate order identifiers.
  Test every construction invariant and missing reference without allocating stock.
- [x] **2.5 Implement explicit order transitions.** Add the new, allocated, and fulfilled
  states and make invalid or repeated transitions fail with distinguishable domain
  behavior. Keep transition methods responsible for preserving order invariants. Test
  every allowed and rejected transition without introducing adapter concerns.
- [x] **2.6 Allocate stock atomically.** Add the application operation that validates the
  complete order before changing inventory or order state. On insufficient stock or any
  invalid line, leave all inventory and order state unchanged. Test successful
  multi-line allocation, exact stock, shortages, repeated allocation, and atomic failure.
- [x] **2.7 Fulfill allocated orders.** Add the application operation that fulfills only
  allocated orders and exposes the resulting inventory/order state. Test success plus
  fulfillment of new, fulfilled, and missing orders. Ensure allocation, not fulfillment,
  owns the defined stock deduction and document that choice.
- [x] **2.8 Demonstrate core orchestration.** Provide a narrow application-facing API
  that composes catalogs, inventory, and orders through explicit constructor
  dependencies. Add an integration-style core test for create master data, receive
  stock, create order, allocate, and fulfill without CLI, filesystem, or Jackson.
- [x] **Milestone 2 exit.** Confirm all core invariants, missing-data cases, transitions,
  inventory effects, and atomic failures are covered and documented. Run
  `mvn spotless:apply` and `mvn verify` successfully, update the branch changelog, then
  check this item.

## Milestone 3: JSON Persistence

- [x] **3.1 Define core-owned persistence contracts.** Add application-core interfaces
  and a complete state representation sufficient to save and restore products,
  customers, inventory, orders, lines, and states. Specify load/save failure behavior
  without importing Jackson, filesystem, or adapter exceptions into the core. Test core
  snapshot/restore semantics, including defensive collection boundaries.
- [x] **3.2 Implement the Jackson JSON adapter.** Add the existing planned Jackson
  dependency and adapter-local JSON models, mapping, object configuration, and exception
  translation. Keep JSON annotations and Jackson types out of the domain/application
  API. Produce stable, indented, learner-readable JSON. Test representative mapping.
- [x] **3.3 Verify complete save/load round trips.** Add filesystem integration tests
  using isolated temporary directories. Persist a non-trivial allocated or fulfilled
  state, load it into a fresh core, and assert all identities, quantities, lines, and
  order states are preserved. Include an inspectable example only if documentation uses
  it and can keep it synchronized.
- [x] **3.4 Handle persistence failures safely.** Test malformed JSON, missing files,
  inaccessible/read-failing paths, and failed writes with actionable persistence errors
  that retain their causes. Use an atomic write strategy appropriate for local files so
  a failed save does not silently replace valid persisted state. Confirm failed loading
  does not partially mutate the active core.
- [x] **3.5 Document persistence.** Explain the adapter boundary, file location/format,
  save/load behavior, and expected recovery actions for failures. Highlight how the
  Java exception and resource-management approach differs materially from C++ where
  useful.
- [x] **Milestone 3 exit.** Confirm the core remains usable without Jackson and all
  round-trip and failure scenarios pass. Run `mvn spotless:apply` and `mvn verify`,
  update the branch changelog, then check this item.

## Milestone 4: CLI Demonstration

- [x] **4.1 Define CLI commands and composition.** Add a thin command-line adapter and
  composition root that parse input, construct dependencies, invoke application
  operations, render results, and map known failures to actionable messages and stable
  non-zero exits. Keep validation and business transitions in the core. Document the
  command syntax before adding the full workflow.
- [x] **4.2 Expose the complete local workflow.** Provide commands or a documented demo
  mode to create products and customers, receive stock, create and inspect an order,
  allocate, fulfill, save, and load state. Ensure output makes identifiers, order state,
  and inventory changes visible. Do not add interactive framework, web, or remote APIs.
- [x] **4.3 Add CLI acceptance coverage.** Test the complete create-to-fulfill and
  save/reload workflow through the public CLI boundary with deterministic arguments,
  temporary files, captured output, and exit status. Add focused tests for malformed
  input and representative domain/persistence failures. No test may use the network or
  depend on invocation order.
- [x] **4.4 Complete learner run documentation.** Document packaging and exact launch
  commands, a copyable end-to-end example, expected output/state changes, and how to
  inspect the JSON. Keep the CLI explanation focused on adapter responsibilities and
  Maven/JVM conventions.
- [x] **Milestone 4 exit.** Confirm the initial ERP completion criteria in `VISION.md`
  are met and the core still runs independently of CLI and Jackson. Run
  `mvn spotless:apply` and `mvn verify`, update the branch changelog, then check this
  item.

## Milestone 5: Profiling Laboratory

- [ ] **5.1 Add the standard ERP scenario.** Create one independently launched scenario
  that composes the real domain, application, and adapters to create deterministic
  master data, receive stock, process and fulfill orders, then save and restore state.
  Keep orchestration outside the core and define a stable business-result checksum or
  summary shared by baseline and optimized runs.
- [ ] **5.2 Add bounded configuration and a launcher.** Provide a checked-in default
  configuration with fixed inputs or a fixed random seed and explicit upper bounds for
  scale and delay. Add one simple startup script that builds and launches the standard
  scenario. Keep generated state under `target/`, use no network, and never run the
  scenario as part of `mvn verify`.
- [ ] **5.3 Embed the CPU hotspot in real processing.** Add an intentional, documented
  excessive calculation to the real inventory or order-processing path exercised by
  the scenario. Ensure the calculation affects observable control flow or the stable
  summary so the JVM cannot discard it. Keep ordinary business behavior and invariants
  correct.
- [ ] **5.4 Embed simulated latency behind a core-owned port.** Add a narrow core-owned
  external-service contract used by real application processing and a deterministic
  local adapter with controlled configurable delay. Preserve interruption and failure
  behavior, perform no network access, and make blocking visible in the standard run.
- [ ] **5.5 Embed allocation pressure in a real adapter.** Add intentional, documented
  avoidable temporary objects to an adapter path exercised by the scenario. Make the
  resulting allocation and garbage-collection pressure meaningful at configured scale
  without coupling the core to adapter details.
- [ ] **5.6 Add correctness coverage and operation documentation.** Test the integrated
  scenario with tiny fixed inputs, zero delay, temporary files, and assertions on its
  business results and checksum without timing or allocation-count assertions. Document
  the configuration, exact launch command, expected summary, and the fact that all
  three problems are intentional teaching fixtures active in the standard run.
- [ ] **Milestone 5 exit.** Run the standard scenario twice with the checked-in
  configuration and confirm identical business results and checksum, all three signals
  are present, and the scenario is excluded from ordinary tests. Run
  `mvn spotless:apply` and `mvn verify`, update the branch changelog, then check this
  item.

## Milestone 6: Profiling Guide and Optimization

- [ ] **6.1 Document profiler navigation and capture an integrated baseline.** Add a
  learner-oriented guide covering JVM warm-up, repeatable configuration, profiler
  attachment, and evidence recording. Begin with all intentional problems active and
  teach navigation from overview data to hot methods, blocked threads, allocation call
  trees, and garbage-collection activity without revealing their locations first.
  Record one reproducible baseline and its business checksum.
- [ ] **6.2 Diagnose and optimize the CPU hotspot.** Locate the excessive calculation
  from profiler evidence, record the relevant CPU measurement, and apply one focused
  optimization. Repeat the same integrated scenario and preserve its checksum and all
  business tests; avoid unrelated cleanup or speculative tuning.
- [ ] **6.3 Diagnose and optimize simulated latency.** Use elapsed-time, blocking, and
  thread evidence to locate the delayed boundary, then make one focused improvement and
  repeat the same integrated measurement. Preserve deterministic results,
  cancellation/interruption behavior, and the ordinary quality-gate runtime.
- [ ] **6.4 Diagnose and optimize allocation pressure.** Use allocation and GC evidence
  to locate the unnecessary temporary objects, remove that pressure with one focused
  change, and repeat the same integrated measurement. Preserve the checksum and favor
  clear idiomatic Java unless the evidence justifies additional complexity.
- [ ] **6.5 Audit and compare the complete learning journey.** Present comparable
  baseline and after-each-change evidence, explain how overlapping CPU, blocking,
  allocation, and GC signals were distinguished, and review all learner documentation
  in order. Remove contradictions and unexplained prerequisites while preserving useful
  Java/C++ comparisons.
- [ ] **Milestone 6 exit.** Confirm the standard scenario remains repeatable after all
  three focused optimizations, its observable business results and checksum are
  unchanged, and the documented before/after evidence is comparable. Run
  `mvn spotless:apply` and `mvn verify`, update the branch changelog, and confirm all
  completion criteria and non-goals in `VISION.md` before checking this final item.
