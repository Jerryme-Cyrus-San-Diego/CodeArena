# Database Relationships

Implemented relationship:

- A password-reset token in the Identity/Auth module belongs to one persistent Account; deleting that Account cascades to its tokens.

Planned relationships:

- A submission belongs to one user and one problem.
- A judging attempt belongs to one submission.
- A test-case result belongs to one judging attempt.
- A contest registration belongs to one user and one contest.
- A community post belongs to a user and, when applicable, a problem or contest.
- Administrative actions preserve the acting administrator and affected resource.
