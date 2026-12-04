---
name: change-persistence
description: Change a shopping entity, PostgreSQL schema, repository, or named SQL query while preserving transaction and order data invariants.
---

# Change persistence

Start with the affected table or query, required data behavior, and whether the target must support a database with existing rows. Read [data and rules](../../knowledge/data-and-rules.md), [implementation conventions](../../references/implementation.md), and the [startup schema decision](../../../docs/adr/0002-schema-bootstrap.md). Use a disposable PostgreSQL database for runtime checks.

Follow [service method readability](../../references/implementation.md#service-method-readability) when editing domain service implementations.

1. Trace the repository call from the domain service. For schema-backed changes, align DDL, entity mappings, database-generated values, and any affected DTOs. Treat the startup script as bootstrap. If older databases must upgrade, agree on a migration and verification path before changing persistence.
2. Keep entities focused on mapped data and put write orchestration in the transactional domain service. Map persisted entities to domain objects inside the transaction. When adding a domain-to-entity method, map writable fields explicitly and apply updates to the managed entity. Keep relationship lookups and generated values under the existing service and persistence rules. See the [mapper conventions](../../references/implementation.md#dto-and-persistence-mappers). Preserve ownership, named foreign keys, and database-generated timestamps. For order changes, follow the [order replacement and timestamp guidance](../../knowledge/data-and-rules.md#order-replacement-and-timestamps). Confirm later reads match the returned domain data. Avoid weakening validation to make a write succeed.
3. For custom SQL, update the registry key, resource registration, and row mapper when applicable. Bind user input through named JDBC parameters. Verify affected aggregates and line totals against known fixture data.
4. Follow [verification](../../references/verification.md) for fresh and repeated startup. Run a relevant regression case against PostgreSQL, including rollback or constraint failures for affected writes. Use an existing test path or add coverage within the authorized scope.

Verify bootstrap against a fresh database and on a second startup with existing rows. Plan a data-preserving migration and rollback if older schemas must be upgraded.

When adding or changing an entity mapping, make sure the entity defines a `public static final String` table-name constant and that its nested `<Resource>Columns` class defines a constant for every column mapped directly by the entity, including IDs, versions, and join columns. Define inherited column constants once on the mapped superclass that declares them. Use the constants in `@Table`, `@Column`, `@JoinColumn`, and inline Hibernate SQL where those identifiers appear. Verify that their values match the SQL schema. Follow [OrderEntity](../../../src/main/java/org/example/shopping/entity/OrderEntity.java) and [CreatableEntity](../../../src/main/java/org/example/shopping/entity/CreatableEntity.java).

For soft-delete changes, keep entity removals and orphan removals as updates, preserve active-reference checks, and filter deleted rows in both JPA and named SQL. Bulk deletion APIs can bypass entity removal mappings. Follow the examples in [data and rules](../../knowledge/data-and-rules.md).

Complete with aligned mappings and SQL, reported database evidence, and explicit decisions about compatibility with existing data.
