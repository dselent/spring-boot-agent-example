---
name: investigate-and-verify
description: Reproduce Shopping API failures and verify changes or recreated projects using Gradle, PostgreSQL, OpenAPI, and the core and secure Postman collections.
---

# Investigate and verify

Use for a reported failure, regression, or verification request. Start with the expected behavior and observed command, route, or error. Collect the active profile and database type without copying secrets. Read [verification](../../references/verification.md) and [runtime and limits](../../knowledge/runtime-and-limits.md). Read [architecture](../../knowledge/architecture.md) if the failure crosses service boundaries.

1. Use the smallest safe reproduction against local or disposable resources. Compare HTTP responses or Gradle output with the appropriate DTO, repository, SQL, or security configuration. Record only evidence relevant to the failure.
2. Trace the first mismatch. Separate an environment failure from an application regression. Check for a missing database, mismatched profile, stale schema, or a compile-time mapper error before changing application behavior.
3. If a fix is requested, keep it scoped and repeat the original reproduction plus adjacent boundary cases. For HTTP changes, verify generated OpenAPI. For schema and aggregate writes, check PostgreSQL state and rollback rather than relying on response codes alone.
4. Run the source-level build when code changed and the relevant runtime checks. Be explicit that a successful Gradle test task with `NO-SOURCE` provides no automated test coverage.

For controller advice and request-validation changes, use the [HTTP error checks](../../references/verification.md#http-error-checks). Exercise both MVC validation paths when the shared advice changes and compare the returned problem details with the generated schema.

For controller or console logging changes, use the [logging checks](../../references/verification.md#logging-checks). Verify log levels and compare local text with non-local JSON using the same handled HTTP error.

For a recreated project, run the [reproduction checks](../../references/verification.md#reproduction-checks) in the target directory. Verify the source and target independently of a developer's ignored local properties and existing database volume.

For soft deletion, query PostgreSQL to confirm retained rows have `deleted = true`. For order replacement, verify that replacing lines for the same user keeps `created_at` and advances `updated_at` and the version. Change a catalog price before replacing the lines to verify that existing lines retain their captured prices and replacement lines capture the current price. Check that a failed replacement rolls back both the parent row and line changes. Confirm reads and totals include active lines only.

Deliver the observed cause or remaining uncertainty, the scoped fix if requested, and pass, fail, or skipped results for each material check.
