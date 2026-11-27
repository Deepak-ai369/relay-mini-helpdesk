# Implement owner ticket CRUD

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Build the ticket activity listener](../backend/03-activity-events.md)

## Task

Implement POST and GET /tickets plus GET, PATCH and DELETE /tickets/{id}. Scope lookup by actor, include admin access for the detail read, and enforce OPEN-only owner edit and soft-delete rules. Use input DTOs and optimistic locking. Publish create, update and delete events after applying a real change.

## Acceptance checks

Owner CRUD works. A second user gets 404 on detail, edit and delete. The API rejects fields such as status and owner on owner edits. Non-OPEN mutations return 409 and deleted tickets vanish from lists.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
