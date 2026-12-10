---
name: extend-rest-api
description: Generate a Spring Boot REST backend or add or change its HTTP operations, including validation, API contracts, and executable Postman coverage.
---

# Extend the REST API

Read [architecture](../../knowledge/architecture.md) and [implementation conventions](../../references/implementation.md).

When using this starter from the Shopping API example and the prompt asks to recreate that exact project, use the reference checkout's `.agents/skills/reproduce-shopping-api/SKILL.md`. This starter supports a project whose domain or contract is defined by the prompt.

1. Identify inputs, success and error responses, and compatibility requirements.
2. Trace a similar route through validation, service calls, and response mapping. Follow the project's boundary conventions.
3. Update the implementation, API documentation, and Postman requests and assertions together. For a new backend, deliver an importable collection. For changes, add or update the affected cases in the service's existing collection.
4. Verify success, invalid input, and relevant error cases using [project checks](../../references/verification.md).

## Postman coverage for a new backend

- Save Postman Collection v2.1 JSON under `postman/collections/` or the project's established location. Inventory controller mappings and compare them with OpenAPI when available. Cover every operation and distinct request variant with runnable requests for success and applicable validation, missing-resource, conflict, and access-control cases. Use representative requests for shared HTTP errors.
- Assert status, headers and response fields that are part of the contract. Verify persisted effects with follow-up reads when relevant, including rollback after rejected writes and visibility after deletion. For validation errors, assert field paths and nonempty messages without depending on their order or exact wording.
- Create fixtures through the API where possible. Capture generated IDs, use unique values for fields with uniqueness constraints, and clean up only records created by the run in dependency order. Parameterize the base URL. If authentication requires dedicated identities, provide a separate collection or folder with documented test roles and ownership cases. Supply credentials and tokens through local environment variables.
- When a test needs fixture records before its first request, follow [Initial test data](../change-persistence/SKILL.md#initial-test-data).
- Document import instructions, run order, prerequisites, and required variables in the generated service's README. Run the collections using the [Postman verification procedure](../../references/verification.md#postman-verification) and report any cases that require a different test harness.
