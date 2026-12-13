# Shopping API agent guide

This single Gradle module is a reusable Java shopping API example for users, products, orders, and line items. It targets Java 17 and uses Spring Boot, PostgreSQL, JPA, named JDBC queries, MapStruct, Lombok, and springdoc. Versions live in the [Gradle catalog](gradle/libs.versions.toml).

## Find context before editing

1. Open the [agent index](.agents/INDEX.md) and select the skill or workflow for the task.
2. Read the selected skill and its relevant knowledge and technical references before making changes that depend on them. Follow their links into representative production code.
3. Use the planning template for changes that span multiple boundaries or need a compatibility decision. Use the linked live code and Postman collection as examples.

When recreating this project, follow [Reproduce the Shopping API](.agents/skills/reproduce-shopping-api/SKILL.md). When generating a Spring Boot REST backend with a different domain or contract, follow the [starter REST API skill](spring-boot-agent-starter/.agents/skills/extend-rest-api/SKILL.md). Use the [core collection](postman/collections/Shopping%20API.postman_collection.json) and [secure profile collection](postman/collections/Shopping%20API%20Secure%20Profile.postman_collection.json) as examples of how to organize executable tests around the new service's contract.

Ground reusable guidance in executable source, configuration, and verified behavior. Preserve applicable Javadoc contracts. Treat implementation comments, comment banners, and commented-out snippets as optional context.

## Package design

Place `ShoppingApplication` at the scan root, `src/main/java/org/example/shopping/`. Group resources by layer. User, Product and Order each have types in the shared packages below. Order owns its item types. Use the [Shopping package inventory](.agents/skills/reproduce-shopping-api/assets/package-design.md) for every concrete package and class, including shared configuration and the JDBC summary path.

- `controller` validates the HTTP request and calls an interface in `service.application`. Public API records live in `dto.request.post`, `dto.request.put` and `dto.response`, with shared nested inputs in `dto.request`.
- `service.application.impl` uses the request and response mappers in `mapper.dtodomain` and delegates to an interface in `service.domain`. Inputs and results crossing that interface use types from `domain`.
- `service.domain.impl` owns the transaction, resolves relationships and calls `repository`. It maps JPA types from `entity` with `mapper.domainentity` before returning. A named JDBC read uses an `extractor` row mapper to return a domain projection.

For a different domain, substitute the new base package and resource names using the starter's [portable package tree and worked update](spring-boot-agent-starter/.agents/skills/extend-rest-api/assets/package-design.md). Its examples can be used in an empty repository. The [Shopping Java sources](src/main/java/org/example/shopping) and [resources](src/main/resources) show the corresponding implementation here.

## Mapper conventions

- In [mapper.dtodomain](src/main/java/org/example/shopping/mapper/dtodomain), use one-way MapStruct interfaces per resource. `<Resource>RequestMapper.toDomain` maps create and update DTOs, including nested request DTOs, to domain objects. `<Resource>ResponseMapper.toResponseDto` maps domain results to response DTOs. Application services inject the two mappers separately.
- Domain services accept domain objects for writes and take the update ID separately. Keep generated fields out of request mappings and preserve nullable values when they carry update semantics. Use the [order request mapper](src/main/java/org/example/shopping/mapper/dtodomain/OrderRequestMapper.java) and [user request mapper](src/main/java/org/example/shopping/mapper/dtodomain/UserRequestMapper.java) as examples.
- Declare Spring MapStruct mappers with `unmappedTargetPolicy = ReportingPolicy.ERROR`. Perform entity-to-domain mapping, relationship resolution, and price capture inside the domain service transaction.

## Guardrails

- Keep DTOs at the API boundary and persistence entities inside the domain service transaction. Preserve order atomicity, captured prices, and existing API and database contracts unless an authorized change explicitly alters them.
- Use isolated local data. Never disclose credentials or JWTs, access or modify production resources without authorization, bypass authorization, or perform destructive database operations without approval.
- Preserve unrelated and uncommitted work. Avoid destructive Git operations. Obtain authorization for commits, pushes, new dependencies, or architecture changes. Never suppress a test or validation failure to pass a check.
- Treat these as working instructions. The runtime and build enforce only what their configuration implements. Report assumptions, contract changes, and unresolved questions rather than inventing business rules.

## Build and finish

From the root, run `./gradlew build javadoc` on POSIX or `.\gradlew.bat build javadoc` on Windows. The [verification reference](.agents/references/verification.md) covers database and HTTP checks. Start locally with the [README](README.md).

Before finishing, review the changed paths, run the checks relevant to the change, and report results and any checks you could not run. Update linked knowledge, OpenAPI annotations, or the Postman collection when their facts or contracts change. Keep documentation close to its source and update discovery indexes when moving resources.
