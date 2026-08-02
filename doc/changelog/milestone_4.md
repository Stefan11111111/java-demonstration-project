feat: add the complete ERP CLI demonstration

- Add a thin CLI with a full create-to-fulfill, save, and reload demo.
- Add persisted-state inspection and stable actionable failure exits.
- Cover the public CLI workflow and failure boundaries with acceptance tests.
- Document packaging, launch syntax, expected state changes, and JSON inspection.

Diagram color key: green borders (`#006100`) identify types introduced by this change;
blue borders (`#1F4E79`) identify pre-existing first-level context. Class fills and text
use the renderer default. Green arrows (`#00B050`) identify relationships introduced by
this change.

```mermaid
%%{init: {"themeVariables": {"lineColor": "#00B050"}}}%%
classDiagram
  direction LR

  class ErpMain
  class ErpCli
  class ErpService
  class JacksonFileErpStateStore

  style ErpMain stroke:#006100
  style ErpCli stroke:#006100
  style ErpService stroke:#1F4E79
  style JacksonFileErpStateStore stroke:#1F4E79

  ErpMain --> ErpCli : runs
  ErpCli --> ErpService : invokes
  ErpCli --> JacksonFileErpStateStore : composes
```
