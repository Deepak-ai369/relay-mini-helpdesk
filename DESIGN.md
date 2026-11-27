# Proposed design

## Business rules

| Rule | Behavior |
|---|---|
| Roles | USER and ADMIN. Public registrations always create USER. Provision ADMIN separately with operator-supplied credentials. |
| Category | TECHNICAL, ACCOUNT, BILLING, GENERAL. |
| Priority | LOW, MEDIUM, HIGH. Defaults to MEDIUM on creation. Only an admin can change it afterward. |
| Status | New tickets start OPEN. Admin moves OPEN → IN_PROGRESS → RESOLVED and may reopen RESOLVED → OPEN. Repeating an identical status or priority returns the ticket without generating an event. Other transitions return 409. |
| Scope | User sees only their own tickets. Admin sees all non-deleted tickets. Apply this scope to details, comments and activity. Missing, deleted and inaccessible tickets return 404. |
| Edit and delete | Owner may edit title, description and category or soft-delete while OPEN. Hide deleted tickets from normal queries and keep their history. |
| Conversation | Owner and admin can comment on OPEN or IN_PROGRESS tickets. Resolved tickets remain readable and become writable on reopening. |
| Validation | Trim text other than passwords, normalize email, reject unknown mutation fields and enforce the API contract. Derive role, ownership, author and initial status on the server. |

## PostgreSQL model

Use identity IDs, UTC timestamps, foreign keys and string enums with database checks. Flyway owns schema changes. Index tickets for owner lists and admin filters, and comments and activity by ticket and chronological order.

| Table | Columns and relations |
|---|---|
| users | id, name, normalized unique email, password_hash, role, created_at |
| tickets | id, owner_id → users.id, title, description, category, priority, status, version, created_at, updated_at, resolved_at nullable, deleted_at nullable |
| comments | id, ticket_id → tickets.id, author_id → users.id, body, created_at |
| ticket_activity | id, ticket_id → tickets.id, actor_id → users.id, event_type, optional field_name/old_value/new_value, created_at |

Use explicit response DTOs. Never serialize the password hash. Use optimistic locking for competing ticket updates and map conflicts to 409. Coordinate comment creation with state changes and deletion using a ticket lock or version check in the transaction.

## JWT

Hash passwords with BCrypt. Sign short-lived access tokens using environment-supplied key material and verify signature, issuer and expiry. Use the Authorization bearer header. The UI holds JWT and user summary in memory and clears them on logout or 401. Reload requires signing in again. Client logout clears browser state, and previously issued tokens expire normally. Keep live traffic on HTTPS and keep secrets out of code and logs.

## Events

Publish typed TICKET_CREATED, TICKET_UPDATED, STATUS_CHANGED, COMMENT_ADDED, TICKET_RESOLVED and TICKET_DELETED events. A synchronous Spring listener writes safe activity rows in the same transaction. A rollback removes both the attempted change and its activity. A priority change uses TICKET_UPDATED with priority metadata. Resolving emits STATUS_CHANGED and TICKET_RESOLVED, sets resolved_at and makes the conversation read-only. Reopening clears resolved_at. Record comment text in the comments table.
