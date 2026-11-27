# Implemented API

All routes below use /api/v1. Send JSON and an Authorization bearer token except on health, register and login. User mutations derive identity from the token.

| Method and path | Input | Result |
|---|---|---|
| GET /health | Public | 200 status UP |
| POST /auth/register | name, email, password | 201 id, name, role |
| POST /auth/login | email, password | 200 accessToken, tokenType, expiresInSeconds and user |
| GET /tickets | USER | Own active tickets |
| POST /tickets | USER with title, description, category, optional priority | 201 ticket |
| GET /tickets/{id} | Owner or admin | Ticket |
| PATCH /tickets/{id} | Open ticket owner, subset of title, description, category | Updated ticket |
| DELETE /tickets/{id} | Open ticket owner | 204 |
| GET /admin/tickets | ADMIN, optional status and priority query parameters | Filtered ticket array |
| PATCH /admin/tickets/{id}/priority | ADMIN, priority | Updated ticket |
| PATCH /admin/tickets/{id}/status | ADMIN, status | Updated ticket |
| GET /tickets/{id}/comments | Owner or admin | Chronological comments |
| POST /tickets/{id}/comments | Owner or admin on unresolved ticket, body | 201 comment |
| GET /tickets/{id}/activity | Owner or admin | Chronological activity |

Ticket responses include id, owner_id, owner display name, title, description, category, priority, status, deleted, created_at, updated_at and resolved_at. Comments include id, body, author and created_at. Activity includes id, event_type, detail, actor and created_at. Timestamps use the database values serialized by Spring.

Categories are GENERAL, ACCOUNT, TECHNICAL and BILLING. Priorities are LOW, MEDIUM and HIGH. Status moves OPEN → IN_PROGRESS → RESOLVED → OPEN. Repeating a status is a no-op. Typical errors are 400 for validation, 401 for authentication, 403 for role, 404 for inaccessible tickets and 409 for state conflicts.
