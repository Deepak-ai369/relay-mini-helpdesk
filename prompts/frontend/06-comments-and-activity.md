# Build the conversation and activity sections

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Build shared detail, edit and delete](../frontend/05-ticket-details-and-owner-actions.md), [Implement comments and activity reads](../backend/06-conversation.md)

## Task

Use the shared ticket detail to load comments and activity separately. Show chronological author, timestamp and body, and map event names to human-readable activity. Submit a comment while OPEN or IN_PROGRESS, then refresh both sections. Render stored content as text and keep the typed comment if submission fails.

## Acceptance checks

Owner and admin see the same thread. Resolved tickets show existing messages without a reply form. Posting a reply adds a message and a matching history entry.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
