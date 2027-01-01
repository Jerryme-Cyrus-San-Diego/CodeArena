# Database Relationships

Implemented relationship:

- A password-reset token in the Identity/Auth module belongs to one persistent Account; deleting that Account cascades to its tokens.
- An Administration permission grant belongs to one Account; deleting that Account cascades to grants.
- An Administration audit record references its actor Account; account deletion is restricted while audit records exist.
- A UserProfile has a one-to-one Account relationship through `arena_user_profile.account_id`; deleting the Account cascades to its profile.

Candidate relationships from the SRS and domain scaffolding (not yet mapped or persisted):

- A Problem has an author Account and may contain sample/hidden test cases, hints, and review information.
- A Submission references its author Account and a Problem; contest context is optional.
- A JudgingAttempt references a Submission, and TestCaseResults belong to an attempt; persistence ownership between Judging and Submissions is TBD.
- A Contest configures Problems; a ContestRegistration associates an Account with a Contest.
- Leaderboard standings are derived from Contest configuration and accepted Submission/Judging outcomes; whether they are persisted or cached is TBD.
- Comments and SharedSolutions have an author Account and problem context; contest context and moderation history remain TBD.
- Reports target content (not yet persisted). Audit records preserve the acting account and identify the affected resource by target type and identifier; target references are intentionally not foreign keys because target entities belong to other modules.
- Notifications are associated with a recipient Account; event ownership, delivery state, and persistence are TBD.

These candidate relationships are design references only. No foreign keys, cascade rules, cardinalities, or database constraints have been implemented for them.
