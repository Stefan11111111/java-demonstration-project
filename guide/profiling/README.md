# Profiling the Integrated ERP Scenario

This guide teaches how to find performance inefficiencies in the integrated ERP scenario. It does
not identify the inefficient methods in advance, prescribe code changes, or optimize the project.
All three intentional profiling fixtures remain active while you learn to separate CPU work,
elapsed waiting time, allocation pressure, and garbage-collection activity.

## Choose the profiler

Use Java Flight Recorder (JFR) to capture events and JDK Mission Control (JMC) to analyze the
recording. JFR is part of JDK 25 and records CPU samples, thread-state events, allocations, heap
statistics, and garbage collection in the same timeline. JMC is the graphical viewer used to move
from that timeline to call trees and individual events.

The tools have distinct roles:

- **JFR** records JVM and application events into a `.jfr` file.
- **JMC** opens that file and presents timelines, tables, call trees, and automated observations.
- **`jcmd`** controls a recording in an already-running JVM when attaching is preferable.
- **`jfr`** prints command-line metadata and summaries from a completed recording.

Install a current JDK Mission Control release suitable for your operating system. JMC does not need
to be added as a Maven dependency. Confirm that the JDK tools are available:

```shell
java -version
jfr --version
jcmd -l
```

Use JFR's `profile` settings for this short, bounded laboratory. They collect more profiling detail
than the low-overhead `default` settings intended for long-running continuous recordings. Avoid
starting with several profilers at once: different sampling strategies and launch procedures make
the first comparison harder to interpret.

Official references:

- [JDK Mission Control](https://docs.oracle.com/en/java/java-components/jdk-mission-control/)
- [Using Java Flight Recorder](https://docs.oracle.com/en/java/java-components/jdk-mission-control/9/user-guide/using-jdk-flight-recorder.html)
- [The `jcmd` command](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jcmd.html)

## Understand the experiment

Run every command from the repository root. The checked-in
`config/profiling.properties` fixes the workload at:

```text
productCount=32
customerCount=8
orderCount=3000
orderQuantity=1
delayMillis=1
```

The expected business result is:

```text
ProfilingSummary[products=32, customers=8, orders=3000, fulfilledOrders=3000, remainingStock=328, externalChecks=3000, checksum=afb9946a573bcb819238307bfc4ad9cee8ee83d4fe4437575f4cc06d36ba36ee]
```

The summary proves that the scenario completed the intended business work. The checksum makes
baseline and later learner-authored runs comparable; it is not a performance measurement.

Before profiling, build and run the scenario twice:

```shell
mvn -q -DskipTests package
./run-profiling.sh
./run-profiling.sh
```

Both runs must print exactly the same summary. These preliminary runs populate operating-system
and Maven caches and expose obvious environmental failures. They do not warm the JVM used by the
recording because each launch creates a new JVM. Class loading and just-in-time compilation will
therefore still occur near the start of every recorded process.

For comparable results:

- use the same JDK, configuration file, launch command, and JFR settings;
- avoid unrelated CPU-, memory-, or disk-intensive activity;
- retain every recording instead of overwriting the baseline;
- analyze the same logical part of the timeline each time; and
- compare several runs rather than treating one wall-clock observation as proof.

## Capture the integrated baseline

Create a location for recordings:

```shell
mkdir -p target/profiling/recordings
```

The existing launcher executes the scenario inside Maven. Start JFR in that Maven JVM with:

```shell
MAVEN_OPTS='-XX:StartFlightRecording=filename=target/profiling/recordings/baseline.jfr,settings=profile,dumponexit=true' \
  mvn -q exec:java \
  -Dexec.mainClass=com.example.erp.profiling.ProfilingMain \
  -Dexec.args=config/profiling.properties
```

This deliberately captures some Maven startup and shutdown activity. Keep it in the recording, then
use the timeline and package filters in JMC to isolate the ERP work. Changing to a different launch
method for a later run would make the recordings less directly comparable.

Confirm that the recording exists and contains relevant event categories:

```shell
jfr summary target/profiling/recordings/baseline.jfr
```

Look for execution samples, thread sleep or park events, allocations inside and outside thread-local
allocation buffers (TLABs), heap summaries, garbage collections, class loading, and compilations.
The exact counts depend on the machine and JVM run; do not treat them as universal expected values.

### Optional attachment with `jcmd`

Startup recording is simplest for the short standard workload. If you use a longer bounded
configuration for navigation practice, start the scenario in one terminal and list Java processes
in another:

```shell
jcmd -l
```

After identifying the JVM running Maven and `ProfilingMain`, start a recording with its numeric
process identifier:

```shell
jcmd <pid> JFR.start \
  name=erp-baseline \
  settings=profile \
  filename=target/profiling/recordings/baseline-attached.jfr \
  dumponexit=true
```

Attachment can miss early work, so do not compare an attached partial recording directly with a
startup recording. Record the capture method and selected interval with every result.

## Record the evidence context

Before drawing conclusions, complete this template:

```text
Recording file:
Date and time:
Git revision:
Operating system and CPU:
JDK version:
JMC version:
Configuration file and contents:
Launch and recording command:
Capture method: startup / attached
Analyzed start and end time:
Wall-clock duration:
Process CPU load or CPU time:
Top project-owned CPU method and sample share:
Main application thread state distribution:
Relevant wait-event type, count, and total duration:
Estimated allocation and dominant allocated class:
Top project-owned allocation call path:
GC count, total pause time, and longest pause:
Complete ProfilingSummary:
Checksum:
Notes about other machine activity:
```

Absolute measurements vary with hardware, operating system, JDK build, and background load. A
reproducible baseline is a recording plus its context and checksum, not a number copied from another
machine.

## Open and navigate the recording

In JMC:

1. Choose **File > Open File** and open `target/profiling/recordings/baseline.jfr`.
2. Start at **Automated Analysis Results** to learn which areas JMC considers noteworthy.
3. Treat automated findings as leads, not conclusions.
4. Open the **Java Application** pages and locate the overview timeline.
5. Select the interval containing scenario processing rather than Maven startup or shutdown.
6. Keep that interval selected while moving among methods, threads, memory, and garbage collection.

JMC page labels can differ slightly between releases. Look for pages with names such as **Method
Profiling**, **Threads**, **Latencies**, **Memory**, **TLAB Allocations**, and **Garbage Collections**.

Useful package filters are:

```text
com.example.erp
com.example.erp.application
com.example.erp.adapter
com.example.erp.profiling
```

Filter Maven infrastructure only after locating the application interval. Do not automatically hide
JDK and library frames: calls into sleeping, string processing, file handling, or JSON serialization
often explain what a project-owned method is doing.

## Classify the performance signals

Ask which resource accounts for the observed time before reading the fixture comments or searching
the source for words such as `profiling` or `intentional`.

| Signal | Question | Primary JMC evidence |
| --- | --- | --- |
| CPU | Where was the JVM actively executing instructions? | Method samples and CPU load |
| Elapsed time | Which activity explains wall-clock duration? | Timeline and thread states |
| Waiting | Where was a thread sleeping, parked, or blocked? | Latency events and stacks |
| Allocation | Which call paths created temporary memory? | TLAB allocations and call trees |
| GC | How did allocation affect collection frequency and pauses? | Heap graph and GC events |

CPU time is not elapsed time. A thread may spend several seconds in timed waiting while consuming
almost no CPU. Conversely, allocation can create CPU work both in the allocating methods and in the
garbage collector.

## Find a CPU inefficiency

Open **Method Profiling** for the selected application interval:

1. Filter to `com.example.erp` or expand the call tree until project-owned frames appear.
2. Sort by execution samples or total sample percentage.
3. Inspect both **self** and **total** contribution. High self contribution points to work performed
   in the method itself; high total with low self contribution points to expensive callees.
4. Expand the widest application frames and follow their callers back toward order processing.
5. If a flame graph is available, use box width as sampled frequency, not exact invocation time.
6. Confirm a candidate in both the flame graph and call tree.
7. Only then inspect the corresponding source and determine whether the work per business operation
   is necessary.

A frequently sampled method is not automatically inefficient. Creating and fulfilling 3,000 orders
requires real work. Seek repeated calculations, searches, conversions, copies, or hashing whose
frequency is disproportionate to the business result.

A defensible CPU diagnosis states:

```text
During the selected interval, <method> represented approximately <measurement> of project-owned
execution samples. Its call path shows that <operation> reaches it repeatedly. Source inspection
then established that <unnecessary repeated work> occurs although less work could preserve the same
observable result.
```

Do not propose a change until the recording, call path, and source agree.

## Find elapsed-time or blocking inefficiency

Open **Threads**, **Latencies**, or the latency events in **Event Browser**:

1. Select the thread performing the scenario.
2. Inspect its distribution among runnable, blocked, waiting, and timed-waiting states.
3. Find repeated sleep, park, wait, monitor, or I/O events.
4. Sort by total duration and event count.
5. Expand event stack traces until the first `com.example.erp` frame appears.
6. Compare aggregate event duration with wall-clock duration.
7. Compare event count with stable business counts such as `externalChecks=3000`.

Use thread-state terminology precisely:

- **RUNNABLE** means eligible to execute or executing; investigate CPU samples.
- **BLOCKED** means waiting to enter a Java monitor; investigate lock contention.
- **WAITING** or **TIMED_WAITING** commonly indicates parking, sleeping, or a condition wait.
- **I/O events** identify filesystem or other operating-system waits.
- **GC pauses** stop application threads for JVM memory management and are not application locks.

Do not describe timed sleeping as lock contention. A defensible latency diagnosis states:

```text
The application thread spent approximately <duration> across <count> <event-type> events. Their
stack traces consistently reach <project-owned boundary>. CPU samples remain low during those
intervals, so waiting rather than active calculation explains that part of elapsed time.
```

## Find allocation pressure

Open **Memory > TLAB Allocations**, or the equivalent allocation page. JMC commonly offers views
such as **By Class**, **By Thread**, **By Top Methods**, and **Allocation Profile**.

1. Select the interval that includes state mapping and persistence.
2. Sort **By Class** by estimated allocation size.
3. Note dominant types such as `byte[]`, `char[]`, `String`, collection storage, or JSON buffers.
4. Switch to **By Top Methods** and locate the first project-owned method.
5. Use **Allocation Profile** to follow the complete stack from the scenario into the adapter.
6. Determine from source whether the objects are required persisted structures or short-lived
   intermediate transformations.
7. Correlate an allocation burst with heap growth and nearby GC events.

JFR allocation events may be sampled or extrapolated. Treat their sizes as directional evidence,
not an exact census. Many strings or arrays do not by themselves prove a defect; serializers
legitimately allocate output buffers. The useful evidence is a project-owned call path that creates
more temporary objects than the required output explains.

A defensible allocation diagnosis states:

```text
Allocation profiling attributes approximately <measurement> to <object type or call path>. The
stack reaches <project-owned method> during <scenario phase>. Source inspection shows that the
objects are temporary intermediates rather than values required in persisted state.
```

## Interpret garbage collection

Open **Garbage Collections** and the heap graph. Look for this repeating pattern:

```text
heap grows -> collection occurs -> heap occupancy drops -> allocation resumes
```

Record collection count, total pause time, longest pause, heap occupancy before and after
collection, and the allocation rate. Check whether collections cluster around the same interval and
call path identified in allocation profiling.

Short-lived temporary objects normally cause allocation pressure and young collections. They are
not automatically a memory leak:

- stable post-GC occupancy suggests temporary objects are being reclaimed;
- continually rising post-GC occupancy suggests retention that needs separate investigation; and
- a high allocation estimate with negligible time or GC impact may not justify additional code
  complexity.

Do not enable expensive path-to-GC-root collection for this exercise unless the recording first
provides evidence of unintended retention.

## Separate overlapping causes

Use the following decision sequence:

```text
Long elapsed time
  |-- thread is RUNNABLE and method samples are concentrated -> investigate CPU
  |-- thread is sleeping, parked, waiting, or blocked        -> investigate latency
  |-- allocation rate is high and GC is frequent             -> inspect allocation stacks
  `-- GC pauses dominate the interval                        -> find the allocations driving GC
```

The signals can overlap. An allocation-heavy method can also consume CPU, and garbage collection is
a consequence of allocation rather than an independent business operation. A waiting method can
dominate elapsed duration while being nearly absent from execution samples. Use the measurement
that matches the question:

- execution samples for CPU work;
- event duration and thread state for waiting;
- estimated allocated size and allocation stacks for allocation pressure; and
- collection count, heap change, and pause duration for GC consequences.

## Avoid common profiling mistakes

- Do not optimize the first method in an unfiltered Maven-inclusive list.
- Do not equate a wide flame-graph frame with an exact duration or invocation count.
- Do not compare recordings made with different workloads or capture methods.
- Do not use one faster wall-clock run as proof of a code improvement.
- Do not call sleep or timed waiting lock contention.
- Do not infer a memory leak solely from high allocation.
- Do not assume library allocation is removable without finding the project-owned caller.
- Do not inspect the intentional-fixture comments before following profiler evidence if you want the
  intended discovery exercise.
- Do not sacrifice clear, idiomatic Java for a theoretical improvement without measured impact.

## Compare a learner-authored change

Changing the implementation is outside this guide and outside Milestone 6. If you later choose to
author a focused change, use this comparison procedure:

1. Preserve `baseline.jfr` and its completed evidence template.
2. State one profiler-supported hypothesis and one measurement expected to change.
3. Make one focused change yourself.
4. Run the required quality gate:

   ```shell
   mvn spotless:apply
   mvn verify
   ```

5. Run the standard scenario twice and confirm the complete summary and checksum are unchanged.
6. Capture a new recording using the same configuration, launch method, and JFR settings.
7. Select the same logical interval and compare the one intended signal.
8. Confirm that improvements are repeatable across several recordings.
9. Check for regressions in CPU, waiting, allocation, GC, clarity, and correctness.

Use names that preserve the measurement history:

```text
baseline.jfr
experiment-01.jfr
experiment-02.jfr
```

Convincing evidence consists of the original diagnosis, comparable before-and-after measurements,
an unchanged business result and checksum, passing tests and static analysis, and no material
regression in the other signals. This guide supplies the method for obtaining that evidence; it
does not supply or evaluate an optimization.
