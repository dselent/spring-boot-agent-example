# Deliver a change

Use for work that spans HTTP, business behavior, or persistence. Read the [project guide](../../AGENTS.md) and use the [plan template](../templates/implementation-plan.md) if decisions or checkpoints need to be recorded.

1. Define acceptance criteria and compatibility constraints. Inspect the working tree for existing changes.
2. Trace the affected behavior using [implementation conventions](../references/implementation.md) and the relevant skill in the [agent index](../INDEX.md).
3. Change affected callers, contracts, and storage together where required.
4. Run the relevant [checks](../references/verification.md). For mutations, verify the response and stored state where applicable.
5. Review the diff, reconcile affected guidance, and report results and unresolved decisions.
