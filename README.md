# Warehouse Inventory and Stock Movement System

Angular 18 + Spring Boot 3 REST application backed by MySQL 8. It tracks item and warehouse masters, receipts, issues, transfers and calculated on-hand balances. The API enforces stock availability for issue and transfer operations. Balances are derived from movement history.

## Structure
- `frontend/` Angular standalone application
- `backend/` Java 17 / Spring Boot REST API
- `database/schema.sql` MySQL InnoDB schema
- `postman/warehouse-inventory.postman_collection.json` example requests
- `docs/` ER diagram and submission notes

## Run locally
1. Install Java 17, Maven, Node.js 20+, Angular CLI and MySQL 8.
2. Run `database/schema.sql` in MySQL Workbench.
3. Configure `DB_URL`, `DB_USER` and `DB_PASSWORD` for the backend. Defaults are for a local development database; change them for your machine. Do not commit real credentials.
4. Start API: `cd backend; mvn spring-boot:run` (port 8080).
5. Start UI: `cd frontend; npm install; npm start` (port 4200).

Hibernate `ddl-auto=update` supports a local demo. The checked-in SQL is the schema reference. Angular calls Spring Boot directly; no JSON Server is used.

## API summary
| Resource | Paths |
|---|---|
| Items | GET/POST `/api/items`; GET/PUT/DELETE `/api/items/{id}` |
| Warehouses | GET/POST `/api/warehouses`; GET/PUT/DELETE `/api/warehouses/{id}` |
| Receipts | GET/POST `/api/stock-receipts`; DELETE `/api/stock-receipts/{id}` |
| Issues | GET/POST `/api/stock-issues`; DELETE `/api/stock-issues/{id}` |
| Transfers | GET/POST `/api/stock-transfers`; DELETE pending `/api/stock-transfers/{id}`; PUT `/api/stock-transfers/{id}/status?status=COMPLETED` |
| Inventory | GET `/api/inventory/balances`; optional `?warehouseId={id}` |
| Dashboard | GET `/api/dashboard` |

Transactions expose safe create/list/delete or status operations. Edit operations are omitted because reversing and replaying a movement needs an audited adjustment workflow. A receipt cannot be deleted when its quantity has been consumed. Completed transfers cannot be deleted. Errors use HTTP 4xx responses.

Fill student, group, course, submission date and team-member details manually in the report. Capture screenshots on the actual running environment; labeled spaces are provided and no test results are fabricated.
