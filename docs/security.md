# API security

## Authentication

The API uses HTTP Basic authentication with the user's email and password. Spring Security loads users from PostgreSQL, checks BCrypt password hashes, and rejects disabled accounts.

Use HTTPS outside local development. Basic credentials are sent with each request and must not be sent over plain HTTP.

The authenticated principal name is the normalized email. Controllers resolve its database user ID; clients cannot choose the acting user ID.

## CSRF protection

CSRF protection remains enabled. Authenticated clients first call `GET /api/csrf`, keep the returned session cookie, and send the returned token using the `headerName` in every state-changing request.

## First administrator

On the first startup, provide:

- `TASKFLOW_BOOTSTRAP_ADMIN_EMAIL`
- `TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD` (at least 8 characters and no more than 72 UTF-8 bytes)
- `TASKFLOW_BOOTSTRAP_ADMIN_DISPLAY_NAME` (optional; defaults to `TaskFlow Administrator`)

The bootstrap creates a SYSTEM_ADMIN only when no enabled SYSTEM_ADMIN exists. Once one exists, these variables are not needed for later startups. Keep the bootstrap password in a secret manager and remove it from the deployment environment after initial setup.

## Authentication protocol decision

The project has no configured identity provider, token issuer, or key-distribution endpoint. For this release, HTTP Basic avoids adding an unconfigured JWT trust setup or another dependency. If the deployment later selects an identity provider, migrate to Spring Security OAuth2 Resource Server and validate tokens against that provider.
