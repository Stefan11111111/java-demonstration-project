feat: implement ERP core

- Add validated value types, master data, inventory, and sales orders.
- Add atomic stock allocation and explicit order fulfillment transitions.
- Cover the adapter-free core workflow and failure behavior with tests.
- Document core boundaries, value semantics, and stock deduction timing.

Diagram color key: green borders (`#006100`) identify types introduced in milestone 2;
blue borders (`#1F4E79`) are reserved for pre-existing first-level context. Class fills
use the renderer default. This milestone's connected core cluster does not need any
pre-existing types for context.

```mermaid
%%{init: {"themeVariables": {"lineColor": "#00B050"}}}%%
classDiagram
  direction LR

  class ErpService
  class ProductCatalog
  class CustomerCatalog
  class Inventory
  class OrderBook
  class ListCopy

  class DuplicateRecordException
  class MissingRecordException
  class InsufficientStockException
  class InvalidOrderStateException

  class Product {
    <<record>>
  }
  class Customer {
    <<record>>
  }
  class SalesOrder
  class OrderLine {
    <<record>>
  }
  class OrderState {
    <<enumeration>>
    NEW
    ALLOCATED
    FULFILLED
  }

  class ProductId {
    <<record>>
  }
  class CustomerId {
    <<record>>
  }
  class OrderId {
    <<record>>
  }
  class Name {
    <<record>>
  }
  class Quantity {
    <<record>>
  }
  class RequiredText

  style ErpService stroke:#006100
  style ProductCatalog stroke:#006100
  style CustomerCatalog stroke:#006100
  style Inventory stroke:#006100
  style OrderBook stroke:#006100
  style ListCopy stroke:#006100
  style DuplicateRecordException stroke:#006100
  style MissingRecordException stroke:#006100
  style InsufficientStockException stroke:#006100
  style InvalidOrderStateException stroke:#006100
  style Product stroke:#006100
  style Customer stroke:#006100
  style SalesOrder stroke:#006100
  style OrderLine stroke:#006100
  style OrderState stroke:#006100
  style ProductId stroke:#006100
  style CustomerId stroke:#006100
  style OrderId stroke:#006100
  style Name stroke:#006100
  style Quantity stroke:#006100
  style RequiredText stroke:#006100

  ErpService --> ProductCatalog
  ErpService --> CustomerCatalog
  ErpService --> Inventory
  ErpService --> OrderBook
  Inventory --> ProductCatalog : validates products
  OrderBook --> ProductCatalog : validates products
  OrderBook --> CustomerCatalog : validates customers
  ProductCatalog ..> ListCopy : immutable results
  CustomerCatalog ..> ListCopy : immutable results
  OrderBook ..> ListCopy : immutable results

  ProductCatalog ..> DuplicateRecordException : throws
  ProductCatalog ..> MissingRecordException : throws
  CustomerCatalog ..> DuplicateRecordException : throws
  CustomerCatalog ..> MissingRecordException : throws
  OrderBook ..> DuplicateRecordException : throws
  OrderBook ..> MissingRecordException : throws
  Inventory ..> InsufficientStockException : throws
  SalesOrder ..> InvalidOrderStateException : throws

  ProductCatalog "1" o-- "*" Product
  CustomerCatalog "1" o-- "*" Customer
  OrderBook "1" o-- "*" SalesOrder
  SalesOrder "1" *-- "1..*" OrderLine
  SalesOrder --> OrderState

  Product --> ProductId
  Product --> Name
  Customer --> CustomerId
  Customer --> Name
  SalesOrder --> OrderId
  SalesOrder --> CustomerId
  OrderLine --> ProductId
  OrderLine --> Quantity
  ProductId ..> RequiredText : validates with
  CustomerId ..> RequiredText : validates with
  OrderId ..> RequiredText : validates with
  Name ..> RequiredText : validates with

```
