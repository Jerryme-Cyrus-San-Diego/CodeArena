# CodeArena
## Software Requirements Specification (SRS)

**Version:** 1.0  
**Status:** Initial Specification  
**Project Type:** Competitive Programming Platform  
**Primary Language:** Java  
**Backend Framework:** Spring Boot

---

# 1. Project Overview

## 1.1 Description

CodeArena is a competitive programming platform designed to encourage programmers to improve their problem-solving and programming skills through individual challenges, community participation, and organized programming competitions.

The platform provides an environment where users can solve programming problems, submit source code for automated evaluation, participate in competitions, track their progress, and contribute their own programming challenges.

CodeArena aims to combine three primary experiences:

1. **Problem Solving:** Users can discover programming problems, write solutions, submit code, and receive automated evaluation results.
2. **Competitive Programming:** Users can participate in scheduled programming contests and compete through a ranking system.
3. **Community Contribution:** Users can create programming challenges, share solutions, provide hints, and discuss problems with other members.

The platform must provide a reliable and secure judging infrastructure capable of evaluating untrusted source code without compromising the main application or other users.

## 1.2 Project Objectives

- Provide an accessible environment for practicing competitive programming.
- Support organized programming competitions.
- Encourage community participation through user-generated challenges.
- Provide automated and consistent code evaluation.
- Track user performance and programming progress.
- Maintain fair competition through reliable judging and ranking mechanisms.
- Develop a scalable and maintainable backend architecture.

## 1.3 Target Users

### Primary Users

**Competitive Programmers**
- Participate in programming competitions.
- Solve algorithmic and data-structure problems.
- Track their performance and rankings.
- Review their previous submissions.

### Secondary Users

**Programming Learners**
- Practice programming through challenges.
- Access hints and community discussions.
- Learn from approved solutions and explanations.

**Programming Enthusiasts**
- Create and share programming challenges.
- Participate in community discussions.
- Contribute solutions and problem explanations.

**Administrators and Moderators**
- Manage platform content.
- Review user-generated challenges.
- Facilitate competitions.
- Enforce platform policies.

---

# 2. Scope

## 2.1 Included Features

The initial platform will include:

- User registration and authentication.
- User profile management.
- Programming problem management.
- Code submission and automated judging.
- Individual problem-solving functionality.
- Contest creation and participation.
- Contest leaderboards.
- User-generated programming challenges.
- Hints, comments, and solution sharing.
- Submission history and progress tracking.
- Administrative and moderation functionality.
- Rate limiting and resource protection.

## 2.2 Initial Scope Limitations

The following capabilities are not part of the initial release:

- Media uploads in comments or discussions.
- User-uploaded profile pictures (users will choose from predefined profile images).
- AI-generated solutions or predictive code completion.
- Support for multiple programming languages initially.
- Team-based competitions.
- Mobile applications.
- Public third-party API access.
- Paid subscriptions and monetization.

These limitations may be reconsidered in future releases.

---

# 3. Functional Requirements

## 3.1 Identity and Account Management

### User Registration and Authentication

The system must:

- Allow users to register accounts.
- Validate registration information.
- Prevent duplicate usernames and email addresses.
- Provide secure authentication.
- Support logout and session/token invalidation.
- Restrict protected resources to authenticated users.
- Support account recovery through an appropriate recovery mechanism.

### User Profile Management

The system must:

- Allow users to view and update their profiles.
- Provide a predefined collection of profile images.
- Allow users to select and change their profile image.
- Display relevant user statistics.
- Display the user's solved problems, submission history, and competition participation.

### Authorization

The system must distinguish between regular users and administrative personnel.

Administrative privileges must be explicitly defined rather than automatically granting unrestricted access to every administrative user.

The system must enforce resource ownership and permission checks.

---

## 3.2 Problem Management

### Problem Discovery

The system must allow users to:

- Browse available programming problems.
- View individual problem statements.
- View problem descriptions, constraints, and examples.
- Discover problems through supported categories or difficulty classifications.
- View their previous attempts and solving status.

### Problem Information

Each programming problem must support:

- Problem title.
- Problem description.
- Input format.
- Output format.
- Constraints.
- Sample input and output.
- Difficulty classification.
- Supported programming language.
- Execution time limit.
- Memory limit.
- Hidden test cases.
- Optional hints.
- Problem author and publication status.

### Problem Visibility

The system must distinguish between:

- Draft problems.
- Pending-review problems.
- Published problems.
- Rejected problems.
- Archived problems.

Only authorized personnel may approve or reject community-created problems.

The initial problem workflow is `DRAFT → PENDING_REVIEW → PUBLISHED` or
`DRAFT → PENDING_REVIEW → REJECTED`. Authors may edit drafts and rejected
problems and resubmit them. Published problems are immutable; corrections require
a replacement problem, after which an authorized `PROBLEM_REVIEW` administrator
may archive the old one. Every review decision is retained as a separate record
with its reviewer, decision, feedback, and timestamp.

Sample and hidden cases use one test-case model with an explicit visibility.
Published participant-facing problem responses may include samples and hints,
but never hidden-case contents. Authors may manage their cases before
publication, and only authorized reviewers may inspect pending submissions'
hidden cases.

---

## 3.3 Code Editor and Submission

### Code Editor

The platform must provide an integrated code editor with:

- Syntax highlighting.
- Code formatting.
- Basic editing functionality.
- Language-specific syntax support.

The initial editor will not provide predictive code completion or AI-assisted suggestions.

### Code Submission

Users must be able to submit their solutions for automated evaluation.

Each submission must:

- Be associated with its author.
- Be associated with a programming problem.
- Store the submitted source code.
- Record the programming language.
- Record the submission timestamp.
- Receive a unique submission identifier.
- Be independently evaluated.
- Preserve its evaluation result and history.

Users may submit multiple attempts for the same problem.

Previous submissions must not be overwritten by subsequent submissions.

### Submission Status

The system must support the following submission states:

- SUBMITTED
- QUEUED
- COMPILING
- JUDGING
- COMPLETED
- FAILED

A completed submission must have an evaluation verdict.

Possible verdicts include:

| Verdict | Description |
|---|---|
| ACCEPTED | All required test cases passed. |
| WRONG_ANSWER | At least one test case produced an incorrect result. |
| COMPILATION_ERROR | The submitted source code failed to compile. |
| TIME_LIMIT_EXCEEDED | Execution exceeded the allowed time. |
| MEMORY_LIMIT_EXCEEDED | Execution exceeded the allowed memory. |
| RUNTIME_ERROR | The program encountered an execution failure. |
| INTERNAL_ERROR | The judging infrastructure encountered an unexpected failure. |

Infrastructure failures must not be incorrectly reported as participant programming errors.

---

## 3.4 Automated Judging Infrastructure

The platform must implement an automated judging system that evaluates submitted source code against predefined test cases.

### Initial Judging Model

The recommended initial judging model is Standard Input/Output (stdin/stdout).

Participants submit complete Java programs. The judging infrastructure supplies test inputs through standard input and compares program output against expected output.

Function-based judging may be considered for a future release.

### Judging Workflow

1. The application receives a submission.
2. The submission is validated.
3. The submission is persisted.
4. A judging job is published to the message broker.
5. A judging worker consumes the job.
6. The worker prepares the execution environment.
7. The submitted source code is compiled.
8. The compiled program is executed against the problem's test cases.
9. Actual output is compared against expected output.
10. Execution limits are enforced.
11. The final verdict and execution metrics are persisted.
12. The submission status is updated.
13. The user can retrieve the evaluation result.

### Test Case Evaluation

The judging infrastructure must:

- Support multiple test cases per problem.
- Keep hidden test cases inaccessible to ordinary participants.
- Provide controlled input to submitted programs.
- Compare actual and expected outputs according to defined comparison rules.
- Record test case execution results.
- Enforce time and memory limits.
- Stop execution when resource limits are exceeded.
- Avoid exposing hidden test case contents through API responses or error messages.

### Execution Isolation

Submitted source code must be treated as untrusted.

The judging infrastructure must:

- Execute submissions outside the main Spring Boot application process.
- Use isolated execution environments.
- Restrict filesystem access.
- Restrict network access.
- Enforce CPU and memory limits.
- Enforce execution timeouts.
- Prevent one submission from affecting another.
- Clean up temporary execution resources.
- Prevent access to application secrets and infrastructure credentials.

The application server must never directly execute arbitrary participant code on its host environment.

### Judging Reliability

The system must account for:

- Worker failures.
- Duplicate job delivery.
- Interrupted execution.
- Unexpected compilation failures.
- Message broker failures.
- Submissions stuck in processing.

Judging jobs must be processed safely, with appropriate retry and failure-handling mechanisms.

Duplicate job delivery must not produce conflicting final results.

---

## 3.5 Submission History and Progress Tracking

The system must allow users to:

- View their submission history.
- View the verdict of each submission.
- View submission timestamps.
- View execution time and memory consumption when available.
- Identify successfully solved problems.
- Identify attempted but unsolved problems.
- Identify failed attempts.
- Track their overall problem-solving progress.

A problem should only be considered solved when the user has received an ACCEPTED verdict.

---

## 3.6 Contest Management

### Contest Creation

Authorized administrators must be able to:

- Create programming competitions.
- Define contest names and descriptions.
- Set contest start and end times.
- Configure contest problems.
- Configure contest-specific scoring rules.
- Publish and manage contests.

### Contest Participation

Users must be able to:

- Browse available contests.
- View contest information.
- Register for contests.
- Participate in active contests.
- Submit solutions to contest problems.
- View their own submissions and results.

The system must enforce contest availability rules.

Participants must not be allowed to submit contest solutions outside the permitted participation period unless explicitly authorized.

### Contest States

A contest must support:

- DRAFT
- UPCOMING
- ACTIVE
- ENDED
- CANCELLED

Contest transitions must respect their configured schedules and administrative permissions.

### Contest Scoring

The initial scoring model will use ICPC-style scoring.

The scoring system must account for:

- Problems successfully solved.
- Penalty time.
- Incorrect submissions before acceptance.
- Contest-specific scoring rules.

The exact penalty formula and tie-breaking rules must be documented before implementation.

### Leaderboard

The system must:

- Display contest rankings.
- Update rankings when relevant submission results become available.
- Display participant scores and solved problem counts.
- Apply the contest's configured ranking rules.
- Handle concurrent submission results consistently.

Leaderboard updates should be delivered in near real time.

---

## 3.7 Community Features

### Comments and Discussions

Users must be able to:

- Comment on programming problems.
- Participate in discussions.
- View existing comments.
- Edit or delete their own comments, subject to platform rules.

The initial release will support text-only comments.

Media uploads are excluded.

### Hints

Users must be able to access available hints associated with a problem.

Problem authors and authorized administrators may create or manage hints.

Hints must not expose hidden test cases or complete solutions unintentionally.

### Solution Sharing

Users may publish explanations and solutions for programming problems.

The initial visibility policy is:

- Users who have successfully solved a problem may access its shared solutions.
- Users who have not solved the problem may access available hints and discussions.
- Contest-related solution visibility must respect contest restrictions.

The system must enforce these visibility rules on the backend, not merely hide content in the frontend.

---

## 3.8 User-Generated Programming Challenges

Users must be able to propose their own programming challenges.

Each proposed challenge must include:

- Problem title.
- Problem description.
- Input and output formats.
- Constraints.
- Sample test cases.
- Hidden test cases.
- Optional hints.
- Difficulty suggestion.

### Challenge Review Workflow

1. A user creates a programming challenge.
2. The challenge is submitted for administrative review.
3. An authorized administrator reviews its content and test cases.
4. The administrator may approve or reject the challenge.
5. Approved challenges become available for public participation.
6. Rejected challenges must retain their review status and associated feedback.

Administrators may provide additional test cases and hints.

### Challenge Ownership

The system must preserve the relationship between a challenge and its original author.

Users must not be able to modify challenges that do not belong to them.

Changes to published challenges must follow an authorization and review policy.

---

## 3.9 Administration and Moderation

Administrators must be able to:

- Manage user accounts.
- Review submitted programming challenges.
- Approve or reject challenges.
- Facilitate programming competitions.
- Manage contest problems.
- Manage platform content.
- Warn users who violate platform policies.
- Suspend or ban users when appropriate.
- Review reported content.
- Review moderation history.

Administrative actions must be authorized and auditable.

### Administrative Permissions

The system must distinguish between regular user permissions and administrative privileges.

Administrators may have additional permissions, but must not automatically gain ownership rights over every user resource.

Modifying user-created test cases or hints must follow an explicit authorization policy, including the original author's permission where required by platform policy.

---

## 3.10 Rate Limiting and Resource Protection

The system must implement configurable rate limiting to protect application endpoints and judging infrastructure.

Rate limits must support:

- User-based identification.
- IP-based identification.
- Endpoint-specific policies.
- Different limits for authenticated and anonymous requests.
- Stricter limits for resource-intensive operations.

Initial protected operations include:

- Authentication.
- Registration.
- Code submissions.
- Contest registration.
- General API requests.

The system must:

- Return HTTP 429 when a request exceeds its permitted rate.
- Provide appropriate retry information.
- Support distributed rate limiting across application instances.
- Use atomic operations when updating rate-limit state.
- Allow rate-limit policies to be configured independently.

Redis will be used for distributed rate-limit state.

Rate limiting must be complemented by judging queue capacity limits and execution resource quotas.

---

# 4. Non-Functional Requirements

## 4.1 Security

The system must:

- Enforce authentication and authorization for protected resources.
- Apply resource ownership checks.
- Protect against common web vulnerabilities, including XSS, CSRF, and injection attacks.
- Secure sensitive credentials and application secrets.
- Protect authentication tokens and sessions.
- Prevent unauthorized access to hidden test cases.
- Prevent unauthorized access to other users' submissions.
- Secure the judging infrastructure against untrusted code execution.
- Maintain auditable administrative operations.
- Apply appropriate input validation.

Security must be enforced at the backend level.

## 4.2 Performance

The system must:

- Support concurrent users and submissions.
- Avoid unnecessary database queries.
- Use database indexing where appropriate.
- Apply caching where it provides measurable benefits.
- Avoid blocking HTTP request threads while waiting for lengthy judging operations.
- Process code submissions asynchronously.
- Maintain acceptable API response times under expected workloads.

Performance targets must be established through benchmarking and load testing.

## 4.3 Reliability and Availability

The system must:

- Preserve submission records even when judging workers fail.
- Handle temporary infrastructure failures.
- Avoid losing accepted submission jobs.
- Recover or identify jobs interrupted during processing.
- Prevent duplicate processing from corrupting results.
- Maintain data integrity.
- Support controlled retries.
- Handle database and message broker failures gracefully.

## 4.4 Consistency and Concurrency

The system must:

- Preserve consistency of submission records.
- Handle simultaneous submissions safely.
- Prevent duplicate contest registrations where prohibited.
- Maintain accurate leaderboard rankings.
- Handle concurrent inventory-like resource allocation where applicable.
- Prevent conflicting updates to shared resources.

Optimistic locking, pessimistic locking, transactional boundaries, and appropriate isolation levels may be used when justified by specific requirements.

## 4.5 Maintainability

The system must:

- Follow clear module boundaries.
- Apply appropriate object-oriented design principles.
- Avoid unnecessary coupling.
- Keep business logic separate from transport and persistence concerns.
- Use consistent naming conventions.
- Support automated testing.
- Document significant architectural decisions.
- Prefer composition and well-defined abstractions over unnecessary inheritance.

The design should accommodate future extensions without requiring unnecessary modifications to unrelated modules.

## 4.6 Observability

The system should provide:

- Structured application logging.
- Error and exception tracking.
- Metrics for API performance.
- Metrics for judging queue length and processing time.
- Worker health monitoring.
- Database and Redis health monitoring.
- Distributed tracing where applicable.

Prometheus, Grafana, and OpenTelemetry are planned observability technologies.

---

# 5. System Architecture and Technical Constraints

## 5.1 Architectural Approach

The primary application will follow a modular monolithic architecture.

The judging infrastructure will operate independently from the main application.

The initial architecture must avoid premature microservice decomposition.

Modules must maintain clear boundaries and communicate through defined interfaces.

## 5.2 Planned Technology Stack

### Backend

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Security
- Spring Data JPA
- Spring Data Redis
- Hibernate

### Database and Storage

- PostgreSQL
- Redis

### Asynchronous Processing

- RabbitMQ

### Testing

- JUnit 5
- Mockito
- Testcontainers

### Infrastructure and Deployment

- Docker
- Docker Compose

### Monitoring and Observability

- Prometheus
- Grafana
- OpenTelemetry

### Development Tools

- IntelliJ IDEA
- Maven or Gradle (to be finalized)
- Git and GitHub
- Postman

## 5.3 Planned Application Modules

The application should be organized around the following functional boundaries:

| Module | Responsibility |
|---|---|
| Identity | Authentication and account security |
| Users | Profiles and user management |
| Problems | Problem information and lifecycle |
| Contests | Contest creation and management |
| Participation | Contest registration and participation |
| Submissions | Submission records and lifecycle |
| Judging | Judging orchestration and result handling |
| Leaderboard | Ranking and scoring |
| Community | Comments, hints, and solutions |
| Administration | Moderation and administrative operations |
| Notifications | User-facing system notifications |

The exact module structure may be refined during domain modeling.

## 5.4 Infrastructure Components

### PostgreSQL

Primary persistent storage for:

- Users.
- Problems.
- Contests.
- Submissions.
- Participation records.
- Comments and solutions.
- Judging results.
- Administrative records.

### Redis

Used for:

- Distributed rate limiting.
- Frequently accessed data caching.
- Leaderboard caching.
- Other performance-sensitive temporary data.

Redis must not be treated as the primary source of truth for persistent business records.

### RabbitMQ

Used for asynchronous processing, particularly:

- Submission judging jobs.
- Judging result notifications.
- Other background tasks where asynchronous processing is appropriate.

Message delivery and processing must account for retries, duplicate delivery, and failure recovery.

### Judging Workers

Independent workers will:

- Consume judging jobs.
- Prepare isolated execution environments.
- Compile submitted Java programs.
- Execute programs against test cases.
- Enforce execution limits.
- Calculate verdicts.
- Report results to the main application.

The execution environment must be isolated from the API server and protected against malicious submissions.

---

# 6. Data Integrity and Business Rules

The following rules must be considered during domain modeling and database design.

1. A user must not have duplicate account identifiers where uniqueness is required.
2. A submission must belong to an existing user and problem.
3. A submission must preserve its original source code.
4. A submission's final result must be associated with its judging attempt.
5. A problem must not become publicly available before the required approval process is completed.
6. Hidden test cases must remain inaccessible to ordinary users.
7. A user must not modify another user's resources without explicit authorization.
8. A contest must enforce its configured participation period.
9. A user must not be registered twice for the same contest where registration is restricted to one entry.
10. Leaderboard calculations must follow the contest's scoring policy.
11. A user must not receive a solved status unless an ACCEPTED submission exists.
12. Administrative actions must preserve an audit trail.
13. Duplicate message delivery must not corrupt submission results.
14. A failed judging infrastructure operation must not be confused with an incorrect participant solution.

Additional domain invariants will be documented during domain modeling.

---

# 7. Testing Requirements

The system must include automated tests at multiple levels.

## Unit Testing

Test isolated business logic, including:

- Contest scoring.
- Submission state transitions.
- Authorization decisions.
- Validation rules.
- Rate-limit policy calculations.

## Integration Testing

Test interactions between application components and infrastructure, including:

- Database persistence.
- Redis rate limiting.
- RabbitMQ message processing.
- Authentication and authorization.
- Submission lifecycle.
- Contest registration.
- Leaderboard updates.

Testcontainers should be used for infrastructure-dependent integration tests where appropriate.

## Concurrency Testing

Test scenarios involving:

- Simultaneous code submissions.
- Concurrent leaderboard updates.
- Duplicate message delivery.
- Concurrent contest registration.
- Simultaneous requests exceeding rate limits.

## Security Testing

Test:

- Unauthorized resource access.
- Cross-user resource access.
- Hidden test case exposure.
- Authentication and authorization boundaries.
- Malicious code execution isolation.
- Rate-limit bypass attempts.

## Performance Testing

Evaluate:

- API response times.
- Database query performance.
- Submission throughput.
- Queue processing capacity.
- Judging worker throughput.
- Redis performance under concurrent access.

---

# 8. Scope Exclusions and Future Considerations

The following capabilities may be considered after the initial release:

- Additional programming languages.
- Function-based judging.
- Team-based competitions.
- AI-assisted programming.
- Predictive code completion.
- Media uploads.
- External integrations and public APIs.
- Advanced analytics.
- Rating systems and competitive rankings across multiple contests.
- Distributed application services.
- Advanced contest formats and scoring systems.

These features must not complicate the initial implementation unnecessarily.

---

# 9. Development Strategy

Development will proceed incrementally.

The initial development sequence is:

### Phase 1 — Requirements and Domain Modeling
- Finalize functional requirements.
- Define business rules.
- Identify domain entities and relationships.
- Establish module boundaries.
- Define important state transitions.

### Phase 2 — Project Foundation
- Initialize the Spring Boot project.
- Configure PostgreSQL.
- Establish database migrations.
- Configure Docker Compose.
- Establish testing infrastructure.

### Phase 3 — Identity and Problem Management
- Implement registration and authentication.
- Implement authorization.
- Implement profile management.
- Implement problem management.

### Phase 4 — Contest Management
- Implement contest creation.
- Implement participation.
- Implement contest scheduling.
- Implement contest-specific problem management.

### Phase 5 — Submission Management
- Implement submission creation.
- Implement submission persistence.
- Define submission lifecycle.
- Integrate RabbitMQ.
- Implement asynchronous job processing.

### Phase 6 — Judging Infrastructure
- Implement independent judging workers.
- Implement Java compilation.
- Implement isolated code execution.
- Implement test case evaluation.
- Implement execution limits.
- Implement verdict calculation.

### Phase 7 — Leaderboard and Community
- Implement contest scoring.
- Implement leaderboard updates.
- Implement comments and hints.
- Implement solution sharing.
- Implement user-generated challenges and approval.

### Phase 8 — Security and Performance
- Implement rate limiting.
- Optimize database queries.
- Implement caching.
- Perform concurrency testing.
- Perform security and load testing.

### Phase 9 — Observability and Deployment
- Implement application metrics.
- Configure logging and tracing.
- Configure monitoring dashboards.
- Prepare deployment infrastructure.
- Document operational procedures.

Development phases may overlap when dependencies allow, but foundational domain rules must be established before their dependent implementations.

---

# 10. Architectural Decision Records

Significant architectural decisions must be documented separately under `docs/decisions/`.

Each decision record should contain:

- Context.
- Problem being addressed.
- Considered alternatives.
- Selected approach.
- Reasoning.
- Consequences and trade-offs.

Initial decisions to document include:

1. Modular monolith versus microservices.
2. Standard input/output versus function-based judging.
3. Asynchronous judging architecture.
4. RabbitMQ for submission processing.
5. Redis for distributed rate limiting.
6. Isolated execution environments.
7. Contest scoring and tie-breaking policies.
8. Submission retry and failure-recovery strategy.

---

# 11. Acceptance Criteria

The initial release will be considered functionally complete when:

1. Users can register, authenticate, and manage their profiles.
2. Users can browse and access published problems.
3. Users can submit Java solutions.
4. Submissions are processed asynchronously.
5. Submitted code is executed in an isolated environment.
6. The judging infrastructure evaluates solutions against hidden test cases.
7. The system produces accurate and persistent submission verdicts.
8. Users can review their previous submissions.
9. Administrators can create and manage contests.
10. Users can participate in contests.
11. Contest rankings follow the configured scoring rules.
12. Users can propose programming challenges for administrative approval.
13. Users can participate in problem discussions and access permitted solutions.
14. Rate limiting protects designated endpoints.
15. Automated tests cover critical business logic and infrastructure interactions.
16. The system can recover from expected infrastructure failures without corrupting persistent business records.

---

# 12. Specification Maintenance

This document is the initial source of truth for CodeArena's requirements.

Requirements may evolve as the project progresses.

Changes must be documented and reviewed before implementation.

Undecided policies must be explicitly marked as pending rather than silently assumed.

Implementation details should be documented in architecture documents and decision records rather than unnecessarily expanding this requirements specification.