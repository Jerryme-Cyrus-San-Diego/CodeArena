# Database Relationships

Implemented relationship:

- A password-reset token in the Identity/Auth module belongs to one persistent Account; deleting that Account cascades to its tokens.

Candidate relationships from the SRS and domain scaffolding (not yet mapped or persisted):

- A user profile is associated with one Account; profile creation timing and deletion behavior remain undecided.
- A Problem has an author Account and may contain sample/hidden test cases, hints, and review information.
- A Submission references its author Account and a Problem; contest context is optional.
- A JudgingAttempt references a Submission, and TestCaseResults belong to an attempt; persistence ownership between Judging and Submissions is TBD.
- A Contest configures Problems; a ContestRegistration associates an Account with a Contest.
- Leaderboard standings are derived from Contest configuration and accepted Submission/Judging outcomes; whether they are persisted or cached is TBD.
- Comments and SharedSolutions have an author Account and problem context; contest context and moderation history remain TBD.
- Reports target content, while moderation/audit records preserve the acting administrator and affected resource; target representation and retention are TBD.
- Notifications are associated with a recipient Account; event ownership, delivery state, and persistence are TBD.

These candidate relationships are design references only. No foreign keys, cascade rules, cardinalities, or database constraints have been implemented for them.
