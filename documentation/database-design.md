# Database Design

`organizations` owns tenant records. `users` stores hashed credentials. `memberships` joins users to organizations and stores role. `projects`, `tasks`, `customers`, `subscriptions`, `audit_logs` carry organization foreign keys. `plans` is the database source for seat, project and API limits. Unique and foreign-key constraints enforce integrity; tenant and status indexes support lookup filtering.
