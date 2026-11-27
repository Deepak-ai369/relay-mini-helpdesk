# Create the PostgreSQL schema

Read [README](../../README.md), [design](../../DESIGN.md) and the [API contract](../../docs/API-CONTRACT.md). Work in the project root and implement the task described here. Keep the code simple enough to explain during the demo.

**Dependencies** — [Set up the project](../setup/01-foundation.md)

## Task

Add Flyway migrations and JPA models for users, tickets, comments and ticket_activity. Add the foreign keys, unique normalized email, enum constraints, timestamps, ticket version and query indexes described in DESIGN.md. Configure schema validation on startup.

## Acceptance checks

Migration succeeds on a clean test database. Duplicate email and invalid foreign keys fail. Document how to use an isolated database for tests.

Report files changed, commands run, actual verification results and any open issue. Give one sentence I can use to explain this piece to the evaluator.
