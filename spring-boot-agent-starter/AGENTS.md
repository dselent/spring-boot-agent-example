# Spring Boot REST API agent guide

Start a new module with the [REST API skill](.agents/skills/extend-rest-api/SKILL.md). Its [package tree and worked PUT](.agents/skills/extend-rest-api/assets/package-design.md) give the paths, type names, dependencies and method contracts for the first resource. Use the [agent index](.agents/INDEX.md) for persistence work, verification and changes to an existing service.

- Place the application class at the base package and group resources by layer underneath it. A controller calls a `service.application` interface. Its implementation in `service.application.impl` injects separate DTO request and response mappers and calls a `service.domain` interface.
- Put business rules, relationship resolution and the transaction in `service.domain.impl`. Write methods take domain inputs and a separate target ID on update. Use repositories there and map entities to domain results before returning. Keep API records in `dto`, domain values in `domain` and JPA classes in `entity`.
- Base agent guidance on executable source, configuration, and verified behavior. Preserve applicable Javadoc contracts. Treat implementation comments and commented-out snippets as optional context.
- Preserve unrelated work. Use local or disposable test data and keep credentials out of logs and reports.
- Record changes to contracts, runtime settings, and project guidance together.
- For the reference Gradle module, run `./gradlew build javadoc` or `.\gradlew.bat build javadoc` from the module root. Report results, skipped checks, and unresolved decisions.

To adopt the full starter, copy this file and its sibling `.agents/` directory to the new project root. Record the chosen base package and resources in the architecture notes. Fill in project-specific runtime, data and verification details and link the first implemented resource as the local example. Use the plan template for changes that cross boundaries or require compatibility decisions.
