# Database Relationships

Implemented relationship:

- A password-reset token in the Identity/Auth module belongs to one persistent Account; deleting that Account cascades to its tokens.
- An Administration permission grant belongs to one Account; deleting that Account cascades to grants.
- An Administration audit record references its actor Account; account deletion is restricted while audit records exist.
- A Problem has one author Account; account deletion is restricted while authored problems exist.
- A Problem owns ordered sample/hidden test cases and ordered hints; deleting the Problem cascades to those child rows.
- A Problem owns zero or more review records (one row per review round); deleting the Problem cascades to reviews. Each review references one reviewer Account, and deleting that Account is restricted while review history exists.
- Administrative problem review and archive actions also create an Administration audit record referencing the acting Account.
- A UserProfile has a one-to-one Account relationship through `arena_user_profile.account_id`; deleting the Account cascades to its profile.
- A Submission references one author Account and one Problem; both deletions are restricted while submissions exist.
- A Submission owns zero or more outbox events and judging attempts; deleting it cascades to those rows.
- A JudgingAttempt belongs to one Submission and owns zero or more TestCaseResults; deleting an attempt cascades to its results.
- A TestCaseResult references one ProblemTestCase; deleting that test case is restricted while results exist.

Candidate relationships from the SRS and remaining domain scaffolding (not yet mapped or persisted):

- A Contest configures Problems; a ContestRegistration associates an Account with a Contest.
- Leaderboard standings are derived from Contest configuration and accepted Submission/Judging outcomes; whether they are persisted or cached is TBD.
- Comments and SharedSolutions have an author Account and problem context; contest context and moderation history remain TBD.
- Reports target content (not yet persisted). Audit records preserve the acting account and identify the affected resource by target type and identifier; target references are intentionally not foreign keys because target entities belong to other modules.
- Notifications are associated with a recipient Account; event ownership, delivery state, and persistence are TBD.

These remaining candidate relationships are design references only. No
foreign keys, cascade rules, cardinalities, or database constraints have been
implemented for them.
