# Flyway Migrations

This folder holds the versioned SQL migrations managed by Flyway.

No migrations exist yet. Versioned migration scripts will be added together with
each functional module (for example, the `Project` and `Activity` tables) as the
domain is implemented.

## Conventions

- Use the Flyway versioned naming pattern: `V<version>__<description>.sql`
  (e.g. `V1__create_project_table.sql`).
- One logical change per migration. Never edit a migration that has already been
  applied to a shared environment; add a new one instead.
- Do not use `schema.sql` or `data.sql`; schema management is owned by Flyway.
