# 07 — Development Guide and AI-Assisted Handover

**Purpose:** Give developers and AI coding assistants a consistent way to understand, build, test and maintain CampusFlow.

## 1. Development philosophy

Build CampusFlow incrementally and understand each layer before adding the next. The project is intended to teach and demonstrate sound software engineering, not merely produce a large codebase quickly.

Preferred collaboration style:
1. Explain the concept and why it matters.
2. Define a small, bounded milestone.
3. State prerequisites and acceptance criteria.
4. Let the developer attempt the implementation.
5. Review the implementation, tests and trade-offs.
6. Suggest improvements and explain them.
7. Move forward only when the milestone is understood and verified.

Do not generate an entire feature end-to-end without being asked. When code is requested, explain file placement, dependencies, commands and how to verify the result.

## 2. Proposed repository layout

```text
CampusFlow/
├── README.md
├── docs/
│   ├── 01_PROJECT_OVERVIEW.md
│   ├── 02_REQUIREMENTS.md
│   ├── 03_SYSTEM_ARCHITECTURE.md
│   ├── 04_DATABASE_AND_API_DESIGN.md
│   ├── 05_AI_ML_DESIGN.md
│   ├── 06_UI_UX_DESIGN.md
│   └── 07_DEVELOPMENT_GUIDE.md
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── mobile/
│   ├── app/
│   ├── src/
│   └── package.json
├── web/
│   ├── src/
│   └── package.json
├── ai-services/
│   ├── complaint-intelligence/
│   └── campus-assistant/
├── infra/
│   ├── docker/
│   └── scripts/
├── .github/
│   └── workflows/
└── .gitignore
```

Create directories as needed; do not create empty scaffolding for every future feature. The exact mono-repo versus multi-repo decision is open, with a monorepo recommended initially for easier coordinated development.

## 3. Technology and prerequisites

### Core tools
- Git and GitHub.
- Java JDK (use a supported LTS release; confirm compatibility with selected Spring Boot version).
- Maven or Gradle (Maven is a reasonable initial choice).
- Node.js LTS and npm.
- VS Code or another IDE.
- Docker Desktop / Docker Engine.
- Python 3.x in a version supported by selected AI libraries.
- Postman or an equivalent API client.

### Mobile development
- React Native with Expo.
- Android SDK and emulator/device tooling for Android testing.
- Xcode and iOS Simulator for iOS builds on supported macOS hardware.
- A physical device for camera, push notification and real-network testing.

Android Studio may be used to install/manage Android SDK tools and emulators; the app itself is an Expo/React Native project, not a native Android Java/Kotlin project unless a future native module requires it.

### Initial environment checks
```bash
git --version
java -version
mvn -version
node --version
npm --version
python --version
docker --version
docker compose version
```

Install only what the current milestone needs. Keep secrets and environment-specific configuration out of Git.

## 4. Local development sequence

Recommended first steps:
1. Create the Git repository and add this documentation.
2. Agree on JDK, Spring Boot, Node and Python versions.
3. Create a minimal Spring Boot application with health endpoint.
4. Create PostgreSQL local development service using Docker Compose.
5. Add database migration tooling.
6. Add one vertical slice, such as a basic authenticated profile endpoint.
7. Create the Expo mobile shell.
8. Create the React web shell.
9. Establish API error conventions and shared environment configuration.
10. Add CI checks before feature count grows.

Do not begin by implementing every module. Prove one end-to-end workflow and the authorization model first.

## 5. Recommended milestone roadmap

This is a proposed sequence; final MVP priorities should follow university discovery.

### Milestone 0 — Discovery and product validation
- Interview representative users and service owners.
- Obtain approved policies and forms.
- Map current workflows.
- Confirm MVP and data classification.
- Identify integration and hosting constraints.

**Exit criteria:** documented workflow maps, approved role matrix, prioritized backlog and unresolved-decision list.

### Milestone 1 — Engineering foundation
- Repository, branch protections and CI.
- Backend skeleton.
- PostgreSQL and migrations.
- Mobile/web shells.
- Centralized configuration and logging.
- Basic automated tests.

**Exit criteria:** clean local setup, repeatable database creation, CI passes and health checks work.

### Milestone 2 — Identity and authorization
- User identity model.
- Authentication integration.
- Role and scope assignment.
- `/me` endpoint.
- Authorization tests for allowed and denied cases.

**Exit criteria:** no protected operation relies on frontend-only checks; object/scope access tests pass.

### Milestone 3 — First vertical slice
Select one workflow—complaints is a reasonable candidate because it exercises forms, ownership, staff queues, status transitions and notifications.
- Student submission.
- Staff queue and assignment.
- Status history.
- Student tracking.
- Audit and tests.

**Exit criteria:** workflow works end-to-end with authorization and failure states.

### Milestone 4 — Core hostel workflows
- Visitor registration and secure pass verification.
- Leave request and human decision.
- Gate event linkage where approved.
- Notifications and audit.

**Exit criteria:** policy-approved workflows pass scenario and security tests.

### Milestone 5 — Remaining campus services
- Lost and found.
- Campus map.
- Mess information.
- Guest-house bookings.
- Announcements.

**Exit criteria:** each released module has a validated owner, lifecycle and acceptance tests.

### Milestone 6 — AI modules
- Complaint classifier baseline and evaluation.
- Staff-facing suggestion integration.
- RAG ingestion, retrieval and citations.
- Access-control and prompt-injection testing.
- Pilot and monitoring.

**Exit criteria:** documented quality gates, human override and fallback.

### Milestone 7 — Pilot readiness
- Security review.
- Load/performance tests based on expected usage.
- Backup/restore validation.
- Monitoring and incident response.
- User acceptance testing.
- Staff training and support ownership.
- Data retention and privacy review.

**Exit criteria:** institutional sign-off and a defined support process.

## 6. Engineering standards

### Backend
- Keep controllers thin.
- Put use-case orchestration in application services.
- Keep domain invariants out of controllers.
- Use DTOs rather than exposing persistence entities.
- Validate input at boundaries.
- Use transactions for multi-record state changes.
- Use explicit state-transition rules.
- Avoid leaking exception details.
- Add tests for authorization failures.
- Use migrations for schema changes.

### Frontend
- Organize by feature/domain.
- Keep API calls in a shared client layer.
- Handle loading, empty, offline and error states.
- Do not store authorization decisions as trusted client state.
- Avoid duplicating business logic.
- Validate forms for usability, but always validate again on server.
- Keep sensitive tokens in platform-appropriate secure storage.

### Python AI services
- Separate inference/retrieval logic from HTTP routes.
- Validate request and response schemas.
- Pin dependencies and model versions.
- Keep secrets outside source.
- Add deterministic tests where possible.
- Log model version, latency and safe error metadata.
- Provide health/readiness checks.
- Do not log raw personal complaint text by default.

## 7. Git workflow

Suggested branch conventions:
- `main`: stable branch.
- `develop`: optional integration branch if team workflow requires it.
- `feature/<short-name>`
- `fix/<short-name>`
- `docs/<short-name>`

Commit messages should describe intent, e.g.:
- `feat(visitor): add visitor request validation`
- `fix(leave): reject invalid return date`
- `test(complaint): cover assignment permissions`
- `docs(architecture): record queue decision`

Pull requests should include:
- Problem/context.
- What changed.
- How to test.
- Screenshots for UI changes.
- Migration notes.
- Security/privacy impact.
- Known limitations.

Never commit `.env`, credentials, private keys, real student records, visitor IDs or production exports.

## 8. Testing strategy

### Backend
- Unit tests for domain rules and state transitions.
- Repository/integration tests against PostgreSQL.
- API tests for validation, status codes and serialization.
- Authorization tests for role, scope and ownership.
- Concurrency tests for booking conflicts and duplicate gate events.
- Contract tests for AI-service responses.

### Mobile and web
- Component tests for forms, status displays and error states.
- Navigation and authentication tests.
- End-to-end tests for critical workflows.
- Accessibility checks.
- Real-device tests for camera, push and network changes.

### AI
- Offline model evaluation.
- Retrieval and answer evaluation.
- Prompt-injection and access-control tests.
- Regression tests for known questions.
- Human review of high-impact outputs.
- Drift and latency monitoring.

### Operational
- Container startup and health checks.
- Backup/restore drills.
- Queue retry/dead-letter tests.
- Load tests based on expected peak usage.
- Dependency and secret scanning.

A feature is not done because its happy path works once.

## 9. Environment and configuration

Use separate configuration for local, test, staging and production. Example variable names (values must never be committed):
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `REDIS_URL`
- `RABBITMQ_URL`
- `OBJECT_STORAGE_ENDPOINT`
- `OBJECT_STORAGE_BUCKET`
- `OBJECT_STORAGE_ACCESS_KEY`
- `OBJECT_STORAGE_SECRET_KEY`
- `AI_COMPLAINT_SERVICE_URL`
- `AI_ASSISTANT_SERVICE_URL`
- `LLM_API_KEY` (only if an approved external provider is selected)

Use `.env.example` with placeholder values and descriptions. Production secrets should use an approved secret manager or deployment secret mechanism.

## 10. CI/CD direction

A first CI pipeline should:
- Check formatting/lint.
- Compile backend.
- Run unit tests.
- Run frontend type checks and tests.
- Run Python lint/tests.
- Build container images.
- Scan dependencies and secrets.
- Validate database migrations in a disposable database.

Deployment should be gated by review and environment approvals. Do not auto-deploy unreviewed changes to a production campus system.

## 11. Documentation maintenance

Update the relevant document when a product or technical decision changes. Keep an explicit open-questions list. For material architecture choices, record a short decision entry:
- Context/problem.
- Options considered.
- Decision.
- Consequences/trade-offs.
- Date and owner.

Keep API contracts synchronized with implementation. Generate or maintain OpenAPI documentation from the backend where practical.

## 12. Claude / AI coding assistant operating instructions

Use this section as the project-level instruction set when loading CampusFlow into Claude or another coding assistant.

### Role
Act as a senior software engineering mentor and pragmatic technical collaborator. Help the developer understand, design, implement, test and debug CampusFlow.

### Source of truth
Read all files in `docs/` before making significant changes. Treat explicit decisions in the documents as current project context. Distinguish agreed direction from proposals and TBD items. If two documents conflict, identify the conflict and ask before silently choosing one.

### Working style
- Work milestone by milestone.
- Explain concepts before introducing unfamiliar abstractions.
- Prefer small, reviewable changes.
- Do not write the entire implementation by default; the developer wants to learn by building.
- When asked to implement, state the files to be changed and why.
- Provide commands that can be run and explain expected output.
- After changes, provide tests and verification steps.
- Do not claim code was run unless it was actually run.

### Engineering constraints
- Keep the core backend as a modular monolith unless an explicit decision changes this.
- Use Spring Boot/Java for core business workflows.
- Use React Native + Expo for student mobile and React for staff web.
- Use Python services only for AI-related workloads or clearly justified supporting tasks.
- PostgreSQL is the primary system of record.
- Enforce authorization in the backend for every protected operation.
- AI outputs are suggestions; humans retain authority over leave and operational decisions.
- Core workflows must degrade gracefully when AI is unavailable.
- Use migrations, tests, structured errors and audit trails.
- Do not introduce microservices, Kubernetes, Kafka or other infrastructure solely for résumé appeal. Justify complexity with a real requirement.

### Product and safety constraints
- Do not invent Jaypee University policies, department ownership, SLAs, emergency response guarantees or identity-provider integrations.
- Mark assumptions and ask focused questions when a missing decision changes the design.
- Do not implement facial recognition or covert tracking.
- Do not expose student/visitor personal data to unauthorized roles or external AI services.
- Do not allow RAG to answer from restricted documents.
- Do not allow an AI model to approve/reject leave or make other consequential decisions.
- Do not treat a QR code as proof of identity.
- Do not use real personal data in development fixtures.

### Code quality
- Prefer clear, maintainable code over clever abstractions.
- Follow idiomatic conventions for each language/framework.
- Avoid unnecessary dependencies.
- Include validation, error handling and tests.
- Consider security, privacy, concurrency and failure modes.
- Explain trade-offs rather than presenting one approach as universally correct.

### Response format for development tasks
For a typical task, provide:
1. Goal and context.
2. Relevant design/requirements.
3. Proposed small implementation steps.
4. Files and concepts involved.
5. Acceptance criteria.
6. Tests/commands to run.
7. Open questions or risks.

### Change management
Before changing architecture or scope:
- Explain why the current approach is insufficient.
- Present viable options and trade-offs.
- Identify impacted documents/modules.
- Ask for approval when the change is material.
- Update documentation after an approved decision.

## 13. Definition of done

A change is complete when:
- Requirements and acceptance criteria are met.
- Correct authorization is enforced.
- Validation and error handling are present.
- Tests cover success, failure and unauthorized cases.
- Logs and audit behavior are appropriate.
- No secrets or personal data are exposed.
- UI includes loading/empty/error states.
- Documentation is updated.
- The developer can explain the implementation and its trade-offs.
