# System Design

## Runtime Components

- Spring Boot application: Web API, domain modules, persistence, and authentication.
- PostgreSQL: authoritative business data.
- Redis: distributed rate-limit state and performance-sensitive temporary state.
- RabbitMQ: judging and asynchronous event delivery.
- Judging workers: independent, isolated execution environments for untrusted Java submissions.

## Submission Flow

1. The API validates and persists a submission.
2. The submission service publishes a judging job.
3. A worker compiles and executes the submission in an isolated environment.
4. The worker reports a result.
5. The submission and judging records are updated.
6. Contest and leaderboard projections are updated as required.

## Deployment

Docker Compose provides local PostgreSQL, Redis, and RabbitMQ services. The Spring application uses environment variables with local development defaults.

