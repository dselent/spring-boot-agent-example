---
name: extend-rest-api
description: Scaffold a Spring Boot REST backend from an empty module using the Shopping API package and service design, or extend its HTTP operations, DTOs, mappers and Postman coverage.
---

# Extend the REST API

For an empty target, use the [package tree and worked PUT](assets/package-design.md) bundled with this skill. Copy the whole `extend-rest-api` directory when reusing the skill on its own. The example covers the structure and design independently of the Shopping checkout. For an exact runnable copy of Shopping, use the reference checkout's `reproduce-shopping-api` skill.

1. Identify the requested inputs, success and error responses, and compatibility requirements. Choose the base package, application name, independently exposed resources and owned child types. Place the Boot application at the scan root. Use the package tree to place each type, including SQL or security components when those features apply.
2. Implement one resource through its controller, application service interface and implementation, domain service interface and transactional implementation, and repository. Use separate request and response mappers in `mapper.dtodomain` and the entity mapper in `mapper.domainentity`. Follow the worked PUT for validation, ID handling and the types that cross each boundary. For an existing project, trace the same path through a local operation.
3. Add the other requested resources in the same layer packages. Update validation, OpenAPI and executable Postman requests and assertions together. For a new backend, deliver an importable collection.
4. Check the actual package declarations and trace a generated endpoint using the last section of the package guide. Run `./gradlew build javadoc` or `.\gradlew.bat build javadoc` from the project root for the reference build layout. Verify success, invalid input and relevant error cases through HTTP.

In a project using the full starter, the [architecture notes](../../knowledge/architecture.md) and [implementation conventions](../../references/implementation.md) record local decisions and examples as the codebase grows.

## Postman coverage for a new backend

- Save Postman Collection v2.1 JSON under `postman/collections/` or the project's established location. Inventory controller mappings and compare them with OpenAPI when available. Cover every operation and distinct request variant with runnable requests for success and applicable validation, missing-resource, conflict, and access-control cases. Use representative requests for shared HTTP errors.
- Assert status, headers and response fields that are part of the contract. Verify persisted effects with follow-up reads when relevant, including rollback after rejected writes and visibility after deletion. For validation errors, assert field paths and nonempty messages without depending on their order or exact wording.
- Create fixtures through the API where possible. Capture generated IDs, use unique values for fields with uniqueness constraints, and clean up only records created by the run in dependency order. Parameterize the base URL. If authentication requires dedicated identities, provide a separate collection or folder with documented test roles and ownership cases. Supply credentials and tokens through local environment variables.
- When a test needs fixture records before its first request, seed them in the disposable local database. The full starter includes the [initial test data procedure](../change-persistence/SKILL.md#initial-test-data).
- Document import instructions, run order, prerequisites, and required variables in the generated service's README. Run the collections in order with the Postman Collection Runner or Newman and report any cases that require a different test harness. In the full starter, see the [Postman verification procedure](../../references/verification.md#postman-verification).
