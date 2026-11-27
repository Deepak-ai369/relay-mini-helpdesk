# Planned REST API

Base path /api/v1. Use JSON objects and arrays for successful responses and an empty 204 for delete. Errors contain code, message and optional fieldErrors. Return 400 for invalid input, 401 for unauthenticated calls, 403 for wrong role, 404 for missing/deleted/inaccessible tickets, and 409 for duplicate email, ineligible state and concurrency conflicts. Unexpected failures get a generic 500.

| Method and path | Access | Input and result |
|---|---|---|
| POST /auth/register | Public | name, email, password → 201 user |
| POST /auth/login | Public | email, password → 200 with accessToken, tokenType, expiresInSeconds, user |
| POST /tickets | USER | title, description, category, optional priority → 201 ticket |
| GET /tickets | USER | Own active tickets → 200 ticket array, newest first |
| GET /tickets/{id} | Owner or ADMIN | 200 ticket |
| PATCH /tickets/{id} | Owner, OPEN | One or more of title, description, category → 200 ticket |
| DELETE /tickets/{id} | Owner, OPEN | Soft-delete → 204 |
| GET /admin/tickets | ADMIN | Optional status and priority filters combine with AND → 200 ticket array, newest first |
| PATCH /admin/tickets/{id}/status | ADMIN | status → 200 ticket or 409 |
| PATCH /admin/tickets/{id}/priority | ADMIN | priority → 200 ticket |
| GET /tickets/{id}/comments | Owner or ADMIN | 200 comment array, oldest first |
| POST /tickets/{id}/comments | Owner or ADMIN, OPEN or IN_PROGRESS | body → 201 comment |
| GET /tickets/{id}/activity | Owner or ADMIN | 200 activity array, oldest first |

## Data shapes

- User summary has id, name, email and role. Owner, actor and author summaries have id and name.
- Ticket has id, title, description, category, priority, status, owner, createdAt, updatedAt and nullable resolvedAt.
- Comment has id, author, body and createdAt.
- Activity has id, eventType, actor, createdAt and optional fieldName, oldValue and newValue.
- IDs are positive integers. Timestamps use ISO 8601 UTC. Use IDs to break ties in timestamp ordering.

## Input limits

Name 2–100 characters, valid email up to 254 characters, password at least 12 characters and at most 72 UTF-8 bytes for BCrypt, title 5–150 characters, description 10–5,000 and comment 1–2,000. Trim display text and normalize email consistently. Preserve password exactly. Use the enum values in the [design](../DESIGN.md).
