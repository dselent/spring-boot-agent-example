---
name: change-persistence
description: Change a Spring Boot persistence mapping, datastore schema, repository, or query while preserving data and transaction invariants.
---

# Change persistence

Read [data and rules](../../knowledge/data-and-rules.md) and [implementation conventions](../../references/implementation.md).

1. Trace the write or read from its service entry point. Identify affected constraints and existing data compatibility.
2. Align storage definitions, mappings, and queries. Bind external query values using the datastore client's parameter API.
3. Preserve transaction boundaries and verify relevant constraint, rollback, and concurrency behavior.
4. Use [project checks](../../references/verification.md) with disposable data. For schema upgrades, verify fresh setup and upgrade from a supported prior state where applicable.

Keep schema bootstrap safe to rerun. Plan and verify a data-preserving migration and rollback when an existing database must be upgraded.
