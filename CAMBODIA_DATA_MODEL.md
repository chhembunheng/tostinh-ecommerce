# Cambodia ecommerce entity and repository redesign

## Detected project
Java 25, Spring Boot 4.2.0, Gradle wrappers, Spring MVC, Spring Data JPA, Hibernate, Lombok, PostgreSQL, JUnit. Product-service also uses MapStruct. All ten existing microservices and their catalog API contracts are retained. The existing common-persistence module contains shared infrastructure mappings, not cross-service entity relationships.

## Ownership
Each service must use its own PostgreSQL database, credentials and Flyway history. Local relationships use JPA/FKs. Cross-service references remain IDs or stable administrative codes. Never point all ten services at the same schema.

| Service | Owned entity classes |
|---|---|
| auth-service | StaffUser, UserAccount |
| cart-service | Cart, CartItem |
| customer-service | AdministrativeArea, Customer, CustomerAddress |
| engagement-service | Review, WishlistItem |
| fulfillment-service | ReturnLine, ReturnRequest, Shipment, ShipmentLine |
| inventory-service | PurchaseLine, PurchaseOrder, StockLevel, StockMovement, StockReservation, StockTransfer, Supplier, TransferLine, Warehouse |
| order-service | CouponRedemption, Order, OrderAddress, OrderLine, OrderStatusHistory |
| payment-service | PaymentAttempt, PaymentOperation, ProviderEvent, Refund |
| pricing-service | Currency, Promotion, ShippingMethod, ShippingRate, ShippingZone, ShippingZoneArea, SkuPrice, TaxClass, TaxRate |
| product-service | Category, OptionType, OptionValue, Product, ProductCategories, ProductMedia, Sku, SkuOptionValue, TaxClassReference |

The shared OutboxEvent mapping has a physically separate table in inventory, order and payment databases, matching their existing EntityScan configuration. No service joins another database to load an entity.

## Cambodia-specific behavior
- AdministrativeArea has official code text, province/district/commune/village level, local parent, Khmer/English names and enabled flag. Import a verified official area dataset; none is seeded here.
- Customer links authUserId to auth-service and uses normalized E.164 contact phone, including +855. Optional customer email and default locale km. Credentials exist in auth UserAccount; customer password_hash is removed from the new schema.
- CustomerAddress links an area locally, retains existing line1/city/region fields for compatibility, and adds landmark/optional coordinate pair. Delivery destinations and warehouses must be KH.
- Order adds required contactPhone and optional contactEmail. OrderAddress stores the original area code plus Khmer/English path snapshots. Receipt and line snapshot columns are not ORM-updatable.
- ShippingZone and ShippingZoneArea belong to pricing-service, alongside the existing ShippingMethod and ShippingRate. ShippingRate.Key is now (methodId, zoneId, currency), replacing country as the rate-selection key. Its country remains fixed to KH. Fulfillment-service owns shipments and returns.
- Supported order/pricing currencies are USD and KHR. Each order retains one currency. No exchange-rate conversion is implemented: configure explicit currency-specific prices/rates and enforce accounting policy at checkout. Amounts retain the existing integer minor-unit model and currency precision dictionary; cash rounding is a separate policy.
- PaymentAttempt adds method cod/khqr. Existing attempts, authorize/capture/void operations, provider inbox and refunds remain. A QR display does not establish payment; verification and collection workflows are future application work.
- Existing catalog categories, variants/options, price ranges, purchasing, stock transfers and returns are retained rather than deleting newer repository features.
- New repositories cover service-owned entities, including composite record keys. Existing product repository methods and lower-case catalog statuses are preserved. Mutable aggregate repositories provide transaction-scoped pessimistic lock queries. Version fields guard stale ORM updates where simple generated identity entities support them.

## Product tax reference integration
The prior TaxClassRepository queried pricing's tax_classes table over the product database connection. It now reads product-owned TaxClassReference via Spring Data JPA. Product APIs still use existsById. Populate this projection from verified pricing records via an integration/import before product creation; the sync consumer is not implemented in this persistence task. The product database no longer requires a pricing table. Do not copy pricing entities into product-service or add a cross-database FK.

## Files and migration policy
Entities: {service}/src/main/java/kh/com/tostinh/ecommerce/{feature}/entity/
Repositories: corresponding repository/ folder.
Migration in every service: src/main/resources/db/migration/V1__create_cambodia_store.sql
Tests in every service: src/test/java/kh/com/tostinh/ecommerce/{feature}/PersistenceModelTest.java
Existing generated context tests remain. GenerateSchema.java and Gradle generateSchema export baseline Hibernate PostgreSQL DDL without a database connection. Review and preserve manually authored domain checks, range exclusions and supporting indexes when creating later migrations; export output is not automatically an upgrade migration.

Flyway V1 is for NEW service databases. It has not been applied to your existing development or production databases. Existing installations need reviewed incremental data migrations, especially customer credentials, structured address references and shipping-rate keys. Never drop existing tables or enable automatic Flyway baseline to force this schema over data. PostgreSQL btree_gist is required by pricing's exclusion constraints; arrange extension installation with the database administrator if the service migration account lacks permission. No real tax rates, credentials or area records are seeded.

Runtime configuration in each service:
```
DB_URL=jdbc:postgresql://localhost:5432/your_service_database
DB_USERNAME=your_service_user
DB_PASSWORD=your_service_password
```
Hibernate ddl-auto=validate; Flyway owns schema changes. Local timezone defaults to Asia/Phnom_Penh; persisted instants retain time-zone-aware PostgreSQL types. Original assigned ports are preserved, with auth/product/order using 8080/8081/8082.

## Tests and commands
The integration tests use REAL PostgreSQL, not H2. Set these environment variables to an isolated disposable database for ONE service, never a production database:
```powershell
$env:TEST_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/tostinh_customer_test'
$env:TEST_DB_USERNAME = 'your_test_user'
$env:TEST_DB_PASSWORD = 'your_test_password'
Set-Location C:\Project\tostinh-ecommerce\customer-service
.\gradlew.bat test
```
Repeat for each service with its own test database. Tests apply Flyway, validate entity-to-schema mappings, initialize repository queries and cover local entity boundaries plus domain constraints. Tests have no fallback to runtime DB_URL. Gradle bootRun applies Flyway automatically to the explicitly configured runtime database; no separate migration command is required.

## Remaining application workflows
Persistence is implemented here. Implement or extend service-layer authorization/DTO validation, area ancestry/cycle checks, active SKU publication and tax-projection sync, shipping-zone ancestry precedence, checkout saga/retries, ledger/reservation reconciliation, payment verification, refund capacity and review purchase ownership before relying on these models for live transactions. Existing outbox/inbox mappings support delivery durability but are not a complete event transport or saga. No gateway, payment provider integration, area-data importer or new HTTP endpoints were added by this task. Existing product APIs remain.

## Verification result

56 tests passed across all ten service suites against isolated PostgreSQL 17.7 databases, with zero failures/errors/skipped tests. See verification.txt in the source package for per-service counts. Existing databases were not modified.

## Docker and the updated guide

Docker Compose and a Git-ignored local .env are configured. See DOCKER_SETUP.md for startup and isolated test commands. The replacement guide is tostinh-cambodia-system-flows-and-database-design.pdf. It covers the complete system flow, the Dara case study and all 52 physical tables across ten databases.

56 tests passed across all ten services in Docker with zero failures/errors/skips. Database isolation passed for 10 logins / 20 databases. The non-root product runtime served HTTP 200 after Flyway startup.
