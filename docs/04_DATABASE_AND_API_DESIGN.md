# 04 — Database and API Design

**Status:** Conceptual baseline. This document defines entities, invariants and API conventions; final schema and endpoint contracts should follow validated workflows.

## 1. Design principles

1. PostgreSQL is the authoritative store for transactional business data.
2. Use foreign keys, unique constraints, check constraints and transactions to enforce invariants.
3. Use server-generated identifiers; never rely on sequential IDs as authorization.
4. Store timestamps as timezone-aware instants (normally UTC); format for the user at the client.
5. Keep personal data purpose-limited and scope access at query and service layers.
6. Record workflow history rather than overwriting important decisions without trace.
7. Store file bytes in private object storage and metadata in the database.
8. Treat AI output as a separate suggestion record, not as the canonical business value.
9. Add indexes based on known query patterns and measured query plans.
10. Use database migrations; do not manually mutate production schema.

## 2. Naming and common columns

Suggested conventions:
- Tables and columns: `snake_case`.
- Primary key: UUID (`id`) unless a documented reason supports another type.
- Timestamps: `created_at`, `updated_at`; event/history tables also use `occurred_at`.
- Actor references: `created_by`, `updated_by`, `acted_by` where relevant.
- Soft deletion only where restoration/audit needs justify it; otherwise use explicit lifecycle states and retention jobs.
- Enumerated states should be controlled by application/domain rules and optionally database constraints.

Common audit fields do not replace a dedicated audit-event record for sensitive actions.

## 3. Conceptual entity model

### 3.1 Institution and campus structure
- `institution`: institution identity, slug, configuration and lifecycle.
- `campus`: campus/physical site belonging to an institution.
- `hostel`: hostel/building and institution/campus relationship.
- `department`: service or academic department.
- `gate`: controlled entry/exit point.
- `campus_place`: map location with category, coordinates and descriptive metadata.

For a single-institution pilot, some tenant columns may appear redundant. Keeping institution ownership explicit can ease future portability, but tenant isolation must be designed and tested end-to-end before multi-tenant use.

### 3.2 Identity
- `user_account`: login identity, status and authentication-provider subject.
- `user_profile`: minimum profile attributes needed by workflows.
- `role`: role definition.
- `user_role`: role assignment, effective dates and assigning administrator.
- `access_scope`: scope type and scope identifier (e.g. hostel, department, gate).
- `user_role_scope`: maps a role assignment to its permitted scope.
- `student_record`: institution-specific student reference and hostel association, if needed.
- `staff_record`: staff identifier and department/operational assignment, if needed.

Avoid copying a complete ERP record into JaypeeHood. Store a stable external identifier and only the attributes necessary for authorized operations.

### 3.3 Visitor management
- `visitor_request`: student owner, visitor details, intended visit window, status and policy snapshot/reference.
- `visitor_pass`: request reference, hashed token or token identifier, validity window, revocation and use policy.
- `visitor_gate_event`: pass, gate, event type (entry/exit/denied), guard actor, timestamp and outcome.

Do not store the raw QR secret if a hashed opaque token can be used. QR payload should contain a random verification token or signed reference, not a visitor's personal details.

### 3.4 Leave management
- `leave_request`: student, type, reason, destination, departure/return window, status and submission time.
- `leave_decision`: reviewer, decision, reason and timestamp.
- `leave_attachment`: secure file metadata association.
- `leave_gate_event`: approved leave reference, gate, event type, guard and timestamp.

Keep decision history immutable or append-only. If a decision is corrected, record a superseding event rather than erasing history.

### 3.5 Complaints
- `complaint`: creator, category, description, location, priority, status and current assignment.
- `complaint_assignment`: department/team/assignee, assigning actor and time.
- `complaint_status_history`: previous/new state, actor, time and reason.
- `complaint_comment`: author, content, visibility and timestamp.
- `complaint_attachment`: secure file metadata.
- `complaint_ai_suggestion`: model/version, suggested category/priority/department, confidence/evidence and review state.

Do not overwrite a staff-selected category or priority when an AI result arrives. Persist model output separately.

### 3.6 Lost and found
- `lost_found_listing`: creator, listing type, description, approximate location, event date, status and visibility.
- `lost_found_image`: attachment reference.
- `lost_found_claim`: claimant, evidence/claim state, reviewer and resolution.
- `lost_found_moderation_event`: moderation actor, action and reason.

### 3.7 Mess
- `mess_location`: mess/cafeteria identity and service scope.
- `mess_menu`: service date/period, publication status and publisher.
- `mess_menu_item`: meal/category/item, dietary/allergen notes where verified.
- Optional `meal_booking`: only if booking is confirmed in scope; include status, capacity and cancellation history.

Allergen and dietary information must be verified and clearly sourced; do not infer it from menu text.

### 3.8 Guest house
- `guest_house`: facility identity and policy configuration.
- `guest_house_room`: room identifier, capacity, availability state and facility.
- `guest_house_booking`: requester, guest/stay details, requested dates and status.
- `guest_house_booking_event`: approval/rejection/check-in/check-out/cancellation history.

Use transactional conflict protection so two confirmed bookings cannot reserve the same room for overlapping time ranges. PostgreSQL exclusion constraints may be appropriate for date/time range overlap.

### 3.9 Announcements and notifications
- `announcement`: publisher, title/body, publication window and status.
- `announcement_audience`: target type and target identifier.
- `notification`: recipient, category, reference, read state and creation time.
- `notification_delivery`: channel, attempt count, result and next retry time.

Avoid embedding sensitive details in push payloads.

### 3.10 Emergency
- `emergency_alert`: initiator, alert type, state, created time and permitted location reference.
- `emergency_responder_assignment`: responder, assignment and acknowledgement.
- `emergency_event`: append-only action/status history.

Emergency location must have narrow access, short retention and explicit purpose.

### 3.11 Documents and RAG
- `knowledge_document`: title, source owner, classification/access scope, current version and lifecycle.
- `knowledge_document_version`: version, checksum, storage reference, ingestion status and timestamps.
- `knowledge_chunk`: document version, chunk index, text or storage reference, metadata and embedding.
- `knowledge_ingestion_job`: processing state, errors and retry information.
- `rag_feedback`: user feedback and safe evaluation metadata.

If pgvector is used, embedding dimensions and model identity must be versioned. Re-embedding with a different model requires a controlled migration/re-index strategy.

### 3.12 Audit
- `audit_event`: actor, action, target type/id, timestamp, outcome, request/correlation ID and minimal contextual metadata.

Audit events should be append-oriented and protected from ordinary user modification. Define who can inspect them and for how long.

## 4. Key relationships (simplified)

```text
institution 1---N campus 1---N hostel
institution 1---N department
user_account 1---1 user_profile
user_account N---N role (through user_role)
user_role 1---N user_role_scope

user_account 1---N visitor_request
visitor_request 1---N visitor_pass
visitor_pass 1---N visitor_gate_event

user_account 1---N leave_request
leave_request 1---N leave_decision
leave_request 1---N leave_gate_event

user_account 1---N complaint
complaint 1---N complaint_assignment
complaint 1---N complaint_status_history
complaint 1---N complaint_comment
complaint 1---N complaint_ai_suggestion

guest_house 1---N guest_house_room
guest_house_room 1---N guest_house_booking (over time)
knowledge_document 1---N knowledge_document_version
knowledge_document_version 1---N knowledge_chunk
```

This is conceptual, not a final ERD. Cardinality, nullable relationships and ownership rules must be validated against actual use cases.

## 5. Important invariants and constraints

- A user cannot create or read another user's private request by changing a URL identifier.
- A visitor pass must be valid, unrevoked and within its permitted time window at verification.
- Gate transitions must be legal for the pass state; duplicate scans must not silently create duplicate events.
- Only authorized reviewers can create leave decisions.
- A leave decision must reference the reviewer and the request state at decision time.
- Complaint state changes must follow the approved transition graph.
- A complaint assignment must belong to an authorized department/scope.
- A guest-house room cannot have overlapping confirmed bookings.
- An announcement audience must resolve only to valid institution-scoped targets.
- A RAG chunk inherits the access classification of its source document.
- An AI suggestion must include model/version and must not overwrite a human decision.
- Deleting a user must not silently destroy legally/operationally required audit history; use approved anonymization/retention procedures.

## 6. Indexing guidance

Potential indexes, subject to query-plan review:
- `user_account`: unique normalized login/provider subject.
- `user_role`: user and active role lookup.
- `visitor_pass`: token hash unique; validity/state lookup.
- `visitor_gate_event`: pass/time and gate/time.
- `leave_request`: student/status/created time; reviewer queue status/created time.
- `complaint`: status/department/created time; creator/created time; location/category.
- `complaint_status_history`: complaint/time.
- `guest_house_booking`: room/date range and status.
- `announcement`: publication status/window.
- `notification`: recipient/read state/created time.
- `campus_place`: category and geospatial index if PostGIS is used.
- `knowledge_chunk`: vector index and document/version filters if pgvector is used.

Do not create indexes blindly. Every index adds write and storage cost.

## 7. API conventions

### 7.1 General
- Base path: `/api/v1`
- Transport: HTTPS
- Payload: JSON unless uploading a file.
- Use plural resource names.
- Use stable IDs.
- Paginate collection endpoints.
- Use consistent error objects.
- Validate input on the server.
- Return `201 Created` for successful resource creation where appropriate.
- Use `202 Accepted` for genuinely asynchronous processing.
- Use `409 Conflict` for state/version conflicts.
- Use `403 Forbidden` for authenticated but unauthorized operations; `404 Not Found` may be preferable where revealing resource existence would leak information.

### 7.2 Example error shape

```json
{
  "type": "https://JaypeeHood.example/errors/validation",
  "title": "Validation failed",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "detail": "One or more fields are invalid.",
  "fieldErrors": [
    {
      "field": "expectedReturnAt",
      "code": "MUST_BE_AFTER_DEPARTURE",
      "message": "Expected return must be after departure."
    }
  ],
  "traceId": "server-generated-correlation-id"
}
```

The example domain is illustrative and must not be used as a real public URL.

### 7.3 Pagination
Prefer cursor pagination for high-volume event feeds and stable ordering. Offset pagination may be acceptable for small administrative tables. Return explicit pagination metadata and enforce maximum page sizes.

### 7.4 Idempotency and concurrency
Use idempotency keys for retry-prone creation operations where duplicate requests are harmful. Use optimistic locking/version columns or conditional updates for concurrent state transitions. A second approval attempt should not silently overwrite the first.

## 8. Proposed API surface

These are resource directions, not final endpoint commitments.

| Domain | Example endpoint | Purpose |
|---|---|---|
| Identity | `GET /me` | Current user's permitted profile/context |
| Visitor | `POST /visitor-requests` | Create visitor request |
| Visitor | `GET /visitor-requests` | List own or scoped requests |
| Visitor | `POST /visitor-passes/verify` | Validate QR token for guard |
| Visitor | `POST /visitor-passes/{id}/gate-events` | Record authorized event |
| Leave | `POST /leave-requests` | Submit leave |
| Leave | `GET /leave-requests` | List own/scoped requests |
| Leave | `POST /leave-requests/{id}/decisions` | Record reviewer decision |
| Leave | `POST /leave-requests/{id}/gate-events` | Record departure/return |
| Complaint | `POST /complaints` | Create complaint |
| Complaint | `GET /complaints` | List own/scoped complaints |
| Complaint | `POST /complaints/{id}/assignments` | Assign/reassign |
| Complaint | `POST /complaints/{id}/transitions` | Change status |
| Complaint | `POST /complaints/{id}/comments` | Add comment |
| Lost/found | `POST /lost-found-listings` | Create listing |
| Lost/found | `GET /lost-found-listings` | Search listings |
| Map | `GET /campus-places` | Browse map places |
| Mess | `GET /mess/menus` | Read published menus |
| Guest house | `POST /guest-house/bookings` | Request booking |
| Guest house | `POST /guest-house/bookings/{id}/decisions` | Process booking |
| Announcements | `GET /announcements` | Read targeted announcements |
| Admin | `POST /announcements` | Publish announcement |
| Notifications | `GET /notifications` | Read inbox |
| Notifications | `POST /notifications/{id}/read` | Mark read |
| SOS | `POST /emergency-alerts` | Create alert |
| SOS | `POST /emergency-alerts/{id}/events` | Responder action |
| RAG | `POST /assistant/messages` | Ask grounded question |
| Admin/RAG | `POST /knowledge-documents` | Register approved source |

The exact request/response schemas, permissions and state transitions must be specified before frontend integration.

## 9. Example request/response contracts

### Create complaint — illustrative request

```json
{
  "categoryId": "uuid",
  "locationId": "uuid",
  "description": "Wi-Fi is unavailable in my room.",
  "attachmentIds": []
}
```

Illustrative response:

```json
{
  "id": "uuid",
  "reference": "CF-CMP-000001",
  "status": "SUBMITTED",
  "createdAt": "2026-12-18T17:00:00Z"
}
```

### Leave decision — illustrative request

```json
{
  "decision": "APPROVED",
  "reason": "Approved according to the applicable leave policy."
}
```

The server derives the reviewer from authentication. The client must not submit an arbitrary reviewer ID.

### RAG response — illustrative shape

```json
{
  "answer": "According to the retrieved hostel handbook ...",
  "grounded": true,
  "sources": [
    {
      "documentId": "uuid",
      "documentTitle": "Hostel Handbook",
      "version": 3,
      "section": "Visitor Policy"
    }
  ],
  "limitations": []
}
```

Do not expose internal storage keys or unauthorized source text.

## 10. File upload API direction

A safer pattern is:
1. Client requests an upload authorization for a specific purpose and resource.
2. Backend checks permission and returns a short-lived upload target or accepts a streamed upload.
3. File is quarantined/validated/scanned.
4. Backend records metadata and associates the attachment with the resource.
5. Authorized viewers request a download through a permission-checked endpoint.

Never trust a client-provided storage key or allow arbitrary public uploads.

## 11. API security checklist

- Authentication required on protected routes.
- Object ownership and scope checked for every resource.
- Field-level filtering for sensitive staff views.
- Rate limits on login, QR verification, SOS and assistant endpoints.
- Request size and upload limits.
- Input validation and output encoding.
- CORS restricted to known clients.
- CSRF protection if cookie-based browser sessions are used.
- Secrets and internal error details never returned.
- Audit sensitive actions.
- OpenAPI specification generated and reviewed.
- Contract tests cover authorization failures as well as success cases.

## 12. Migration and data lifecycle

Use a migration tool such as Flyway or Liquibase (choose one before implementation). Migrations should be versioned, reviewed and tested against both an empty database and a realistic previous schema. Define retention, export, correction and deletion processes for each personal-data category before production use.
