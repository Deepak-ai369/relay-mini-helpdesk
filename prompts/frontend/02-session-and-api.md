# Connect React to the REST API

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Build the React shell](../frontend/01-shell.md), [Implement registration and login](../backend/02-authentication.md)

## Task

Implement one Fetch wrapper for /api/v1 with bearer headers, JSON errors, 204 handling and cancellation. Create the in-memory session provider, sign-out and role-aware route guards. Keep ticket detail available to both roles and leave access enforcement to the server.

## Acceptance checks

Unauthenticated visitors reach login, users cannot open the admin queue, sign-out clears view data and expired credentials return the browser to sign-in.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
