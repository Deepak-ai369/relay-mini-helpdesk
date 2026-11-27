# Verification

- Maven startup test passed against local PostgreSQL.
- Chrome at a 390 × 844 viewport passed registration, login, ticket creation and editing, user comment, admin filter, priority change, admin reply and resolution. The resolution history appeared in the UI.
- HTTP checks verified that a second user receives 404 for another user's ticket, comments and activity, and 403 for the admin queue. Owner deletion returned 204 and reading the deleted ticket returned 404.
- The local verification created sample accounts and tickets.
- Public hosting, GitHub publication and evaluator approval for the Java substitution are pending.
