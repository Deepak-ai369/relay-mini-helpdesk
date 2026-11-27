# Implement registration and login

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Create the PostgreSQL schema](../backend/01-database.md)

## Task

Implement the auth endpoints, password validation and BCrypt, short-lived JWT issuance and verification, and shared 400/401/403/409 error handling. Store signing material externally. Add an explicit admin provisioning command with a safe repeat-run behavior and externally supplied credentials.

## Acceptance checks

A public registration yields USER and rejects a role field. Duplicate email gets 409. Invalid login or expired JWT gets 401. The operator-provisioned account can authenticate as ADMIN. Responses and logs avoid password material.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
