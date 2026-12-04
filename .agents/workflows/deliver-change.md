# Deliver a change

Use for work that spans HTTP contracts, domain behavior, and persistence. Before editing, read the [root guide](../../AGENTS.md), identify the requested outcome and compatibility constraints, and inspect the affected source and working tree.

| Phase | Action and checkpoint |
| --- | --- |
| Scope | Read [architecture](../knowledge/architecture.md) and the targeted [technical reference](../references/INDEX.md). Use the [plan template](../templates/implementation-plan.md) if the task needs persistent decisions or staged verification. Identify any dependency, security, or database operation requiring approval. |
| Trace | Establish the existing behavior from code and a reproducer when available. Read [data and rules](../knowledge/data-and-rules.md) before touching orders or persisted fields. Identify the acceptance criteria before editing. |
| Implement | Apply [Extend the REST API](../skills/extend-rest-api/SKILL.md) for HTTP work and [Change persistence](../skills/change-persistence/SKILL.md) for storage work. Agree on compatibility before the database step. Keep the final change coherent through all affected callers. |
| Verify | Apply [Investigate and verify](../skills/investigate-and-verify/SKILL.md) after the change builds. Check the API and state together for mutations. Record any unavailable prerequisite and the coverage gap it leaves. |
| Review | Inspect the diff for scope and architectural boundaries. Reconcile contracts, Javadoc, and agent guidance where affected. Report the applied change, verification, and open decisions. |

Completion requires a scoped change, satisfied acceptance criteria or a clearly reported blocker, and enough verification evidence for another developer to reproduce the result.
