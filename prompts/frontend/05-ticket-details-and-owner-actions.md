# Build shared detail, edit and delete

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Build My Tickets and ticket creation](../frontend/04-user-list-and-create.md)

## Task

Show ticket fields and a role-aware return link. Show edit/delete controls for the owner while OPEN. Prefill the edit form with only title, description and category. Confirm delete and return to My Tickets after success. On 409 refresh ticket state and show the changed eligibility. Reserve space for conversation, activity and admin controls.

## Acceptance checks

An owner can edit and delete an OPEN ticket. An inaccessible URL shows one safe 404. Refreshing on a 409 updates the allowed controls and retains any valid unsaved input where appropriate.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
