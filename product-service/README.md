# Product service

The product service exposes the catalog over REST, including products, categories, SKU variants, options, and media records.

## Run locally

Use Java 25 and an empty PostgreSQL database named `product_demo`. From this directory, run the service with the `demo` profile and your local PostgreSQL credentials.

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/product_demo \
SPRING_DATASOURCE_USERNAME=postgres \
SPRING_DATASOURCE_PASSWORD=your-local-password \
./gradlew bootRun --args='--spring.profiles.active=demo'
```

The demo listens on `127.0.0.1:8080` and prepares the catalog tables plus the `standard` tax class. The tax class ID is `1` in a fresh demo database. For an existing shared catalog, use the database's tax class ID. The default profile validates an existing schema.

## Run the catalog flow

Use the saved requests under [postman/collections/product-service](../postman/collections/product-service). Run them in order against the demo. They create a fresh slug on each run and save the returned product ID for later requests. With the Postman CLI, run `postman collection run postman/collections/product-service` from the repository root.

1. Create a draft using the English and Khmer names and descriptions.
2. Add a default SKU with `POST /products/{productId}/skus`.
3. Publish with `PATCH /products/{productId}/status` using `{"status":"active"}`.
4. Archive with `DELETE /products/{productId}`. The archived product keeps its original ID and can still be fetched.

`GET /products` accepts zero-based `page`, `size` from 1 to 100, and an optional `status`. The API returns Problem Details for invalid input, missing products, and catalog conflicts. The demo profile is a local, unauthenticated sample.

## Catalog resources

| Resource | Supported operations |
| --- | --- |
| `/products` | Create, get, list, replace details, publish, and archive |
| `/categories` | Create, get, list by parent, update, and delete unreferenced categories |
| `/products/{productId}/categories` | Read or replace the product's category IDs |
| `/option-types` and `/option-types/{optionTypeId}/values` | Paginated reads and CRUD for option definitions |
| `/products/{productId}/skus` | Create, list, get, update, and deactivate variants |
| `/products/{productId}/media` | Manage ordered image records by storage object key |

Filter the product list with `categoryId`. Category writes reject ancestor cycles, and a product category assignment replaces the full set in one transaction.

A SKU can carry one selection per option type in its `options` array. On SKU creation, omitting `defaultSku` and `active` makes a simple active default SKU. To replace a SKU, supply both flags and the complete options array. Setting another active SKU as the default switches the existing default. Deactivation preserves the SKU record and requires an active product to retain its active default SKU.

The collection’s **Complete catalog flow** adds category, option, variant, and media examples after the original product lifecycle. Media records store object keys and optional SKU associations. Pricing and inventory are separate services.
