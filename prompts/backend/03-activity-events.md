# Build the ticket activity listener

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Implement registration and login](../backend/02-authentication.md)

## Task

Define the ticket event types in DESIGN.md and a synchronous Spring listener that inserts safe ticket_activity rows as part of the calling transaction. Include ticket and actor IDs and optional status or priority change values. Ticket services will call the publisher in the following prompts.

## Acceptance checks

A committed test transaction persists an event row. A rolled-back test transaction leaves zero additional rows. Invalid or sensitive payload fields stay out of activity.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
