---
name: investigate-and-verify
description: Reproduce Spring Boot failures and verify fixes or refactors with scoped build, runtime, and contract checks.
---

# Investigate and verify

Read [runtime and limits](../../knowledge/runtime-and-limits.md) and [verification](../../references/verification.md).

For a generated project, compare the packages with the starter's [worked resource](../extend-rest-api/assets/package-design.md). Inspect the first write and its return path. Check which service owns the transaction, where the entity becomes a domain value, and where that value becomes a response DTO.

1. Record expected and observed behavior, the command or entry point, and relevant local configuration without collecting secrets.
2. Reproduce with the smallest local case and trace the first mismatch to code, data, or environment.
3. If a fix is requested, repeat the original case and relevant boundary cases.
4. Report evidence for the cause, checks that passed or failed, and any checks you could not run.
