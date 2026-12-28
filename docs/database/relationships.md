# Database Relationships

The following relationships will be enforced by domain modeling and database constraints:

- A submission belongs to one user and one problem.
- A judging attempt belongs to one submission.
- A test-case result belongs to one judging attempt.
- A contest registration belongs to one user and one contest.
- A community post belongs to a user and, when applicable, a problem or contest.
- Administrative actions preserve the acting administrator and affected resource.

