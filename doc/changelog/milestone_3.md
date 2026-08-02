feat: add atomic JSON persistence

- Add immutable core snapshots and a replaceable persistence port.
- Add readable Jackson JSON mapping and atomic local-file replacement.
- Cover complete round trips and actionable read/write failures.
- Document persistence composition, recovery, and adapter boundaries.

Diagram color key: green borders (`#006100`) identify types introduced by this change;
blue borders (`#1F4E79`) identify pre-existing first-level context. Class fills and text
use the renderer default. Green arrows (`#00B050`) identify relationships introduced by
this change.

```mermaid
%%{init: {"themeVariables": {"lineColor": "#00B050"}}}%%
classDiagram
  direction LR

  class ErpService
  class ErpState {
    <<record>>
  }
  class ProductSnapshot {
    <<record>>
  }
  class CustomerSnapshot {
    <<record>>
  }
  class StockSnapshot {
    <<record>>
  }
  class OrderSnapshot {
    <<record>>
  }
  class LineSnapshot {
    <<record>>
  }
  class ErpStateStore {
    <<interface>>
  }
  class PersistenceException
  class JacksonFileErpStateStore
  class JsonState {
    <<record>>
  }
  class JsonProduct {
    <<record>>
  }
  class JsonCustomer {
    <<record>>
  }
  class JsonStock {
    <<record>>
  }
  class JsonOrder {
    <<record>>
  }
  class JsonLine {
    <<record>>
  }
  class JsonStateMapper

  style ErpService stroke:#1F4E79
  style ErpState stroke:#006100
  style ProductSnapshot stroke:#006100
  style CustomerSnapshot stroke:#006100
  style StockSnapshot stroke:#006100
  style OrderSnapshot stroke:#006100
  style LineSnapshot stroke:#006100
  style ErpStateStore stroke:#006100
  style PersistenceException stroke:#006100
  style JacksonFileErpStateStore stroke:#006100
  style JsonState stroke:#006100
  style JsonProduct stroke:#006100
  style JsonCustomer stroke:#006100
  style JsonStock stroke:#006100
  style JsonOrder stroke:#006100
  style JsonLine stroke:#006100
  style JsonStateMapper stroke:#006100

  ErpService --> ErpState : snapshots and restores
  ErpState *-- ProductSnapshot
  ErpState *-- CustomerSnapshot
  ErpState *-- StockSnapshot
  ErpState *-- OrderSnapshot
  OrderSnapshot *-- LineSnapshot
  ErpStateStore --> ErpState : loads and saves
  ErpStateStore ..> PersistenceException : throws
  JacksonFileErpStateStore ..|> ErpStateStore
  JacksonFileErpStateStore --> JsonStateMapper
  JacksonFileErpStateStore ..> PersistenceException : translates failures
  JsonStateMapper --> ErpState : maps
  JsonStateMapper --> JsonState : maps
  JsonState *-- JsonProduct
  JsonState *-- JsonCustomer
  JsonState *-- JsonStock
  JsonState *-- JsonOrder
  JsonOrder *-- JsonLine
```
