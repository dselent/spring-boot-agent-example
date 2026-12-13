# Verification

Run from the project root with a JDK 17 or newer. Use the network when dependencies need to be fetched. Use `--offline` only when the wrapper and dependencies are cached.

| Check | POSIX | Windows PowerShell |
| --- | --- | --- |
| Compile and process Lombok and MapStruct | `./gradlew compileJava` | `.\gradlew.bat compileJava` |
| Run Gradle's test task | `./gradlew test` | `.\gradlew.bat test` |
| Build, run configured checks, and generate Javadoc | `./gradlew build javadoc` | `.\gradlew.bat build javadoc` |
| Run the application | `./gradlew bootRun` | `.\gradlew.bat bootRun` |

The build is the shared source-level verification command. `test` currently reports `NO-SOURCE`. There is no separate unit/integration suite, formatter, static analyzer, architecture check, coverage gate, or migration runner configured in [build.gradle](../../build.gradle). Report their absence explicitly when relevant. The Javadoc task can emit implicit-constructor warnings with newer JDKs.

## Runtime checks

1. Read [local setup](../../README.md#run-locally) and configure the datasource. If using Docker, validate config with `docker compose config --quiet`, then start PostgreSQL with `docker compose up -d --build --wait`. Use a disposable database for schema and mutation tests. An isolated Compose project also needs a free published host port. Match the JDBC URL to that port.
2. Start the app with `bootRun`. For schema changes, check fresh startup and a second startup against the same disposable database. Hibernate validation helps check entity mappings. Exercise the affected triggers, constraints, or queries separately because successful startup alone does not cover them. For existing databases, verify any separately authorized migration on a representative disposable copy.
3. Run the [core Postman collection](../../postman/collections/Shopping%20API.postman_collection.json) in order using the Postman Collection Runner or Newman. The resource folders create and clean up their own records. The collection checks validation, duplicate emails, active-reference conflicts, timestamps, price snapshots, and failed replacement rollback. For API changes, compare executed routes and response shapes with the live OpenAPI spec at `/v3/api-docs`.
4. For authentication or authorization changes, run the [secure Postman collection](../../postman/collections/Shopping%20API%20Secure%20Profile.postman_collection.json) against a disposable `secure` instance. Use the test roles, issuer, audience, and fixture accounts described in the [README](../../README.md#postman-verification). Confirm authentication, ownership, and cleanup under that profile. Report any unavailable prerequisites and timing-dependent cases that need a controlled concurrency test.

For documentation-only edits, verify relative links and validate each edited skill's front matter. Confirm that protected application and configuration paths are unmodified using Git diff or a file baseline when Git metadata is unavailable.

## Reproduction checks

- Compare the target's declared packages and top-level types with the [Shopping package inventory](../skills/reproduce-shopping-api/assets/package-design.md). Follow a product update and the order summary read in the target sources to verify service interfaces, mapper directions and transaction ownership.

- Compare the controller method and path pairs, the generated OpenAPI operations, and the successful shopping requests in the core collection. Expect 16 operations. Treat saved shared-error requests as separate HTTP checks. Verify that the secure spec adds `bearerAuth` and documents HTTP 401 on the shopping routes.
- Record request and assertion failures for both collections. On a newly seeded database, verify after each run that only the two seeded users remain active and that soft-deleted fixture rows are retained. The secure collection covers the role and ownership matrix even when the core collection runs with an administrator JWT.
- Verify that a new local PostgreSQL data directory contains users 1 and 2 and generates ID 3 for the next user. Restart with the same data directory and check that initialization preserves existing data. Spring's bootstrap runs at each app startup, and the Docker entrypoint runs the seed only on first initialization.

## HTTP error checks

For a shared advice change, exercise these cases against a running app with disposable data. For a single endpoint change, use the cases that cover its request and error paths.

| Request | Expected response |
| --- | --- |
| `POST /api/orders` with quantity 0 on the first item | HTTP 400 with `errors` containing `items[0].quantity`. Include a positive user and product ID so the request exercises nested body validation. |
| `GET /api/orders/summaries?userId=0` and `GET /api/products/0` | HTTP 400 with an entry for `userId` and `id`, respectively. |
| `PUT /api/orders/0` with an otherwise valid update body containing a quantity of 0 | HTTP 400 with entries for both `id` and `items[0].quantity`. |
| Malformed product JSON and a valid update body with an ID that differs from the positive path ID | HTTP 400 with base problem details. The mismatch detail is `Body ID must match the path ID.` |
| `PUT /api/products` and product creation with an unsupported request media type | HTTP 405 with an `Allow` header and HTTP 415, respectively. |
| Missing resource and deletion of a product referenced by an active order | HTTP 404 and 409, respectively. |

Assert `application/problem+json`, the matching body status, and nonempty validation messages. Match entries by field without depending on array order or exact validator wording. Use the [shopping collection](../../postman/collections/Shopping%20API.postman_collection.json) for saved examples of invalid body and query input, missing and mismatched update IDs, and database conflicts. In `/v3/api-docs`, confirm that affected HTTP 400 responses reference `BadRequestProblem` and that `errors` is an optional array of objects with `field` and `message`.

## Logging checks

Use an isolated database and repeat a handled error such as `GET /api/products/0` in each run. Set the active profile before startup. A non-local profile such as `verification` needs explicit `SHOP_DB_URL`, `SHOP_DB_USER`, and `SHOP_DB_PASSWORD` settings for that database.

| Startup settings | Expected controller advice output |
| --- | --- |
| `local`, default `LOG_LEVEL_APP` | No advice event for the 4xx response. |
| `local`, `LOG_LEVEL_APP=DEBUG` | One readable DEBUG event with status 400, route `/api/products/{id}`, and `HandlerMethodValidationException`. |
| `verification`, `LOG_LEVEL_APP=DEBUG` | One Logstash JSON DEBUG event with the same message, `application` set to the configured app name, and `profiles` set to `verification`. |

For changes to the shared logging helper, also exercise a body validation failure, a missing resource, and a database conflict. Check that each advice event excludes concrete IDs, query values, rejected request data, and exception details. Check that requests still return their documented status and problem details. If the handled 5xx branch changes, exercise it with a controlled exception in a targeted test.

## Improvements to consider with approval

Start with CI running the existing build and PostgreSQL integration tests for order transactions, timestamps, and named SQL. Consider Testcontainers, API contract checks, and dependency scanning if the example becomes a shared baseline. Add ArchUnit if layer violations recur. Select a formatter, static analyzer, or coverage threshold only if there is a concrete maintenance need. A migration tool warrants a decision when persisted installations require upgrades.
