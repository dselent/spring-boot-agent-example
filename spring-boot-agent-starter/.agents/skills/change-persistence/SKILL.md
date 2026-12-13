---
name: change-persistence
description: Change a Spring Boot persistence mapping, datastore schema, repository, or query, or seed a fresh local database with required test fixtures.
---

# Change persistence

For a new resource, put its JPA type in `entity`, its Spring Data interface in `repository` and its entity-to-domain mapper in `mapper.domainentity`. Build or mutate entities and map results in the transactional implementation in `service.domain.impl`. For named JDBC reads, put the SQL in `src/main/resources/sql/` and the row-to-domain projection mapper in `extractor`. The starter's [package tree and worked PUT](../extend-rest-api/assets/package-design.md) show how these pieces connect. Consult [data and rules](../../knowledge/data-and-rules.md) for target-specific constraints.

1. Trace the write or read from its service entry point. Identify affected constraints and existing data compatibility.
2. Align storage definitions, mappings, and queries. Bind external query values using the datastore client's parameter API.
3. Preserve transaction boundaries and verify relevant constraint, rollback, and concurrency behavior.
4. Use [project checks](../../references/verification.md) with disposable data. For schema upgrades, verify fresh setup and upgrade from a supported prior state where applicable.

Keep schema bootstrap safe to rerun. Plan and verify a data-preserving migration and rollback when an existing database must be upgraded.

## Initial test data

- Add seed data when tests require records before the first request, such as accounts whose IDs must match pre-issued tokens. When tests can create their own records through the API, capture the returned IDs and let the tests clean up those fixtures.
- For a Spring Boot project with a local PostgreSQL Compose service, keep the required inserts in `src/main/resources/populate.sql` in one transaction. Insert referenced rows before dependent rows and use database-generated IDs and defaults. If a test requires predictable IDs, document the fresh sequence assumption, insertion order, and expected IDs in the project's test setup. Keep credentials and tokens outside the script.
- Package the shared schema and seed in the local PostgreSQL image as `/docker-entrypoint-initdb.d/01-schema.sql` and `/docker-entrypoint-initdb.d/02-populate.sql`, respectively, and configure Compose to build that image. PostgreSQL runs the files on first startup with a fresh volume. Keep the seed scoped to the local image. For other datastores, use the project's local bootstrap mechanism and run the seed after the schema.
- Verify the expected rows and IDs on a fresh disposable database. Restart with the same data and confirm no duplicate inserts. If IDs are part of the fixture contract, check the next generated ID and document any token claims or environment variables that depend on the seeded IDs.
