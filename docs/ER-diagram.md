# Entity relationship diagram

```mermaid
erDiagram
  ITEM ||--o{ STOCK_RECEIPT : received_as
  WAREHOUSE ||--o{ STOCK_RECEIPT : receives
  ITEM ||--o{ STOCK_ISSUE : issued_as
  WAREHOUSE ||--o{ STOCK_ISSUE : issues_from
  ITEM ||--o{ STOCK_TRANSFER : moved_as
  WAREHOUSE ||--o{ STOCK_TRANSFER : source_location
  WAREHOUSE ||--o{ STOCK_TRANSFER : destination_location
  ITEM { bigint item_id PK; varchar item_code UK; varchar item_name; varchar unit; decimal reorder_level }
  WAREHOUSE { bigint warehouse_id PK; varchar warehouse_code UK; varchar warehouse_name }
  STOCK_RECEIPT { bigint id PK; varchar number UK; bigint item_item_id FK; bigint warehouse_warehouse_id FK; decimal quantity }
  STOCK_ISSUE { bigint id PK; varchar number UK; bigint item_item_id FK; bigint warehouse_warehouse_id FK; decimal quantity }
  STOCK_TRANSFER { bigint id PK; varchar number UK; bigint item_item_id FK; bigint from_warehouse_warehouse_id FK; bigint to_warehouse_warehouse_id FK; varchar status }
```

Every movement references one item. Receipts and issues reference one warehouse. Transfers reference two distinct warehouses. Stock balance is derived from movements and is not stored as a sixth entity.
