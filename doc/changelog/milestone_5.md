feat: add the integrated ERP profiling laboratory

- Add a deterministic full-workflow scenario, bounded configuration, and launcher.
- Embed intentional CPU, blocking, and JSON-allocation profiling signals in real paths.
- Verify stable save/load results and document the standard workload and checksum.

Intentional inefficiencies included for the profiling exercises:

- **CPU hotspot:** `Inventory.requestedByProduct` invokes
  `Inventory.verifyLineRepeatedly` for every allocated order line. The latter repeats the same
  deterministic calculation 50,000 times. Find it in
  `src/main/java/com/example/erp/application/Inventory.java`.
- **Simulated latency:** `ErpService.fulfillOrder` invokes the core-owned `FulfillmentCheck` port
  before every fulfillment. The profiling scenario supplies `DelayingFulfillmentCheck`, whose
  `verify` method blocks for the configured duration using `Thread.sleep`. Find the port and call
  site in `src/main/java/com/example/erp/application/FulfillmentCheck.java` and
  `src/main/java/com/example/erp/application/ErpService.java`; find the delaying adapter in
  `src/main/java/com/example/erp/adapter/local/DelayingFulfillmentCheck.java`.
- **Allocation pressure:** `JsonStateMapper.allocationHeavyCopy` repeatedly converts each persisted
  identifier or name to a character array and back to a new string 64 times while mapping real ERP
  state for saving. Find it in
  `src/main/java/com/example/erp/adapter/json/JsonStateMapper.java`.

Diagram color key: green borders (`#006100`) identify types introduced by this change;
blue borders (`#1F4E79`) identify pre-existing first-level context. Class fills and text
use the renderer default. Green arrows (`#00B050`) identify relationships introduced by
this change.

```mermaid
%%{init: {"themeVariables": {"lineColor": "#00B050"}}}%%
classDiagram
  direction LR

  class ProfilingMain
  class ProfilingConfiguration
  class ErpProfilingScenario
  class ProfilingSummary
  class FulfillmentCheck
  class FulfillmentCheckException
  class DelayingFulfillmentCheck
  class ErpService
  class JacksonFileErpStateStore

  style ProfilingMain stroke:#006100
  style ProfilingConfiguration stroke:#006100
  style ErpProfilingScenario stroke:#006100
  style ProfilingSummary stroke:#006100
  style FulfillmentCheck stroke:#006100
  style FulfillmentCheckException stroke:#006100
  style DelayingFulfillmentCheck stroke:#006100
  style ErpService stroke:#1F4E79
  style JacksonFileErpStateStore stroke:#1F4E79

  ProfilingMain --> ProfilingConfiguration : loads
  ProfilingMain --> ErpProfilingScenario : launches
  ErpProfilingScenario --> ProfilingSummary : produces
  ErpProfilingScenario --> DelayingFulfillmentCheck : composes
  ErpProfilingScenario --> ErpService : runs workflow
  ErpProfilingScenario --> JacksonFileErpStateStore : saves and loads
  DelayingFulfillmentCheck ..|> FulfillmentCheck : implements
  DelayingFulfillmentCheck --> FulfillmentCheckException : reports interruption
  ErpService --> FulfillmentCheck : verifies fulfillment
```
