# Build sign-up and login

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Connect React to the REST API](../frontend/02-session-and-api.md)

## Task

Build and connect the two auth forms. Put visible labels and error text beside inputs. Use API validation and display duplicate-email and generic invalid-login messages. Prevent double submission. Redirect registration to login and login to the role's ticket list.

## Acceptance checks

Register then log in as USER, and log in with an operator-provisioned ADMIN. Confirm both role redirects, bad credentials, keyboard submission and no role selection during sign-up.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
