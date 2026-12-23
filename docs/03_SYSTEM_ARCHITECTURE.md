# 03 — System Architecture

**Architecture direction:** modular monolith for core campus workflows, with separately deployable AI services where justified.  
**Status:** proposed baseline; validate against actual scale, team capacity, university infrastructure and integration constraints.

## 1. Architecture goals

- Provide a single authoritative backend for business rules and transactional data.
- Keep modules separated by domain so the codebase can evolve without premature microservices.
- Support mobile and web clients through versioned APIs.
- Isolate AI workloads and failures from core transactional workflows.
- Protect sensitive data through centralized authorization and auditable operations.
- Allow containerized local development and repeatable deployment.
- Leave a path toward multi-institution configuration without implementing distributed tenancy complexity prematurely.

## 2. High-level topology

```text
                 +---------------------------+
                 |     Student Mobile App    |
                 |    React Native + Expo    |
                 +-------------+-------------+
                               |
                               | HTTPS / JSON REST
                               v
+----------------------+  +----+-----------------------+
| Staff/Admin Web App  |->| API / Spring Security      |
| React                |  | Spring Boot Application   |
+----------------------+  +----+-----------------------+
                               |
             +-----------------+----------------------+
             |                 |                      |
             v                 v                      v
       Domain modules     Infrastructure         AI integration
       - Identity         - PostgreSQL           - complaint inference
       - Visitor          - Redis                - RAG assistant
       - Leave            - object storage       - Python/FastAPI
       - Complaints       - RabbitMQ             - model/retrieval layer
       - Lost & Found
       - Map
       - Mess
       - Guest House
       - Announcements
       - SOS
             |
             v
       Audit / notifications / background jobs
```

This is a logical diagram. It does not imply every module must be deployed as an independent service.

## 3. Technology baseline and rationale

| Layer | Proposed technology | Purpose |
|---|---|---|
| Student mobile | React Native + Expo | Shared mobile codebase and managed development workflow |
| Staff web | React | Browser-based role-specific dashboards |
| Core backend | Java + Spring Boot | Domain rules, REST APIs, security, transactions |
| Security | Spring Security | Authentication and authorization integration |
| Primary database | PostgreSQL | Transactional relational data |
| Geospatial | PostGIS | Spatial queries if required by map/navigation |
| Vector retrieval | pgvector | Embedding storage and similarity search for RAG |
| Cache | Redis | Cache, rate limiting support, short-lived state and coordination |
| Messaging | RabbitMQ | Background jobs and reliable asynchronous event handling |
| AI services | Python + FastAPI | NLP inference and RAG orchestration |
| Object storage | S3-compatible | Private storage for attachments and approved documents |
| Containers | Docker | Reproducible local and deployment environments |
| Source control | Git + GitHub | Version control, review and CI |

Do not add every technology on day one. Start with Spring Boot + PostgreSQL and add Redis, RabbitMQ, PostGIS, pgvector and object storage when a concrete use case requires them.

## 4. Backend organization

Use a modular monolith with explicit domain boundaries. Suggested logical modules:

- `identity`: users, institutional identity mapping, roles and scopes.
- `visitor`: visitor requests, passes and gate events.
- `leave`: leave requests, decisions and gate linkage.
- `complaint`: complaints, assignment, status transitions and comments.
- `lostfound`: listings, claims and moderation.
- `campusmap`: places, categories and map metadata.
- `mess`: menus and any approved meal workflows.
- `guesthouse`: rooms, bookings and check-in/out.
- `announcement`: notices and audience targeting.
- `notification`: in-app notifications and delivery attempts.
- `emergency`: SOS alerts and responder actions.
- `audit`: sensitive action records.
- `document`: file metadata, authorization and storage integration.
- `aiintegration`: calls to Python AI services and interpretation of suggestions.
- `institution`: institution configuration and master data.

A module should own its business rules and persistence boundaries. Avoid one giant service class or a generic repository layer that bypasses domain rules. Cross-module interactions should use explicit application services or domain events rather than arbitrary access to another module's tables.

### Suggested package pattern

```text
com.JaypeeHood
  identity/
    api/
    application/
    domain/
    infrastructure/
  visitor/
    api/
    application/
    domain/
    infrastructure/
  leave/
  complaint/
  ...
  shared/
    config/
    error/
    security/
    validation/
```

The exact package structure may change, but domain boundaries should remain recognizable.

## 5. API and request flow

1. Client sends HTTPS request with access credential.
2. Security layer authenticates the principal.
3. Authorization layer checks role, object ownership and scope.
4. API validates request shape and domain constraints.
5. Application service executes the use case.
6. Domain logic enforces state transitions and invariants.
7. Persistence layer commits the transaction.
8. Audit record and outbox event are written as appropriate.
9. Background workers deliver notifications or call non-critical integrations.
10. API returns a stable response with a resource identifier and current state.

Do not trust client-supplied `userId`, role, department, hostel or approval status. Derive actor identity from the authenticated principal and validate all scope claims against server-side records.

## 6. Synchronous versus asynchronous work

### Synchronous
Use request/response for:
- Login/session operations.
- Creating and reading ordinary records.
- Validating a visitor pass when low latency is required.
- Recording a leave decision.
- Updating complaint status.
- Reading current menu or announcement data.

### Asynchronous
Use background jobs/messages for:
- Push notification delivery.
- Email/SMS integration if approved.
- AI inference that is not needed to complete the transaction.
- Document parsing and embedding generation.
- Analytics aggregation and report generation.
- Retryable external integrations.

For important database changes that must trigger messages, consider the transactional outbox pattern: write the business change and an outbox event in the same database transaction, then publish the event asynchronously. Consumers should be idempotent.

## 7. AI service boundary

The Spring Boot backend remains authoritative for user identity, permissions, business state and audit records. Python services receive only the minimum necessary input.

### Complaint intelligence
- Spring Boot stores the complaint first.
- AI service receives sanitized text and permitted metadata.
- AI returns structured suggestions with model/version and confidence information.
- Backend stores the suggestions separately from human decisions.
- Authorized staff accept, edit or ignore suggestions.

If AI is unavailable, complaint creation and staff triage continue manually.

### RAG assistant
- Client asks a question.
- Backend authenticates user and determines document-access scope.
- RAG service retrieves only permitted document chunks.
- LLM generates a grounded response with source identifiers.
- Backend/client renders the response and source references.

Do not let the AI service independently decide which private student records a user can access.

## 8. Data architecture

PostgreSQL is the system of record. Use relational constraints for ownership, status and referential integrity. Keep operational records normalized enough to preserve correctness; introduce read models or denormalized aggregates only when measured query needs justify them.

Potential data groups:
- Identity: users, role assignments, scopes.
- Campus master data: institution, hostels, departments, gates, facilities, map places.
- Visitor: visitor request, pass token metadata, gate event.
- Leave: request, decision, attachment reference, gate event link.
- Complaint: complaint, assignment, status history, comments, AI suggestions.
- Lost/found: listing, claim, moderation event.
- Mess: menu, menu item, optional booking.
- Guest house: room, booking, booking event.
- Communication: announcement, audience, notification, delivery attempt.
- Emergency: alert, responder assignment/action.
- Documents/RAG: document metadata, versions, chunks, embeddings and ingestion status.
- Audit: append-oriented audit events.

Store uploaded file bytes in private object storage, not as large blobs in ordinary relational rows unless there is a specific reason. Store metadata, ownership, checksum, content type, size, storage key and access policy in PostgreSQL.

## 9. Authentication and authorization

The identity strategy is not finalized. Options include:
- University SSO/identity provider, if one exists and integration is approved.
- Institution-managed accounts.
- A controlled local account system for a pilot.

Do not assume an existing ERP or SSO integration exists. Investigate it.

Use short-lived access tokens or secure sessions with an appropriate refresh/session strategy. For browser clients, carefully evaluate secure, HttpOnly, SameSite cookies versus token storage; do not store long-lived sensitive tokens in insecure browser storage. Mobile credential storage should use platform secure storage. Exact mechanism depends on deployment and identity provider.

Authorization must combine:
- Role (what kind of work can the actor do?)
- Scope (which hostel, department, gate, institution or record?)
- Ownership (does this record belong to the student?)
- State (is this action valid in the current workflow state?)

## 10. File handling

- Accept only approved file types and sizes.
- Validate content rather than trusting filename or client MIME type.
- Generate server-side storage keys.
- Keep buckets/private objects non-public by default.
- Authorize every download or use short-lived signed URLs.
- Scan files where feasible.
- Strip unnecessary metadata from images where appropriate.
- Define retention and deletion rules.
- Never expose raw storage paths or credentials to clients.

## 11. Notifications and event handling

Represent notification intent separately from delivery attempts. A notification should have recipient, category, content/reference, creation time, read state and delivery state. Push delivery may fail or be delayed; the in-app inbox remains authoritative.

Use idempotency keys or unique event identifiers to prevent duplicate notifications after retries. Do not place sensitive details in lock-screen push text; use a neutral message that directs the user to the authenticated app.

## 12. Offline behavior

Offline support should be selective and explicit:
- Campus map data may be downloaded and cached.
- Previously viewed non-sensitive reference content may be cached with a freshness indicator.
- Request submission and approvals should normally require connectivity unless a carefully designed offline queue is approved.
- Never present a queued action as completed.
- If offline mutation is supported later, use client-generated operation IDs, server reconciliation, conflict handling and clear pending/synced/failed states.

## 13. Deployment environments

Recommended environments:
- **Local:** Docker Compose for database and infrastructure; backend and clients run locally or in containers.
- **Development:** shared non-production environment with synthetic/test data.
- **Staging:** production-like configuration for acceptance and security testing.
- **Production/pilot:** institution-approved hosting, access control, backups, monitoring and incident response.

Never use real student or visitor data in local development unless explicitly approved and protected. Use synthetic fixtures.

## 14. Observability and operations

Implement:
- Structured application logs with correlation/request IDs.
- Metrics for request latency, error rates, queue depth and job failures.
- Health/readiness endpoints.
- Monitoring for database storage, backups and connection saturation.
- Alerts for repeated notification failures, dead-letter messages and service outages.
- Audit log access controls and retention.
- Backup restoration drills, not merely backup creation.

Avoid logging passwords, tokens, QR secrets, full identity documents, emergency location payloads or unnecessary personal details.

## 15. Security threat considerations

| Threat | Mitigation direction |
|---|---|
| IDOR / object enumeration | Server-side ownership and scope checks; opaque IDs are not authorization |
| Forged/replayed QR | Signed or random opaque token, expiry, revocation, one-time/transition rules |
| Privilege escalation | Deny-by-default authorization, audited role changes |
| Malicious uploads | Size/type validation, scanning, private storage |
| Prompt injection in RAG | Treat retrieved content as untrusted data; instruction hierarchy and output checks |
| Data leakage through AI | Minimize payloads, enforce retrieval ACLs, redact sensitive fields |
| Notification duplication | Idempotent delivery and stable event IDs |
| Queue compromise | Authenticated broker, least-privilege credentials, message validation |
| Secrets leakage | Secret manager/environment injection; secret scanning |
| Abuse of SOS/QR endpoints | Rate limits, monitoring and abuse controls |

## 16. Scaling and future evolution

Start with a modular monolith. Consider extracting a module into a separate service only when there is a measurable reason: independent scaling, separate release cadence, strong isolation, specialized runtime, or team ownership. Likely candidates in the future include AI inference, notification delivery or document ingestion. Do not split services solely to appear “microservices-based.”

For future multi-institution support, introduce tenant/institution ownership consistently, enforce tenant isolation in every query and authorization path, and test cross-tenant access. Do not retrofit tenancy casually after production data exists.

## 17. Architecture decisions to record

Before implementation, record decisions for:
- Identity provider and session/token approach.
- Modular monolith boundaries.
- Database migration tool.
- API versioning and error format.
- Object storage provider and signed-download design.
- Queue/outbox strategy.
- AI model/provider and privacy controls.
- RAG chunking, embedding and evaluation strategy.
- Push notification provider.
- Offline map technology and licensing.
- Hosting, backups, monitoring and data residency.
