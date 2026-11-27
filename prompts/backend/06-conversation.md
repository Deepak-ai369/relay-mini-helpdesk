# Implement comments and activity reads

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Implement administrator ticket management](../backend/05-admin-queue.md)

## Task

Implement comment and activity endpoints. Reuse scoped ticket lookup for owner/admin reads and coordinate comment creation with concurrent status or delete changes. Link comment to the logged-in author and publish COMMENT_ADDED transactionally. Return ordered DTOs with display names.

## Acceptance checks

Owner and admin can reply on eligible tickets. A different user gets 404 and a resolved-ticket write returns 409. A successful comment has one event and messages remain readable after resolution.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
