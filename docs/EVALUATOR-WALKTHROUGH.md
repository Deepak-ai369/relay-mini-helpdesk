# Evaluator walkthrough

## Five-minute demo

1. Register and log in as a User. Create **Cannot access my account** in ACCOUNT. Show OPEN and the default MEDIUM priority in My Tickets.
2. Edit the description and add a comment. As a second User, open the first User's ticket URL and show the safe 404.
3. Sign in as Admin in a separate browser profile. Filter the queue by OPEN and MEDIUM. Open the ticket, set HIGH priority, move it to IN_PROGRESS and reply.
4. Move the ticket to RESOLVED. Point out the status-change and resolution entries in Activity. Reload the view as the original User, sign back in if needed and show the new status and Admin reply.
5. Create and delete a disposable OPEN ticket as the owner. Show that it disappears from the list. Open the API docs, database model and actual verification results.

## Questions to rehearse

| Question | Answer to explain using the code |
|---|---|
| Where does a request go? | React sends JSON. Security authenticates, the controller handles HTTP, the service applies rules, and the repository accesses PostgreSQL. |
| What does JWT prove? | A valid signed token identifies the caller. Server-side role and ticket ownership checks decide what that caller may access. |
| Why PostgreSQL? | Foreign keys express who owns a ticket and who wrote each comment. Transactions keep a mutation and its activity rows together. |
| What happens on resolution? | A service updates status and publishes two typed events. A Spring listener writes history within the same transaction. |
| What happens with competing writes? | Explain how the ticket version detects a conflict and how the app recovers from a 409. |
| Why Java? | Explain why you chose it and show the evaluator's approval for Spring Boot if granted. |
| What did you keep simple? | A single service and database, an activity log as the event action, and a short-lived browser session that requires re-login on refresh. |
