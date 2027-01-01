# CodeArena

A competitive programming platform that encourages programmers to improve their problem-solving and programming skills through individual challenges, community participation, and organized programming competitions.

![Java](https://img.shields.io/badge/Java-21-blue.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-brightgreen.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-black.svg)
![Redis](https://img.shields.io/badge/Redis-7.4.2-red.svg)
![Docker](https://img.shields.io/badge/Docker-Use%20Compose-blue.svg)

## Features

The sections below describe the product scope in the SRS; they are not a claim that every feature is currently implemented. See the [implementation checklist](docs/implementation-checklist.md) for verified implementation status.

### Problem-Solving
- Browse and solve algorithmic and data-structure problems
- Submit code solutions for automated evaluation
- View detailed problem descriptions, constraints, and examples
- Track your progress and solve status
- Access hints and community discussions

### Competitive Programming
- Participate in scheduled programming contests
- ICPC-style scoring with penalty calculations
- Real-time leaderboard updates
- View contest rankings and their own performance

### Community Features
- Create and share your own programming challenges
- Comment on problems and participate in discussions
- Access solutions and explanations
- Community-friendly platform for problem authors and participants

### Admin Features
- Manage user accounts and moderation
- Review and approve user-generated challenges
- Create and manage contests
- Enforce platform policies

## Technology Stack

### Backend
- **Java 21** - Modern Java with record types, pattern matching, and virtual threads
- **Spring Boot 4.2.1** - Enterprise-grade application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database persistence
- **Spring Data Redis** - Caching and rate limiting

### Database & Storage
- **PostgreSQL 17** - Primary relational database
- **Redis 7.4.2** - Distributed caching and rate limiting

### Asynchronous Processing
- **RabbitMQ 4.0.5** - Message broker for asynchronous job processing
- **Flyway** - Database versioning and migrations

### Infrastructure & Deployment
- **Docker Compose** - Container orchestration with health checks

### Monitoring & Observability
- **Prometheus** - Metrics collection
- **Grafana** - Dashboard visualization
- **OpenTelemetry** - Distributed tracing

## Project Structure

```
code-arena/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── code/arena/            # Feature-first application packages
│   │   └── resources/
│   ├── test/
│   │   └── java/
│   ├── test/resources/
├── docs/
│   ├── specs.md                        # Software Requirements Specification
│   ├── implementation-checklist.md     # SRS requirement status
│   ├── domain-entity-outline.md        # Entity and layer outline
│   ├── architecture/                   # System design documentation
│   │   ├── overview.md
│   │   ├── system-design.md
│   │   └── modules/
│   ├── database/                       # Database schemas and relationships
│   ├── api/                            # API contracts and documentation
│   ├── development/                    # Setup and development guides
│   ├── decisions/                      # Architectural Decision Records
│   └── changelog.md                    # Project changelog
├── compose.yaml                        # Docker Compose configuration
├── pom.xml                             # Maven project configuration
└── README.md
```

## Key Capabilities

### Automated Judging System
- **Isolated Code Execution**: Submitted code runs in secure, isolated environments
- **Standard Input/Output**: Evaluates complete Java programs with stdin/stdout
- **Comprehensive Verdicts**: ACCEPTED, WRONG_ANSWER, COMPILATION_ERROR, TIME_LIMIT_EXCEEDED, MEMORY_LIMIT_EXCEEDED, RUNTIME_ERROR, INTERNAL_ERROR
- **Hidden Test Cases**: Maintains secure test case isolation
- **Execution Limits**: Enforces time and memory constraints

### Modular Architecture
The application follows a modular monolith pattern with clear boundaries:
- **Identity** - Authentication and account security
- **Users** - Profile management and user operations
- **Problems** - Problem lifecycle and management
- **Contests** - Contest creation and scheduling
- **Participation** - Contest registration and tracking
- **Submissions** - Submission records and lifecycle
- **Judging** - Judging orchestration and result handling
- **Leaderboard** - Ranking calculations and updates
- **Community** - Comments, hints, and solution sharing
- **Administration** - Moderation and admin operations
- **Notifications** - User-facing system notifications

## Current Status

Implemented: the Spring Boot foundation, PostgreSQL/Flyway-backed account persistence, account registration, session authentication/logout, CSRF bootstrap, email password recovery, shared Problem Details handling, scoped administration permission/audit persistence, authenticated user profiles, and the problem author/review/publication lifecycle. Judging integration, administration grant-management/moderation handlers, and the other domain runtime features remain planned. See the [implementation checklist](docs/implementation-checklist.md) for SRS status and [domain entity outline](docs/domain-entity-outline.md) for proposed boundaries and unresolved decisions.

The system follows these development phases:

- **Phase 1** - Requirements and Domain Modeling
- **Phase 2** - Project Foundation (PostgreSQL, Redis, RabbitMQ, Docker)
- **Phase 3** - Identity and Problem Management
- **Future** - Contest Management, Submission Management, Judging Infrastructure, Community Features

## 📋 Prerequisites

- **Java 21** or higher
- Maven 3.9+
- Docker and Docker Compose
- Git (for version control)

## 🔧 Quick Start

### 1. Clone the repository

```bash
git clone <repository-url>
cd CodeArena
```

### 2. Configure environment variables

Create a `.env` file in the project root:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```env
DB_NAME=codearena
DB_USER=codearena
DB_PASS=your_secure_password
POSTGRES_PORT=5432
REDIS_PORT=6379
RABBITMQ_PORT=5672
RABBITMQ_MANAGEMENT_PORT=15672
RABBITMQ_USER=codearena
RABBITMQ_PASSWORD=your_secure_password
```

### 3. Start infrastructure services

```bash
docker-compose up -d
```

This will start:
- PostgreSQL 17
- Redis 7.4.2
- RabbitMQ 4.0.5 (management UI on port 15672)

### 4. Run the application

```bash
mvn spring-boot:run
```

The application will be available at `http://localhost:8080`

## Testing

### Run all tests

```bash
mvn test
```

### Run with Testcontainers (integration tests)

```bash
mvn verify
```

## Documentation

- **[Software Requirements Specification (SRS)](docs/specs.md)** - Detailed requirements and features
- **[Implementation Checklist](docs/implementation-checklist.md)** - Completion status for all SRS requirements
- **[Architecture Overview](docs/architecture/overview.md)** - System architecture reference
- **[Database Schema](docs/database/schema.md)** - Database design and relationships
- **[API Contracts](docs/api/api-contracts.md)** - API specifications
- [Development Setup](docs/development/setup.md) - Development environment configuration
- [API Documentation](http://localhost:15672) - RabbitMQ Management UI
- **[Changelog](docs/changelog.md)** - Recent changes and updates

## Contributing

This is an active development project. Before contributing, please:

1. Review the [SRS](docs/specs.md) for feature specifications
2. Review recent [Decision Records](docs/decisions/) for architectural context
3. Follow the [development conventions](docs/development/conventions.md)
4. Create feature branches and submit pull requests

## Architectural Decisions

Key architectural decisions are documented in [docs/decisions/](docs/decisions/):

1. **Modular Monolith Architecture** - Avoids premature microservice decomposition
2. **PGSQL Database** - Reliable relational storage
3. **Asynchronous Judging** - Non-blocking submission processing
4. **RabbitMQ for Messaging** - Reliable job queuing and retries
5. **Redis for Rate Limiting** - Distributed rate limiting
6. **Isolated Execution Environments** - Secure code evaluation
7. **Standard Input/Output Judging** - Simpler, more widely supported approach

**Note**: This is competitive programming platform development. Please refer to the [full specification](docs/specs.md) for complete requirements and feature details.
