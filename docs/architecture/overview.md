# Architecture Overview

CodeArena is a Spring Boot modular monolith with independent judging infrastructure planned as a separate worker process. The application owns domain APIs and persistent business records; PostgreSQL is the primary store, Redis provides distributed temporary state, and RabbitMQ transports judging jobs and asynchronous events.

## Boundaries

- Identity and users handle accounts and profiles.
- Problems owns problem lifecycle and test cases.
- Contests owns scheduling, participation, and scoring configuration.
- Submissions owns submission records and lifecycle.
- Judging orchestrates asynchronous evaluation and persists outcomes.
- Leaderboard calculates and exposes rankings.
- Community owns discussions, hints, and solutions.
- Administration owns moderation and auditable administrative actions.

Shared Spring Security configuration protects the application boundary. The domain modules and their resource-specific authorization policies are planned and not yet implemented.
