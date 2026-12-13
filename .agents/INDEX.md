# Agent resources

Start with the [root guide](../AGENTS.md). Use the task routes below and load only the supporting material the task needs.

| Task | Start here | Then consult |
| --- | --- | --- |
| Recreate this Shopping API in another directory | [Reproduce the Shopping API](skills/reproduce-shopping-api/SKILL.md) | [Verification commands](references/verification.md) |
| Reconstruct the Java package and resource layout | [Shopping package inventory and worked paths](skills/reproduce-shopping-api/assets/package-design.md) | [Portable starter for a different domain](../spring-boot-agent-starter/.agents/skills/extend-rest-api/SKILL.md) |
| Understand the module and its boundaries | [Project knowledge](knowledge/INDEX.md) | [Implementation conventions](references/implementation.md) for source examples |
| Create a custom exception | [Custom exceptions](skills/extend-rest-api/SKILL.md#custom-exceptions) | [ResourceNotFoundException](../src/main/java/org/example/shopping/exception/ResourceNotFoundException.java) |
| Change shared HTTP error handling | [Extend the REST API](skills/extend-rest-api/SKILL.md) | [Controller advice](references/implementation.md#controller-advice) and [HTTP error checks](references/verification.md#http-error-checks) |
| Reproduce or verify controller and console logging | [Investigate and verify](skills/investigate-and-verify/SKILL.md) | [Controller advice logging](references/implementation.md#controller-advice-logging) and [Logging checks](references/verification.md#logging-checks) |
| Add or change a REST operation | [Extend the REST API](skills/extend-rest-api/SKILL.md) | [Deliver a change](workflows/deliver-change.md) for cross-layer work |
| Change persistence or a custom SQL query | [Change persistence](skills/change-persistence/SKILL.md) | [Data and rules](knowledge/data-and-rules.md) |
| Seed a fresh local database for testing | [Initial test data](skills/change-persistence/SKILL.md#initial-test-data) | [Local setup](../README.md#run-locally) |
| Diagnose or verify a change | [Investigate and verify](skills/investigate-and-verify/SKILL.md) | [Verification commands](references/verification.md) |
| Plan a multi-stage change | [Delivery workflow](workflows/deliver-change.md) | [Implementation plan template](templates/implementation-plan.md) |
| Review layering and database choices | [Architecture decisions](../docs/adr/README.md) | [Architecture and stack](knowledge/architecture.md) |
| Change runtime settings, security, or deployment | [Runtime and limits](knowledge/runtime-and-limits.md) | [Technical references](references/INDEX.md) |

The implementation reference and the [core](../postman/collections/Shopping%20API.postman_collection.json) and [secure](../postman/collections/Shopping%20API%20Secure%20Profile.postman_collection.json) Postman collections provide live examples. The verification reference routes to existing Gradle, Compose and Postman tooling. This module uses a shared delivery workflow. Invoke a skill by linking its `SKILL.md` or naming the indexed skill in the task if your platform does not discover it automatically. Skill metadata follows the [Agent Skills specification](https://agentskills.io/specification).
