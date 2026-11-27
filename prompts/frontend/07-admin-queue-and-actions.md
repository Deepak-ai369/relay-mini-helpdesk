# Build the admin queue and ticket controls

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Build the conversation and activity sections](../frontend/06-comments-and-activity.md), [Implement administrator ticket management](../backend/05-admin-queue.md)

## Task

Show all active tickets with owner, status and priority. Offer clearable status and priority filters and preserve them when returning from details. Add admin status and priority controls to the shared details page. Use separate requests for each action, refresh details/history and show conflicts.

## Acceptance checks

Admin can filter, reply, reprioritize and resolve. The user view reflects the changes after refetch. A USER cannot reach the queue or invoke its API.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
