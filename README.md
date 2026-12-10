# Shopping API example

A Spring Boot and PostgreSQL example for users, products, and orders. An order contains one or more items. Each item records the quantity and the product's unit price at the time the order is written.

Coding agents can start with the [project agent guide](AGENTS.md).

## Run locally

Use JDK 17 or newer. The Gradle wrapper is included. On a fresh checkout, copy [application-local-template.properties](src/main/resources/application-local-template.properties) to `src/main/resources/application-local.properties` and replace the username and password placeholders with the local values from [Compose](compose.yaml). Keep the copied file local. Start PostgreSQL with Docker Compose and then start Spring Boot.

```powershell
docker compose up -d --build --wait
.\gradlew.bat bootRun --args="--spring.profiles.active=local"
```

The app uses `local` by default and accepts `APP_PROFILE` to select a profile. You can also supply `SHOP_DB_URL`, `SHOP_DB_USER`, and `SHOP_DB_PASSWORD` directly. Match the JDBC URL to Compose's published host port, or point these variables at a dedicated, existing PostgreSQL 14+ database. Set them when `local` is inactive. The app applies `schema.sql` at startup and Hibernate validates its mappings against the schema in every profile.

The Compose database image packages [schema.sql](src/main/resources/schema.sql) and [populate.sql](src/main/resources/populate.sql). PostgreSQL runs them in that order when it initializes a new data volume. Existing volumes keep their data when you rebuild the image.

## Postman verification

Import [Shopping API.postman_collection.json](postman/collections/Shopping%20API.postman_collection.json) and run it in order with the Collection Runner or Newman against a disposable database. Set `baseUrl` if the app is listening somewhere other than `http://localhost:8080`. If you select the [environment template](postman/environments/New_Environment.postman_environment.json), fill in `baseUrl` because the blank environment value overrides the collection default. The collection covers all 16 controller operations, including validation and problem details, duplicate emails, protected references, price snapshots, order replacement rollback, and soft deletes. Each resource folder creates and cleans up its own fixtures. For a core run with the `secure` profile active, set `jwt` to a valid administrator token.

Import [Shopping API Secure Profile.postman_collection.json](postman/collections/Shopping%20API%20Secure%20Profile.postman_collection.json) for authentication and ownership checks. Start the app with the `secure` profile, `JWT_ISSUER` pointing to a test issuer that exposes discovery metadata and signing keys, and `JWT_AUDIENCE` including the audience of the test API. A fresh Compose database seeds Postman Owner (`postman-owner@example.com`) as user `1` and Postman Other (`postman-other@example.com`) as user `2`. If your test database lacks these fixtures, create two disposable accounts through `POST /api/users` and use their returned IDs. Set the Postman user ID variables and the issuer-managed identities to match the chosen accounts.

| Variable | Value |
| --- | --- |
| `baseUrl` | Base URL of the secure app, with no trailing slash |
| `ownerUserId`, `otherUserId` | `1` and `2` on a freshly seeded Compose database, respectively |
| `ownerJwt`, `otherJwt` | Non-admin tokens whose string `shop_user_id` claims match the respective user IDs |
| `adminJwt` | Token with the `ADMIN` or `Admin` role and no `shop_user_id` |
| `unmappedJwt` | Non-admin token without a `shop_user_id` claim |
| `wrongAudienceJwt` | Otherwise valid token from the configured issuer with an audience the API does not accept |

Keep tokens in local Postman environment values. Run the secure collection in order. It deletes the product, orders, and extra user it creates, and retains the two pre-provisioned accounts for reruns. The owner-update request submits the existing profile values.

The order-write conflict documented for concurrent changes to a referenced user or product requires controlled concurrency. The collections cover deterministic reference conflicts on user and product deletion.

## Logging

The `local` profile uses readable console logs. Outside `local`, Spring Boot writes Logstash JSON to the console with application and profile fields. Set `LOG_LEVEL_APP=DEBUG` to see handled MVC errors such as validation failures, missing resources, and database conflicts. Set `LOG_LEVEL_ROOT` to adjust logging for other packages. Both levels default to `INFO`.

The controller advice logs the status, route pattern, and exception type. Handled 4xx responses log at `DEBUG` and handled 5xx responses log at `ERROR`.

## API

With the app running, open [Swagger UI](http://localhost:8080/swagger-ui.html) to explore the endpoints or download the [OpenAPI JSON](http://localhost:8080/v3/api-docs). The Swagger UI offers bearer token authorization when the `secure` profile is active.

| Resource | Collection | Individual record |
| --- | --- | --- |
| Users | `GET /api/users`, `POST /api/users` | `GET`, `PUT`, `DELETE /api/users/{id}` |
| Products | `GET /api/products`, `POST /api/products` | `GET`, `PUT`, `DELETE /api/products/{id}` |
| Orders | `GET /api/orders`, `POST /api/orders`, `GET /api/orders/summaries?userId={id}` | `GET`, `PUT`, `DELETE /api/orders/{id}` |

Create requests omit the resource ID. For updates, send a positive integer `id` in the PUT body that matches the URL path ID. Missing, null, nonpositive, or mismatched body IDs return HTTP 400.

Request constraint violations return `application/problem+json` with an `errors` array. Each entry contains a `field` and a `message`. For example, a nonpositive quantity on the first order line has the field `items[0].quantity`. Other bad requests, such as malformed JSON or mismatched update IDs, may omit `errors`.

Send `name` and `email` for users and `name` and `price` for products. Users also accept an optional `disabled` boolean. Omission and explicit `null` default to `false` on creation and preserve the stored value on update. To create or replace an order, send the existing user ID and one or more product IDs with quantities:

```json
{
  "userId": 1,
  "items": [
    {"productId": 1, "quantity": 2},
    {"productId": 2, "quantity": 1}
  ]
}
```

`GET /api/orders/summaries?userId={id}` returns order summaries with the number of lines and the total for each order. Catalog updates preserve prices on existing lines. An order replacement captures current prices for its replacement lines. Deleting an order soft-deletes the order and its active lines. Deleting a user with active orders or a product referenced by an active order line returns HTTP 409. A soft-deleted user's email is available for reuse.

## Timestamps

PostgreSQL stores `created_at` on every table and maintains `updated_at` on users, products, and orders. Order replacement creates new item rows, each with its own creation timestamp. Resource responses expose these timestamps as UTC ISO 8601 values.

The startup script creates the current schema in an empty database. Older schemas that lack the current timestamp, `disabled`, or `deleted` columns, or that still enforce global email uniqueness, require a separate migration.

The order summary query qualifies its tables with `SHOP_DB_SCHEMA`, which defaults to `public`. For a different schema, use an existing schema name in `SHOP_DB_SCHEMA` and set the JDBC URL's `currentSchema` to the same name so startup DDL, JPA, and the summary query use the same tables.

## Reusable patterns

- Controllers validate request DTOs and call application services. Application services use MapStruct to convert requests into domain objects and domain results into response DTOs. Transactional domain services accept domain objects for writes, return domain objects, and map JPA entities while the persistence context is open.
- JPA associations use lazy fetching and named PostgreSQL foreign keys. The order list uses an entity graph to fetch lines with the orders.
- At startup, `SqlQueryRegistry` loads the classpath files configured under `app.sql.queries` into a map keyed by query name. The order summary repository looks up the SQL using `SqlQueryNameConstants.ORDER_SUMMARIES_QUERY` and runs it with named JDBC parameters and a row mapper.
- The default profile allows unauthenticated requests. To enable the optional OAuth2 resource server, run with the `secure` profile (use `local,secure` with the Compose defaults) and set `JWT_ISSUER` and `JWT_AUDIENCE` (comma-separated for multiple audiences). The profile validates the issuer and audience and maps JWT scopes and roles to authorities.
- In the `secure` profile, configure the JWT issuer to emit an issuer-managed `shop_user_id` claim as a string containing the positive decimal ID of the caller's provisioned shopping user, such as `"42"`. Assign this value from a trusted account mapping and prevent callers from editing it. [CustomAuthorizationServiceImpl](src/main/java/org/example/shopping/service/domain/impl/CustomAuthorizationServiceImpl.java) uses the claim to scope user profiles and orders to the caller. An authenticated caller with the issuer-assigned `ADMIN` or `Admin` app role can perform all shopping operations without a `shop_user_id` claim, including listing all users and orders and reassigning orders to existing users. Other callers need a valid `shop_user_id` for scoped user and order operations and must retain ownership when replacing an order. For a missing or soft-deleted order, reading, replacing, or deleting by ID returns 404 to an administrator and 403 to a non-admin caller who cannot establish ownership. Product operations and user creation require authentication in the secure profile.
