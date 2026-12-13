---
name: reproduce-shopping-api
description: Reconstruct the Shopping API package design from a portable inventory, or reproduce its runnable implementation, PostgreSQL setup, OpenAPI contract and Postman collections from the reference checkout.
---

# Reproduce the Shopping API

For the package design, start with the [Shopping package inventory and worked paths](assets/package-design.md) inside this skill. It includes the scan root, every top-level Java type, their package responsibilities, a transactional update, an aggregate and the JDBC projection. Carry the whole skill directory when reusing the inventory on its own.

For a backend with a different domain or contract, use the [starter REST skill](../../../spring-boot-agent-starter/.agents/skills/extend-rest-api/SKILL.md). For an exact runnable Shopping reproduction, use the reference artifacts and steps below.

1. Locate the reference checkout and an isolated target directory. Read the [project guide](../../../AGENTS.md), [architecture](../../knowledge/architecture.md), [data rules](../../knowledge/data-and-rules.md), and [runtime configuration](../../knowledge/runtime-and-limits.md). Use the [implementation references](../../references/implementation.md) to trace contracts through controllers, both service layers, and persistence. An exact reproduction requires access to the source and test artifacts.
2. Copy the executable artifacts listed below. Preserve package names, dependency versions, routes, schemas, and behavior unless the prompt requests a change. Apply any requested adaptations across source, configuration, contracts, and tests. PostgreSQL listens on container port 5432. A reusable project can also publish host port 5432. Keep the published host port and local JDBC template aligned.
3. Prepare local settings as described in the [README](../../../README.md#run-locally). Use a fresh disposable database for test fixtures. For secure checks use a disposable issuer with discovery metadata and a JWKS endpoint, and issue tokens for the documented [identities and audience](../../../README.md#postman-verification).
4. Run the Gradle build and Javadoc, compare all 16 shopping operations with live OpenAPI in both profiles, and run both Postman collections in order. Apply the [reproduction checks](../../references/verification.md#reproduction-checks). Compare target files with the reference and report requested differences and any unverified behavior.

## Artifacts to carry over

| Area | Reference files |
| --- | --- |
| Build | [settings.gradle](../../../settings.gradle), [build.gradle](../../../build.gradle), [version catalog](../../../gradle/libs.versions.toml), [Gradle wrapper directory](../../../gradle/wrapper), [gradlew](../../../gradlew), and [gradlew.bat](../../../gradlew.bat) |
| Application | [Java source tree](../../../src/main/java) and [resources](../../../src/main/resources), including runtime profiles, local template, schema, seed, and named summary SQL |
| Local database | [Compose](../../../compose.yaml), [PostgreSQL Dockerfile](../../../Dockerfile.postgres), and [its build-context ignore file](../../../Dockerfile.postgres.dockerignore) |
| HTTP tests | [Core collection](../../../postman/collections/Shopping%20API.postman_collection.json), [secure collection](../../../postman/collections/Shopping%20API%20Secure%20Profile.postman_collection.json), and [environment template](../../../postman/environments/New_Environment.postman_environment.json) |
| Project guidance | [README](../../../README.md), [license](../../../LICENSE), [ignore rules](../../../.gitignore), [Git attributes](../../../.gitattributes), [project docs](../../../docs), [AGENTS.md](../../../AGENTS.md), [agent resources](../../INDEX.md), and [starter](../../../spring-boot-agent-starter/.agents/INDEX.md) |

Copy the agent and starter directories when the target should support the same workflows. Preserve the POSIX Gradle launcher's executable bit. Exclude ignored local settings, Git metadata, IDE state, generated output, database volumes, real credentials and tokens, and workspace-specific Postman sync metadata. Preserve collection scripts, run order, variable names, and fixture setup and cleanup.
