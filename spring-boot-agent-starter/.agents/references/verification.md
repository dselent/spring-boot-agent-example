# Verification

Run from <working directory> with <required JDK and local prerequisites>.

| Check | Command or procedure |
| --- | --- |
| Build and configured checks | <wrapper build command for supported shells> |
| Focused tests | <unit and integration test commands> |
| Local startup | <dependency startup and application run commands> |
| HTTP contract | [Postman verification](#postman-verification) and the generated OpenAPI contract, if available |
| Persistence | <disposable database setup and migration or integrity checks> |
| Authentication | <local test credentials setup and expected access checks> |

Repeat the original failing case after a fix. For relevant writes, verify persisted state and rollback. Record skipped checks, missing prerequisites, and tasks that discovered zero tests. For documentation changes, check relative links and edited skill metadata.

## Postman verification

1. Start the service against a disposable local database or equivalent isolated datastore. Set the collection's base URL and supply any required test credentials through local environment values.
2. Run the full collection in its documented order with the Postman Collection Runner or Newman. Run authentication and ownership cases with the corresponding test profile and identities. Confirm fixture cleanup and compare executed operations with controller mappings and the generated OpenAPI contract, if available.
3. Report request and assertion results. If runtime prerequisites are unavailable, validate the collection JSON and embedded scripts and record which HTTP checks remain unverified. Record race-dependent cases that require a harness with controlled concurrency.
