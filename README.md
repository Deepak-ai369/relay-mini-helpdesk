# Relay Helpdesk

Open http://localhost:8080 to register a user and start a ticket. A user can edit or delete an open ticket and reply until it is resolved. The admin queue supports status and priority filters, replies, priority changes, resolution and reopening.

## Run in IntelliJ

Open backend/pom.xml as a Maven project and run com.helpdesk.HelpdeskApplication. Alternatively, from backend in PowerShell run .\mvnw.cmd spring-boot:run. Use .\mvnw.cmd test for the Spring startup test or .\mvnw.cmd package to build the executable jar. The project targets Java 21 and was run with JDK 26. Start only one instance on port 8080.

This machine uses a separate loopback PostgreSQL cluster on port 55432. If the database has stopped, run the following in PowerShell.

    & D:\postgresql\bin\pg_ctl.exe -D E:\mini-helpdesk-local\data -l E:\mini-helpdesk-local\postgres.log -o "-p 55432 -h localhost" -w start

Sign in as admin@helpdesk.local with the helpdesk.admin-password value in E:\mini-helpdesk-local\settings.properties. This private file also supplies the database and signing settings. Keep it outside the shared source.

## On another machine

Provide an empty PostgreSQL database and a login with permission to create tables in it. Supply SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD, HELPDESK_KEY (at least 32 random bytes represented as text) and HELPDESK_ADMIN_PASSWORD as environment variables. Run the Maven command above. Spring runs schema.sql and provisions the admin on first startup. Later starts preserve data. The React browser assets ship with the app.

## Explain the implementation

- Auth.java registers users, hashes passwords using BCrypt, signs one-hour JWTs and verifies the bearer token. React keeps the session in memory. Refresh requires login.
- TicketApi.java handles ticket access and changes through Spring JDBC and parameterized SQL. Ticket row locks serialize edits, status changes, deletion and comments. Spring transactions and the synchronous ActivityLog listener keep ticket changes and history together.
- schema.sql defines users, tickets, comments and ticket_activity with foreign keys. A ticket belongs to one user. Each comment or activity row references its ticket and author. Soft deletion hides the ticket while retaining its history.
- static/app.js implements React views. Spring serves these views and the API from the same origin. The app uses locally bundled React and HTM, so the browser needs no CDN or Node installation.

See [API documentation](docs/API.md), [verification](PROGRESS.md), [original prompts](prompts/README.md) and the [evaluation guide](docs/EVALUATOR-WALKTHROUGH.md). The original design and API contract are planning references. The implementation uses JDBC, SQL initialization, row locks and in-page navigation.

## Submission status

The app runs locally. The assignment specifies Node.js and Express for the backend. This Java version needs evaluator acceptance for that substitution. A public GitHub repository and a live deployment are pending.
