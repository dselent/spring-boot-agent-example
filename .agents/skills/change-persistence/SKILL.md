---
name: change-persistence
description: Change a shopping entity, PostgreSQL schema, repository, or named SQL query, or seed a fresh local database with required test fixtures while preserving data and transaction invariants.
---

# Change persistence

Start with the affected table or query, required data behavior, and whether the target must support a database with existing rows. Read [data and rules](../../knowledge/data-and-rules.md), [implementation conventions](../../references/implementation.md), and the [startup schema decision](../../../docs/adr/0002-schema-bootstrap.md). Use a disposable PostgreSQL database for runtime checks.

When laying out persistence from scratch, use the [package inventory and JDBC example](../reproduce-shopping-api/assets/package-design.md). Place entities in `entity`, persistence interfaces or JDBC readers in `repository`, entity mappers in `mapper.domainentity` and JDBC row mappers in `extractor`.

Follow [service method readability](../../references/implementation.md#service-method-readability) when editing domain service implementations.

1. Trace the repository call from the domain service. For schema-backed changes, align DDL, entity mappings, database-generated values, and any affected DTOs. Treat the startup script as bootstrap. If older databases must upgrade, agree on a migration and verification path before changing persistence.
2. Keep entities focused on mapped data and put write orchestration in the transactional domain service. Map persisted entities to domain objects inside the transaction. When adding a domain-to-entity method, map writable fields explicitly and apply updates to the managed entity. Keep relationship lookups and generated values under the existing service and persistence rules. See the [mapper conventions](../../references/implementation.md#dto-and-persistence-mappers). Preserve ownership, named foreign keys, and database-generated timestamps. For order changes, follow the [order replacement and timestamp guidance](../../knowledge/data-and-rules.md#order-replacement-and-timestamps). Confirm later reads match the returned domain data. Avoid weakening validation to make a write succeed.
3. For custom SQL, update the registry key, resource registration, and row mapper when applicable. Bind user input through named JDBC parameters. Verify affected aggregates and line totals against known fixture data.
4. Follow [verification](../../references/verification.md) for fresh and repeated startup. Run a relevant regression case against PostgreSQL, including rollback or constraint failures for affected writes. Use an existing test path or add coverage within the authorized scope.

Verify bootstrap against a fresh database and on a second startup with existing rows. Plan a data-preserving migration and rollback if older schemas must be upgraded.

When adding or changing an entity mapping, make sure the entity defines a `public static final String` table-name constant and that its nested `<Resource>Columns` class defines a constant for every column mapped directly by the entity, including IDs, versions, and join columns. Define inherited column constants once on the mapped superclass that declares them. Use the constants in `@Table`, `@Column`, `@JoinColumn`, and inline Hibernate SQL where those identifiers appear. Verify that their values match the SQL schema. Follow [OrderEntity](../../../src/main/java/org/example/shopping/entity/OrderEntity.java) and [CreatableEntity](../../../src/main/java/org/example/shopping/entity/CreatableEntity.java).

For soft-delete changes, keep entity removals and orphan removals as updates, preserve active-reference checks, and filter deleted rows in both JPA and named SQL. Bulk deletion APIs can bypass entity removal mappings. Follow the examples in [data and rules](../../knowledge/data-and-rules.md).

Complete with aligned mappings and SQL, reported database evidence, and explicit decisions about compatibility with existing data.

## Initial test data

- Use `populate.sql` when a test needs records before its first request, such as users whose database IDs must already match issued JWT claims. For fixtures the collection can create and clean up itself, keep setup in Postman and capture IDs from API responses.
- Follow the [existing seed script](../../../src/main/resources/populate.sql). Keep the required inserts in one transaction, insert referenced rows before dependent rows, and let PostgreSQL assign IDs and defaults. When tests need predictable IDs, document the fresh sequence assumption and insert those rows in the expected order. For secure Postman users, document the generated IDs and matching string `shop_user_id` claims in the [setup instructions](../../../README.md#postman-verification). Keep credentials and tokens outside the script.
- Follow the [database Dockerfile](../../../Dockerfile.postgres) and [Compose service](../../../compose.yaml). Package the shared schema as `/docker-entrypoint-initdb.d/01-schema.sql` and the seed as `02-populate.sql` in the same directory. PostgreSQL runs those files when it initializes a fresh volume. Keep the test seed scoped to the local database image and preserve Spring's schema initialization for other datasources. Use a separate data-preserving procedure if an existing database needs fixtures.
- Build and start the image with a disposable fresh volume. Query PostgreSQL for the expected rows, IDs, and defaults, then restart with the same volume and check that the rows were retained without duplicates. When fixture IDs matter, check that the next normal insert receives the expected generated ID.
