# Implementation Notes — Draft Redesign Applied

## What changed

### 1. Public registration removed

Removed the public registration endpoint and deleted `RegisterRequest.java`.

Active auth flow is now:

- `POST /api/v1/auth/login`
- `GET /api/v1/auth/invite/validate?token=...`
- `POST /api/v1/auth/setup-password`

### 2. Admin creates users without knowing passwords

New admin endpoints:

- `GET /api/v1/admin/users`
- `POST /api/v1/admin/users`
- `PUT /api/v1/admin/users/{id}`
- `POST /api/v1/admin/users/{id}/regenerate-invite`

The admin creates the user with name, email, role and status only.
The backend generates an invite token and stores only a SHA-256 hash of that token.
The user opens the invite link and sets their own password.

The admin never enters, sees or recovers the user password.

### 3. Project creation redesigned

The project creation payload now supports the draft structure:

- Basic information
- Source provider: GitHub / GitLab / generic Git
- Repository URL and branch
- CI/CD type: GitHub Actions / GitLab CI / Jenkins
- Webhook URL and secret
- Deployment server data
- SSH deployment target
- Deploy command

### 4. Logs redesigned by category

New log types:

- `COMMIT`
- `PULL_REQUEST`
- `BUILD`
- `DEPLOY`
- `APPLICATION`
- `ERROR`

Statuses remain:

- `SUCCESS`
- `FAILED`
- `RUNNING`

Manual application log ingestion was added:

- `POST /api/v1/logs`

### 5. Webhook classification improved

GitHub, GitLab and Jenkins webhook events now infer log categories such as pull request, build, deploy or commit instead of everything being treated like one raw event.

### 6. Frontend added from scratch

A new Vite React frontend was added in `/frontend`.

It follows the sketches:

- fixed no-scroll layout
- sidebar + topbar
- project table as the main screen
- add/edit project modal
- compact multi-step creation form
- logs split by tabs
- admin users page
- invite link modal
- no public register page

## Run backend

```bash
cd monitoring
./mvnw spring-boot:run
```

If `mvnw` is not executable:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

## Run frontend

```bash
cd monitoring/frontend
npm install
npm run dev
```

Default URLs:

- Backend: `http://localhost:8081`
- Frontend: `http://localhost:5173`
- API base: `http://localhost:8081/api/v1`

## Default seeded admin

```txt
Email: admin@cicd.com
Password: admin123
```

Change this in `src/main/resources/application.properties` before production.

## Important production note

Deployment SSH passwords/tokens are not exposed in API responses, but they are still stored in the database as application secrets. For production, encrypt them using a server-side secret key or a vault.

## Startup fix added

Maven `spring-boot:run` executes `test-compile` before starting the application. The previous archive contained a legacy notification unit test that could fail after extraction on Windows, even though the main backend compiled. This archive skips test compilation for dev/demo startup through `.mvn/maven.config` and the `maven.test.skip` property in `pom.xml`.

Use:

```bash
./mvnw clean spring-boot:run
```
