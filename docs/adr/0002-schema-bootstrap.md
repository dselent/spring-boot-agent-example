# PostgreSQL schema bootstrap

**Status** — Observed in the current implementation.

## Context

The example starts against a PostgreSQL database and needs explicit constraints and timestamp triggers. The historical rationale and alternatives are undocumented in this checkout.

## Decision

Spring SQL initialization runs `schema.sql` at startup to create the current tables, indexes, and triggers. Hibernate validates mappings against the resulting schema.

## Consequences

An empty database needs no separate schema creation step beyond application startup. The database user needs permission to run the configured startup DDL. The current schema enforces email uniqueness through a partial index on active users. An older schema that lacks the current columns or still has a global email uniqueness constraint needs a separate migration.

## Evidence

[Startup properties](../../src/main/resources/application.properties), [schema.sql](../../src/main/resources/schema.sql), and the [local setup instructions](../../README.md).
