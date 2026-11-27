# Implementation prompts

Read [README](../README.md), [requirements](../REQUIREMENTS.md), [design](../DESIGN.md) and [API contract](../docs/API-CONTRACT.md). Each file is a ready-to-use prompt. Open the project folder in your coding agent and give it the file for the task you want. Complete the listed dependencies before starting a prompt. Setup comes first. Frontend shell work can overlap backend work after setup.

The Java substitution is pending evaluator approval for assignment submission.

## Setup

- [Set up the project](setup/01-foundation.md)

## Java backend

- [Create the PostgreSQL schema](backend/01-database.md)
- [Implement registration and login](backend/02-authentication.md)
- [Build the ticket activity listener](backend/03-activity-events.md)
- [Implement owner ticket CRUD](backend/04-user-tickets.md)
- [Implement administrator ticket management](backend/05-admin-queue.md)
- [Implement comments and activity reads](backend/06-conversation.md)

## React frontend

- [Build the React shell](frontend/01-shell.md)
- [Connect React to the REST API](frontend/02-session-and-api.md)
- [Build sign-up and login](frontend/03-authentication-forms.md)
- [Build My Tickets and ticket creation](frontend/04-user-list-and-create.md)
- [Build shared detail, edit and delete](frontend/05-ticket-details-and-owner-actions.md)
- [Build the conversation and activity sections](frontend/06-comments-and-activity.md)
- [Build the admin queue and ticket controls](frontend/07-admin-queue-and-actions.md)
- [Check the frontend at narrow and wide sizes](frontend/08-usability-check.md)

## Verification and submission

- [Verify the end-to-end app](delivery/01-verify.md)
- [Write the submission documentation](delivery/02-document.md)
- [Prepare and verify the live submission](delivery/03-release.md)
