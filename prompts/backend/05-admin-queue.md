# Implement administrator ticket management

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Implement owner ticket CRUD](../backend/04-user-tickets.md)

## Task

Implement the admin list and the two update endpoints. Validate and combine status/priority filters. Check transitions, maintain resolved_at and publish status, resolution and priority activity in the same transaction. Map optimistic lock conflicts to 409.

## Acceptance checks

An admin sees two users' tickets and can filter with either filter or both. A USER gets 403 on admin endpoints. Invalid jumps get 409. Resolution records both events and duplicate no-op updates create zero extra rows.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
