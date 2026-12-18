# 02 — Product Requirements and Workflows

**Status:** Baseline requirements for discovery and implementation planning. Policy-dependent details are intentionally marked **TBD**.

## 1. Requirement conventions

- **FR** = functional requirement.
- **NFR** = non-functional requirement.
- **P0** = essential for a safe/useful initial release.
- **P1** = valuable, but may follow the first usable release.
- **P2** = later enhancement.
- **TBD** = must be decided with stakeholders.

Priorities below are recommendations, not a finalized release commitment. Each requirement should eventually have an owner, acceptance test and release assignment.

## 2. Actors and authorization model

### 2.1 Roles

| Role | Typical responsibility |
|---|---|
| Student | Use services, submit requests, track own records |
| Warden | Review hostel-scoped leave and other assigned workflows |
| Security guard | Verify visitor passes and record gate events |
| Mess operator/admin | Publish menu and manage approved mess workflows |
| Guest-house operator/admin | Manage rooms and booking lifecycle |
| Department operator | Handle complaints assigned to their department |
| University administrator | Configure institution, users, roles and master data |
| Platform operator | Operate infrastructure; access business data only when authorized |

A person may hold more than one role. The authorization system must evaluate the user's active roles and assigned scope, not merely whether a role name exists.

### 2.2 Authorization principles

1. Deny by default.
2. Students can access only their own records unless an explicit sharing rule applies.
3. Staff access is limited by assigned hostel, department, gate, facility or administrative scope.
4. Administrative access is separated from routine operational access.
5. Sensitive actions require an authenticated actor and an audit record.
6. Do not expose unrestricted student directories or personal details to all staff.
7. Role assignment and privilege changes must be auditable.
8. Backend authorization is authoritative; hiding a frontend button is not security.

### 2.3 Example permission matrix

This is a starting point and must be refined with the university.

| Capability | Student | Warden | Guard | Mess | Guest house | Dept. operator | Admin |
|---|---:|---:|---:|---:|---:|---:|---:|
| View own profile | Yes | Limited | Limited | No | No | Limited | Authorized |
| Create visitor pass | Yes | Oversight | No | No | No | No | Configure |
| Verify visitor pass | No | Optional | Yes | No | No | No | Audit |
| Create leave request | Yes | No | No | No | No | No | Configure |
| Decide leave request | No | Yes, scoped | No | No | No | No | Policy-defined |
| View gate leave status | Own status | Scoped | Minimum needed | No | No | No | Authorized |
| Create complaint | Yes | Yes, if allowed | No | Yes, if allowed | No | Yes, if allowed | Yes |
| Resolve assigned complaint | No | If assigned | No | If assigned | If assigned | Yes | Authorized |
| Publish mess menu | No | No | No | Yes | No | No | Configure |
| Manage guest-house rooms | No | No | No | No | Yes | No | Authorized |
| Publish announcement | No | Scoped if allowed | No | Scoped if allowed | No | Scoped if allowed | Yes |
| Manage roles/settings | No | No | No | No | No | No | Yes |

“Limited” means only fields needed for the user's operational task. Exact permissions must be specified at API and field level.

## 3. Cross-cutting functional requirements

- **FR-CROSS-01 (P0):** The system shall authenticate users before access to protected functions.
- **FR-CROSS-02 (P0):** The backend shall enforce role- and scope-based authorization on every protected operation.
- **FR-CROSS-03 (P0):** The system shall validate all client input on the server.
- **FR-CROSS-04 (P0):** The system shall record actor, action, target, timestamp and relevant outcome for sensitive operations.
- **FR-CROSS-05 (P0):** The system shall expose clear status and error information without leaking secrets or internal stack traces.
- **FR-CROSS-06 (P0):** The system shall support pagination/filtering for potentially large lists.
- **FR-CROSS-07 (P0):** The system shall maintain timestamps consistently, storing instants in UTC and displaying them in the institution/user's configured timezone.
- **FR-CROSS-08 (P1):** The system should support configurable institutional branding and policy values.
- **FR-CROSS-09 (P1):** The system should provide an in-app notification inbox even if push delivery fails.
- **FR-CROSS-10 (P1):** The system should provide export/report capabilities only to authorized roles and with privacy safeguards.

## 4. Visitor management requirements

### 4.1 Student flow
1. Student opens visitor management.
2. Student enters required visitor details and intended visit window.
3. Server validates eligibility, allowed dates and policy constraints.
4. Server creates a pending/active pass according to policy.
5. A secure QR token is generated and displayed.
6. Student can view, cancel or inspect the pass while permitted.
7. Student receives a notification when the visitor is checked in, if enabled.

### 4.2 Security flow
1. Guard authenticates to an authorized security interface.
2. Guard scans QR or enters a verification code.
3. Backend validates token authenticity, expiry, revocation, intended gate and pass state.
4. Guard sees only the minimum information needed to verify the visit.
5. Guard follows the institution's human identity-check procedure.
6. Guard records entry or exit; duplicate/replayed transitions are rejected or flagged.
7. The system records the guard, gate, time and result.

### 4.3 Requirements
- **FR-VIS-01 (P0):** A student shall create a visitor request with institution-approved required fields.
- **FR-VIS-02 (P0):** The server shall issue an unpredictable, time-bounded verification token; do not encode sensitive personal data in the QR payload.
- **FR-VIS-03 (P0):** Authorized guards shall validate a pass and record permitted gate events.
- **FR-VIS-04 (P0):** Expired, revoked, invalid and already-consumed passes shall be distinguishable to authorized staff.
- **FR-VIS-05 (P0):** The system shall prevent unauthorized users from enumerating passes.
- **FR-VIS-06 (P1):** Students should see their visitor pass history and current state.
- **FR-VIS-07 (P1):** The system should notify the student of relevant visitor events.
- **FR-VIS-08 (P1):** Authorized staff should be able to search/filter visitor events within their scope.
- **FR-VIS-09 (P1):** The system should support policy-configured visit limits, time windows and approval requirements.

### 4.4 Business rules to validate
Visitor age restrictions, number of visitors, visiting hours, permitted days, approval needs, ID checks, gate assignment, repeat visits, emergency exceptions, retention period and whether a pass supports one entry or multiple entry/exit transitions.

## 5. Leave management requirements

### 5.1 Normal leave workflow
1. Student submits reason, destination, departure and expected return details.
2. Server checks required fields and policy constraints.
3. Request enters the configured review queue.
4. Warden reviews details and may approve, reject or request clarification.
5. Student receives the decision and any recorded reason.
6. Approved leave may be presented to security for gate verification.
7. Departure and return events are recorded according to policy.
8. Overdue-return handling, if any, follows an approved institutional procedure.

### 5.2 Emergency leave workflow
Emergency requests may be visibly prioritized and trigger a defined notification/escalation path. The platform must not imply that merely submitting an emergency request guarantees approval or a human response. The institution must define a staffed response process, backup contacts, acknowledgement expectations and escalation rules.

### 5.3 Requirements
- **FR-LEAVE-01 (P0):** Students shall submit leave requests using the institution-approved fields.
- **FR-LEAVE-02 (P0):** The system shall distinguish normal and emergency request types.
- **FR-LEAVE-03 (P0):** Authorized reviewers shall approve, reject or request clarification.
- **FR-LEAVE-04 (P0):** Every decision shall record the reviewer, timestamp and decision details.
- **FR-LEAVE-05 (P0):** Students shall see current status and decision history for their own requests.
- **FR-LEAVE-06 (P0):** Security staff shall see only the minimum approved leave information required for gate operations.
- **FR-LEAVE-07 (P1):** The system should support emergency notifications and escalation according to a configured policy.
- **FR-LEAVE-08 (P1):** The system should record departure and return gate events where the university adopts this process.
- **FR-LEAVE-09 (P1):** The system should support attachment upload with file type/size limits and secure access.
- **FR-LEAVE-10 (P2):** The system may provide aggregate processing-time reports to authorized administrators.

### 5.4 Explicit safety constraint
No AI model may approve, reject or rank a student's leave entitlement. AI may assist with text extraction or administrative summaries only if separately approved and validated. Human authorization remains mandatory.

## 6. Complaint management requirements

### 6.1 Workflow
1. Student selects category and location, enters description and optional evidence.
2. System creates a complaint with a unique reference and initial status.
3. AI may suggest category, priority, department and similar cases.
4. Student sees the submitted complaint and status.
5. Authorized staff triage, assign and update the complaint.
6. Assigned team records work notes and resolution.
7. Student receives updates and may confirm resolution or reopen within policy.
8. Authorized administrators view aggregate trends.

### 6.2 Requirements
- **FR-COMP-01 (P0):** Students shall submit a complaint with description and required classification/location fields.
- **FR-COMP-02 (P0):** The system shall create a unique complaint reference and timestamp.
- **FR-COMP-03 (P0):** Authorized staff shall assign, reassign and update complaints within their scope.
- **FR-COMP-04 (P0):** Status transitions shall be validated against an explicit state machine.
- **FR-COMP-05 (P0):** Students shall view their own complaint status and permitted updates.
- **FR-COMP-06 (P1):** The system should support evidence attachments.
- **FR-COMP-07 (P1):** The system should support comments/clarification with privacy controls.
- **FR-COMP-08 (P1):** AI may suggest category, priority, department and similar complaints.
- **FR-COMP-09 (P1):** Staff shall be able to accept, edit or ignore AI suggestions.
- **FR-COMP-10 (P1):** Authorized users should view aggregate recurring-issue reports.
- **FR-COMP-11 (P2):** The system may support SLA alerts after service owners define measurable SLAs.

### 6.3 Suggested states
`SUBMITTED → TRIAGED → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED`

Alternative transitions may include `NEEDS_INFORMATION`, `REOPENED`, `REJECTED` (with reason) and `CANCELLED`. The final state machine must be approved by service owners. Every transition should record actor, time and optional reason.

## 7. Lost-and-found requirements

- **FR-LF-01 (P1):** Users with permission shall create a lost or found listing.
- **FR-LF-02 (P1):** Listings shall include description, date, approximate location and optional image.
- **FR-LF-03 (P1):** Users shall search/filter active listings.
- **FR-LF-04 (P1):** The system shall support a privacy-preserving contact or claim process.
- **FR-LF-05 (P1):** Authorized users shall moderate inappropriate or fraudulent listings.
- **FR-LF-06 (P1):** A listing shall be markable as recovered/claimed/expired.
- **FR-LF-07 (P1):** Claim handover rules shall be defined to reduce false claims.

## 8. Campus map requirements

- **FR-MAP-01 (P1):** Users shall browse/search approved campus places.
- **FR-MAP-02 (P1):** Each place may show name, category, description, building/area and accessibility notes.
- **FR-MAP-03 (P1):** Users shall view a place on a campus map.
- **FR-MAP-04 (P1):** The app should support offline access to downloaded map data where technically and legally feasible.
- **FR-MAP-05 (P2):** The app may provide route guidance between mapped places.
- **FR-MAP-06 (P1):** Administrators shall manage map points and publish updates.

Map provider, licensing, indoor navigation, accessibility routing and offline route computation remain open.

## 9. Mess requirements

- **FR-MESS-01 (P1):** Authorized mess staff shall publish and update menus and service timings.
- **FR-MESS-02 (P1):** Students shall view current and upcoming menus.
- **FR-MESS-03 (P2):** The system may support guest-meal requests/bookings if policy and capacity rules are defined.
- **FR-MESS-04 (P2):** The system may collect feedback and route mess complaints.
- **FR-MESS-05 (P2):** Booking cut-offs, cancellations, payment and attendance must not be implemented until explicitly scoped.

## 10. Guest-house requirements

- **FR-GH-01 (P1):** Authorized staff shall manage room inventory and availability.
- **FR-GH-02 (P1):** Eligible users shall submit booking requests with approved guest/stay details.
- **FR-GH-03 (P1):** Authorized staff shall approve, reject or request clarification.
- **FR-GH-04 (P1):** The system shall prevent conflicting confirmed reservations for the same room/time.
- **FR-GH-05 (P1):** Staff shall record check-in and check-out.
- **FR-GH-06 (P1):** Users shall view permitted booking status/history.
- **FR-GH-07 (P2):** Payment integration may be considered only after finance, refund and reconciliation requirements are approved.

## 11. Announcements and notifications

- **FR-NOT-01 (P1):** Authorized staff shall create announcements with audience, content and optional validity window.
- **FR-NOT-02 (P1):** Audience targeting shall be enforced by the backend.
- **FR-NOT-03 (P1):** Users shall view announcements intended for them.
- **FR-NOT-04 (P1):** The system shall maintain an in-app notification record.
- **FR-NOT-05 (P1):** Push delivery shall be retried safely and shall not create duplicate business actions.
- **FR-NOT-06 (P1):** Emergency announcements shall have a clearly defined authorized publisher role.

## 12. Emergency/SOS requirements

- **FR-SOS-01 (P1):** A permitted student shall be able to initiate an emergency alert.
- **FR-SOS-02 (P1):** The system shall notify configured responders through approved channels.
- **FR-SOS-03 (P1):** Location sharing, if used, shall be explicit, purpose-limited and permission-aware.
- **FR-SOS-04 (P1):** Authorized responders shall be able to acknowledge and update alert status.
- **FR-SOS-05 (P1):** The system shall log alert and responder actions.
- **FR-SOS-06 (P0 before launch):** The institution shall approve the responder roster, escalation procedure, operating hours and fallback channel.
- **FR-SOS-07 (P0 before launch):** The UI shall state what the alert does and shall not imply guaranteed rescue or emergency-service dispatch.

## 13. RAG campus assistant requirements

- **FR-RAG-01 (P1):** The assistant shall retrieve from an approved, versioned corpus of institutional documents.
- **FR-RAG-02 (P1):** Answers shall include source references when source material supports the answer.
- **FR-RAG-03 (P1):** The assistant shall indicate when evidence is missing, conflicting or outdated.
- **FR-RAG-04 (P1):** The assistant shall not expose documents or records beyond the user's authorization.
- **FR-RAG-05 (P1):** Administrators shall be able to add, replace, deactivate and re-index approved documents.
- **FR-RAG-06 (P1):** The system shall log privacy-safe evaluation data and operational errors.
- **FR-RAG-07 (P1):** The assistant shall resist prompt injection contained in retrieved documents and user prompts.
- **FR-RAG-08 (P1):** Users shall be able to report an incorrect or unhelpful answer.

## 14. Non-functional requirements

### Security
- **NFR-SEC-01:** TLS for all network traffic outside trusted local development.
- **NFR-SEC-02:** Passwords, if locally managed, must use a modern adaptive password hash; never store plaintext passwords.
- **NFR-SEC-03:** Secrets must be stored outside source control.
- **NFR-SEC-04:** Authorization must be checked server-side for object and field access.
- **NFR-SEC-05:** Uploads must be size/type constrained, scanned where feasible, stored privately and served through authorized access.
- **NFR-SEC-06:** Rate-limit authentication, QR validation and other abuse-prone endpoints.
- **NFR-SEC-07:** Sensitive actions and administrative changes must be auditable.
- **NFR-SEC-08:** Security logs must avoid unnecessary personal data and secrets.

### Privacy
- **NFR-PRIV-01:** Collect only data required for the stated workflow.
- **NFR-PRIV-02:** Define purpose, access, retention and deletion for visitor, leave, complaint, SOS and uploaded-document data.
- **NFR-PRIV-03:** Restrict access to identity documents and emergency location information.
- **NFR-PRIV-04:** Provide clear notices for data use and optional permissions.
- **NFR-PRIV-05:** Do not use personal data for unrelated model training without proper authorization and governance.

### Reliability and performance
- **NFR-REL-01:** Core transactional workflows must remain usable if AI services are down.
- **NFR-REL-02:** Mutating APIs should use idempotency protection where retries could duplicate actions.
- **NFR-REL-03:** Background jobs and notifications should retry with bounded backoff and dead-letter handling.
- **NFR-PERF-01:** Establish measurable response-time targets after expected user counts and hosting constraints are known.
- **NFR-PERF-02:** Paginate large datasets and index common filters.
- **NFR-PERF-03:** Avoid blocking user requests on slow external AI calls.

### Usability and accessibility
- **NFR-UX-01:** Forms shall explain required fields and validation errors.
- **NFR-UX-02:** Every important screen shall have loading, empty, success and error states.
- **NFR-UX-03:** Critical actions shall have confirmation or reversible safeguards where appropriate.
- **NFR-UX-04:** Support readable typography, sufficient contrast and screen-reader labels.
- **NFR-UX-05:** Design for variable network quality and low-end supported devices.

### Maintainability and portability
- **NFR-MAINT-01:** Separate domain logic from transport and persistence concerns.
- **NFR-MAINT-02:** Use automated tests and CI checks.
- **NFR-MAINT-03:** Keep environment-specific configuration outside source code.
- **NFR-MAINT-04:** Document migrations, operational procedures and architectural decisions.
- **NFR-PORT-01:** Use portable containerized services where practical.
- **NFR-PORT-02:** Avoid provider-specific dependencies unless their benefits and exit costs are documented.

## 15. Acceptance criteria examples

### Visitor pass
- A valid authorized student can create a pass with valid dates.
- Invalid fields are rejected with actionable messages.
- A guard can validate the pass within their assigned scope.
- Expired/revoked/replayed tokens cannot create a new entry event.
- Each successful or failed verification is logged appropriately.
- A student cannot view another student's pass by changing an identifier.

### Leave request
- A student can submit a request and see its state.
- Only an authorized reviewer can decide it.
- The decision records reviewer and time.
- A guard sees only approved gate-relevant information.
- An AI service outage does not block submission or decision.

### Complaint
- A complaint is assigned a unique reference.
- Only authorized staff can update assignment/status.
- Every transition is recorded.
- AI suggestions are visibly suggestions and can be overridden.
- Student data is not exposed to unrelated departments.

### RAG assistant
- An answer is grounded in approved source passages.
- The answer exposes its sources.
- If evidence is insufficient, it says so.
- A user cannot retrieve restricted content through prompt manipulation.
- Evaluation includes correct, incorrect, ambiguous and out-of-scope questions.

## 16. Discovery checklist

Before committing an MVP, interview students and representatives from wardens, guards, mess, guest house, maintenance, IT and administration. Observe existing workflows and collect approved policy documents. For each workflow establish:
- Who may initiate it?
- What fields/documents are required?
- Who owns each step?
- What are the valid state transitions?
- What exceptions exist?
- What notification is required?
- What records are legally/institutionally required?
- How long is data retained?
- What happens when the network or system is unavailable?
- What constitutes successful completion?
