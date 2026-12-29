# Leaderboard Module

## Purpose

Calculate and expose contest rankings according to each contest's scoring policy.

## Scope

The planned module calculates participant scores and solved counts from contest submissions, updates rankings as results arrive, and supports near-real-time leaderboard reads.

## Responsibilities

- Apply the configured contest scoring and tie-breaking rules consistently.
- Process relevant judging outcomes and recalculate affected standings.
- Expose participant scores, solved counts, and rankings.
- Use Redis only for derived/cache state; persistent records remain authoritative elsewhere.

## Domain Model

Planned concepts include leaderboard/standing, participant score, solved-problem count, penalty time, and tie-break data. The SRS specifies ICPC-style scoring but leaves the exact formula and tie-break policy for decision before implementation.

## Business Rules

- Rankings must follow the contest's configured policy.
- Accepted outcomes determine solved status.
- Concurrent result processing must not create inconsistent or duplicate standings.
- Cached values are derived and may be rebuilt from authoritative submission and contest data.

## Dependencies

- Contests for schedules and scoring policy.
- Submissions and Judging for authoritative results.
- Redis for cache or near-real-time derived state, not as the source of truth.
- PostgreSQL-backed domain records as required by the eventual design.

## Public Interfaces

`LeaderboardStandingResponse`, `LeaderboardService`, and an annotated `LeaderboardController` interface outline a contest standings read contract. The interface is not a registered Spring MVC handler; no projection implementation or result-driven updater exists.

## Database Design

No leaderboard repository, tables, or Redis keys are defined. The persistence/projection strategy, index plan, and cache invalidation contract remain to be designed.

## Security

Only authorized contest data is exposed. Contest-specific visibility restrictions apply; private participant data must not be disclosed through standings.

## Failure Handling

Update processing must be idempotent and recoverable after cache loss or duplicate result delivery. Redis failure must not corrupt authoritative submissions or contest records.

## Testing

Future tests must cover scoring and tie breaks, concurrent result updates, duplicate events, cache rebuilds, and contest visibility.

## Implementation Status

**Scaffolded, behavior planned.** Standings DTO and service/controller contracts exist. Scoring, standings calculation, runtime API, persistence/cache integration, and event processing are not implemented.
