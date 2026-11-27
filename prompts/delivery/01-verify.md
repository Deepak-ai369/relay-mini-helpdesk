# Verify the end-to-end app

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Check the frontend at narrow and wide sizes](../frontend/08-usability-check.md)

## Task

Run backend integration checks with isolated PostgreSQL and the production frontend build. Exercise the evaluator walkthrough against the actual running app. Cover second-user denial on details/comments/activity, USER denial on admin APIs, invalid lifecycle changes, rollback of writes and history, and expired authentication.

## Acceptance checks

Record actual commands, outcomes and any remaining failures in docs/verification.md. Fix in-scope regressions and rerun affected tests.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
