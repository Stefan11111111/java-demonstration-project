# Agent Instructions

## Mission

Build the learning-oriented Java 25 ERP demonstration described in `VISION.md`. Treat that document as the source of truth for product scope, architecture, milestones, non-goals, and completion criteria. If a proposed change conflicts with the vision, preserve the vision and call out the conflict.

The primary audience is an experienced C++ developer learning idiomatic Java. Favor clear, explicit Java designs and useful teaching value over framework magic, production-scale complexity, or mechanical translations of C++ patterns.

## Required Skills

- Use the `java-instructions` skill for every task that creates, changes, reviews, or plans Java code, tests, Maven configuration, package structure, APIs, persistence, CLI integration, static analysis, or JVM performance work.
- Use the `clean-code-refactoring` skill for every refactoring, cleanup, simplification, duplication reduction, structural redesign, or review for maintainability and cognitive complexity.
- When both apply, use `java-instructions` first to establish the Java project contract, then `clean-code-refactoring` to make behavior-preserving improvements safely.
- Read each applicable skill's complete `SKILL.md` before acting and follow its workflow in addition to these repository instructions.

## Project Contract

- Use Java 25 and Maven. Do not change the language baseline or upgrade dependencies and plugins unless the task explicitly requires it.
- Use JUnit 5, Spotless, SpotBugs, and Jackson as specified in `VISION.md`.
- Keep the application framework-independent. Spring, web APIs, remote services, relational databases, authentication, and multi-user or distributed behavior are out of scope.
- Prefer standard-library facilities and existing dependencies. Add a dependency only for a concrete project goal.
- Keep work aligned with the current delivery milestone. Do not build speculative features from later milestones.

## Architecture and Domain Rules

- Keep the domain and application core independent of CLI, JSON, Jackson, filesystem details, and other adapters.
- Put persistence behind interfaces owned by the application core. Confine Jackson models, configuration, and exceptions to the JSON persistence adapter.
- Keep the CLI thin: parse input, invoke application operations, and render output. Business rules belong in the core.
- Model domain concepts explicitly with suitable classes, records, enums, interfaces, and collections. Avoid primitive obsession and loosely related strings.
- Prefer composition, explicit constructor dependencies, narrow interfaces, immutable values, contained mutable state, and unambiguous null behavior.
- Enforce all invariants and failure behavior in `VISION.md`, especially positive quantities, known product/customer references, explicit order transitions, atomic stock allocation, and actionable persistence failures.
- Do not expose mutable internal collections or allow an operation to leave partially changed state after failure.

## Teaching and Documentation

- Write idiomatic Java rather than C++ expressed in Java syntax.
- When documentation or explanatory comments are useful, focus on Java concepts that materially differ from C++: reference semantics, garbage collection and ownership, records and value semantics, exceptions, collections and generics, Maven conventions, and JVM tooling.
- Prefer self-explanatory code. Comments should explain intent, invariants, or non-obvious Java-specific tradeoffs, not restate syntax.
- Keep examples and persisted JSON easy for a learner to inspect. Document build, test, run, and profiling commands as they are introduced.

## Implementation Workflow

1. Read `VISION.md`, applicable instructions, build files, tool configuration, tests, and nearby code before changing anything.
2. Identify the smallest coherent change that advances the requested milestone.
3. Add or update focused tests with the behavior. For behavior-preserving refactors, ensure characterization coverage exists and passes before restructuring.
4. Implement with simple control flow and explicit boundaries. Apply KISS and use DRY only for genuinely shared domain behavior; use SOLID as a design lens rather than a checklist.
5. Verify the focused behavior before expanding the change. Keep unrelated cleanup out of the task.
6. Update learner-facing documentation when commands, behavior, architecture, or profiling procedures change.

## Roadmap and Progress Tracking

- Read `ROADMAP.md` before starting a task and again before reporting completion.
- Work within the earliest delivery milestone whose exit checkbox is unfinished. Select
  the smallest coherent unchecked task whose prerequisites are complete; do not begin a
  later milestone early or combine unrelated roadmap tasks.
- Treat checked tasks as established context. Inspect affected behavior when necessary,
  but do not redo completed work without evidence that it is incomplete or incorrect.
- Mark a task `[x]` only after its implementation, focused acceptance criteria, tests,
  documentation, and required verification have completed successfully. A partially
  completed or blocked task remains unchecked, and the handoff must identify the exact
  remaining work or failure.
- Mark a milestone exit `[x]` only after every task in that milestone is checked, its
  required documentation is current, `mvn spotless:apply` and `mvn verify` pass, and the
  branch changelog records the completed work.
- If `ROADMAP.md` conflicts with `VISION.md`, preserve `VISION.md`, call out the conflict,
  and correct the roadmap rather than implementing the conflict.

## Branch Changelog

Whenever roadmap work is completed, create or update
`doc/changelog/<sanitized-branch-name>.md`.

1. Resolve the current branch with `git branch --show-current`. If it returns no name,
   use `detached-head`.
2. Form the filename by replacing `/`, whitespace, and every character other than
   ASCII letters, digits, `.`, `_`, or `-` with `-`. Collapse repeated `-` characters
   and use `detached-head` if sanitizing produces an empty name.
3. Put a concise Conventional Commit-style suggested merge message on the first line,
   with no heading or blank line before it (for example, `feat: implement ERP core`).
4. After a blank line, add very short bullets describing the roadmap work completed on
   the branch.
5. Keep one cumulative file per branch. Preserve earlier bullets when later tasks are
   completed, avoid duplicate bullets, and revise the first line when needed so it
   accurately summarizes the branch as a whole.

### Changelog Mermaid Diagrams

When roadmap work adds or structurally changes classes, records, interfaces, enums, or
other modeled types, include Mermaid class diagrams in the branch changelog:

- Depict every type introduced by the change and its relevant relationships.
- Use these exact colors consistently: new type borders use `#006100`, existing type
  borders use `#1F4E79`, and new relationship arrows use `#00B050`. Preserve the
  renderer's default class fill and text colors.
- Apply border colors with direct Mermaid `style TypeName stroke:...` directives for
  every depicted type. Do not set `fill` or `color`, and do not rely only on `classDef`
  and `cssClass`, because support for class styling differs between Mermaid renderers.
  Include a short color key before each diagram.
- Show an existing type that interacts with a new type only to the first relationship
  level. Do not recursively expand the existing type's other relationships.
- If groups of new types do not interact directly, use one Mermaid diagram for each
  separate connected cluster instead of combining unrelated clusters in one graph.
- Also add or update a diagram when an existing type changes structurally, such as when
  it gains a field whose type is another existing type. Keep the existing types blue,
  and depict only the relationships introduced by the change. Color all arrows in that
  focused diagram green by placing
  `%%{init: {"themeVariables": {"lineColor": "#00B050"}}}%%` immediately before
  `classDiagram`. Do not use `linkStyle` in class diagrams: VS Code's Mermaid parser
  may render it as a class instead of styling the relationship.
- Keep diagrams focused on the branch's changes rather than attempting to document the
  complete repository class graph.

Use this exact VS Code-compatible structure for every changelog class diagram, replacing
the placeholder names and relationships while preserving the initialization and style
syntax:

````markdown
Diagram color key: green borders (`#006100`) identify types introduced by this change;
blue borders (`#1F4E79`) identify pre-existing first-level context. Class fills and text
use the renderer default. Green arrows (`#00B050`) identify relationships introduced by
this change.

```mermaid
%%{init: {"themeVariables": {"lineColor": "#00B050"}}}%%
classDiagram
  direction LR

  class NewType
  class ExistingType

  style NewType stroke:#006100
  style ExistingType stroke:#1F4E79

  NewType --> ExistingType : new relationship
```
````

Before completing a changelog update, confirm that each diagram follows all of these
renderer-compatibility rules:

- The `init` directive is the first line inside the Mermaid block and is immediately
  followed by `classDiagram`.
- Every depicted type has exactly one direct `style` directive containing only its
  appropriate `stroke` color.
- No type style sets `fill` or `color`.
- The diagram contains only relationships introduced by the current change, allowing
  the diagram-wide green `lineColor` to color every arrow correctly.
- The diagram contains no `linkStyle`, `classDef`, or `cssClass` directives.
- Disconnected clusters use separate complete Mermaid blocks, each repeating the color
  key, `init` directive, and styles.

Updating the changelog is part of completing a roadmap task. It does not replace the
final report of verification commands and failures.

Tests must be deterministic, independent of order, and free of external network dependencies. Test public behavior and meaningful boundaries rather than private implementation details. Use unit tests for domain rules and application services, integration tests for JSON persistence, and an acceptance-level test for the complete CLI workflow.

## Profiling Work

- Add profiling workloads only after the correct, tested core is complete and only in the profiling milestones.
- Keep workloads repeatable, independently selectable, excluded from ordinary tests, and based on fixed inputs or a fixed random seed.
- Preserve and print a checksum or summary so optimized and baseline runs can be compared.
- Treat performance as observable behavior: measure a baseline before optimization and compare afterward. Do not add an optimization based only on intuition.
- Keep `mvn verify` fast and deterministic; profiling workloads must never run as part of the normal quality gate.

## Required Verification

Before finishing any implementation or refactoring task, run from the repository root:

1. `mvn spotless:apply`
2. `mvn verify`

`mvn verify` is the authoritative quality gate and must compile production and test code, run the full JUnit suite, check formatting, and run configured SpotBugs analysis. Run focused tests earlier when useful, but they do not replace the full gate.

Report exactly what was run and any remaining failures, distinguishing failures introduced by the task from pre-existing or environment-dependent failures. Do not claim completion when required verification was skipped without explaining why.

For multiple requested refactorings, keep each refactoring independently buildable and verifiable and create one focused commit per refactoring when commits are requested or authorized. Never mix unrelated cleanup into those commits.
