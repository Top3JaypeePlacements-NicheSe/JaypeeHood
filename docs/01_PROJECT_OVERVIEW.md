# 01 — Project Overview

**Project:** JaypeeHood  
**Formal title:** JaypeeHood — Integrated Campus Operations and Hostel Management System  
**Initial target:** Jaypee University, Guna  
**Document status:** Working product definition; institutional discovery and MVP validation remain open.

## 1. Executive summary

JaypeeHood is a centralized platform intended to simplify the everyday administrative and service workflows of a university campus. It connects students with authorized university personnel and service teams through a student-facing mobile application and role-specific staff web dashboards.

The platform aims to replace or complement fragmented processes—such as paper registers, manual approvals, phone calls, messaging groups and disconnected departmental tools—with traceable digital workflows. Examples include registering a visitor before arrival, requesting hostel leave, submitting and tracking a maintenance complaint, checking the mess menu, requesting guest-house accommodation, finding campus facilities, and receiving official announcements.

JaypeeHood is not simply a notice board or CRUD application. Its value comes from workflow orchestration: a request is submitted, validated, assigned, reviewed by an authorized person, acted upon, recorded and made visible to the appropriate participants. Every sensitive action should have clear ownership and an audit trail.

The initial implementation is intended for one university context, but the design should avoid hardcoding institution-specific policies. A future multi-institution version could support separate university tenants, configurable roles, departments, hostels, workflows, branding and policy settings. Multi-tenancy is a future architectural consideration, not a claim that the first release already supports multiple universities.

## 2. Problem statement

Campus services commonly involve multiple stakeholders and hand-offs. A student may need to contact a warden for leave, a guard for visitor verification, a maintenance team for a repair, or a guest-house administrator for accommodation. Information may be distributed across registers, calls, forms and separate communication channels.

This creates potential problems:
- Students may not know the correct process, contact or current status of a request.
- Staff may receive incomplete requests or duplicate complaints.
- Approvals and hand-offs may be difficult to track.
- Visitor and gate records may be fragmented.
- Announcements may not reach the relevant audience consistently.
- Service teams may lack a consolidated view of pending work and recurring issues.
- Official rules and answers may be difficult for students to find.

These are problem hypotheses to validate through interviews and observation at the target institution. JaypeeHood must not claim that a specific current university process is inefficient until it has been investigated.

## 3. Vision

Create a dependable digital campus layer through which students can access campus services and authorized staff can manage operational workflows with clear accountability, timely communication and appropriate data protection.

## 4. Objectives

### Student objectives
- Submit common campus requests through a consistent interface.
- Understand what information is required and what happens next.
- Track request status and receive relevant updates.
- Find official campus information and facilities.
- Access essential workflows conveniently from a mobile device.

### Staff objectives
- Receive structured, actionable requests.
- Review, approve, reject, assign or resolve work according to permissions.
- See relevant queues and history without accessing unrelated student data.
- Communicate decisions and request clarification.
- Maintain records of sensitive actions.

### Institutional objectives
- Improve visibility into service demand and operational bottlenecks.
- Reduce avoidable manual coordination.
- Standardize repeatable workflows while allowing approved policy variation.
- Use aggregate service data to identify recurring problems.
- Establish a foundation that can be configured for other institutions later.

## 5. Stakeholders and users

| Stakeholder | Primary interest |
|---|---|
| Students | Access services, submit requests, view updates and official information |
| Wardens | Review hostel-related requests, supervise relevant workflows |
| Security personnel | Verify visitor passes and record authorized gate events |
| Mess administrators/operators | Publish menus and manage meal-related services |
| Guest-house administrators | Manage room inventory and booking workflows |
| University administrators | Configure the platform, users, departments and institutional settings |
| Maintenance/service departments | Receive, own and resolve assigned complaints |
| IT/platform operators | Maintain availability, security, backups and deployments |
| University leadership | Review authorized aggregate operational information |

The initial student population is expected to emphasize hostellers because several proposed workflows are hostel-centric. Whether non-hostellers are included in the first release is **to validate**.

## 6. Product surfaces

### 6.1 Student mobile application
A React Native + Expo application is the proposed mobile client. It should provide a consistent home screen, service discovery, request creation, status tracking, notifications and account settings.

### 6.2 Staff web dashboard
A React web application is proposed for wardens, security, mess and guest-house staff, department operators and administrators. Each user sees only the tools and records relevant to their role and assigned scope.

### 6.3 Backend and AI services
A Spring Boot backend is the proposed system of record and workflow/API layer. Python services may provide AI capabilities. AI services must not become a dependency for basic submission, approval, gate verification or record retrieval.

## 7. Feature catalogue

### 7.1 Visitor management
A student can preregister a visitor with the required identity and visit details. The system can issue a time-bounded QR pass. Authorized security staff can scan or validate the pass, verify the visitor according to institutional procedure, and record entry and exit events. The student may receive an arrival notification.

Key considerations:
- A QR code is a lookup/verification token, not proof of identity.
- Guards must follow the university's actual identity-verification policy.
- Passes need expiry, revocation and replay protection.
- The system should record who verified a pass and when.
- Visitor personal data must be retained only as long as justified by policy.

### 7.2 Digital leave management
Students submit normal or emergency leave requests with reason, destination, dates and expected return. Supporting documents may be attached when policy requires them. Authorized wardens review the request and record an approval, rejection or request for clarification.

Emergency requests may need priority handling, notifications and escalation. The exact approval authority, timing, escalation and contact procedures must be defined with the university. Approved leave may be linked to security gate events to record departure and return. An AI model must never make the final leave decision.

### 7.3 Complaint management
Students submit complaints with category, description, location and optional photos/evidence. The platform routes complaints to an authorized department or queue, tracks assignment and status, supports staff updates and resolution, and permits a student to acknowledge or reopen a complaint according to policy.

The selected AI enhancement may suggest category, priority, relevant department and similar complaints. Staff retain authority over assignment and priority decisions. Categories may include electrical, plumbing/water, Wi-Fi/network, hostel maintenance, cleanliness, mess and other facilities.

### 7.4 Lost and found
Users can create lost-item or found-item listings with description, date, approximate location and optional image. Users can search and filter listings, communicate through a privacy-conscious platform mechanism, and mark an item as recovered/claimed. Claim verification and moderation rules must be defined. Visual AI matching is not part of the currently selected AI scope.

### 7.5 Campus map
Provide a searchable directory/map of campus facilities such as academic blocks, hostels, mess, guest house, administration, medical facilities, sports areas, parking and gates. Users should be able to view facility details and navigate between locations. Offline map access is desired; offline routing, map data licensing and synchronization need technical validation.

### 7.6 Mess services
Publish daily/weekly menus and relevant timings. Potential guest-meal booking, availability, feedback and mess complaints may be included. Payment, billing, meal attendance and inventory are not assumed to be in scope until explicitly approved.

### 7.7 Guest-house management
Allow authorized users to manage room availability and booking requests, record guest details, process approvals, and manage check-in/check-out and booking history. Guest-house policy, payment handling, room allocation and cancellation rules require stakeholder confirmation.

### 7.8 Announcements and notifications
Authorized staff publish notices to defined audiences, such as all students, a hostel, a department or staff. Notifications may cover hostel notices, mess timings, maintenance, events, holidays and emergencies. Users should be able to view an in-app notification history. Push notifications are delivery aids; the in-app record remains the durable source.

### 7.9 Emergency assistance / SOS
A student may initiate an emergency alert to authorized campus responders and/or designated contacts. Optional location sharing must be permission-based and clearly communicated. The platform should record alert state and responder actions where appropriate. The system is not a substitute for emergency services, and no response-time guarantee should be claimed without an operational agreement and tested staffing process.

### 7.10 AI campus assistant (RAG)
A question-answering assistant retrieves relevant passages from approved university documents and generates a grounded answer. It may help with hostel rules, visitor procedures, leave guidance, guest-house information, mess details and campus facilities. It should cite source documents, indicate uncertainty, and refuse to invent policy when no reliable source is found.

## 8. Selected AI scope

Only two AI modules are currently selected:
1. **Intelligent Complaint Management:** NLP/ML-assisted categorization, priority suggestion, department recommendation, similar/duplicate complaint detection and aggregate recurring-issue analysis.
2. **RAG Campus Assistant:** retrieval and grounded answers over approved institutional documents.

Other discussed ideas—mess demand forecasting, image matching for lost-and-found, security anomaly detection and predictive maintenance—are not in the committed AI scope.

## 9. Scope boundaries and exclusions

Unless later approved, do not assume:
- Replacement of the university's ERP, student information system or finance system.
- Automated fee collection, payroll or academic grading.
- Facial recognition, biometric identification or continuous student tracking.
- AI-based final decisions on leave, discipline, access or emergency response.
- A payment gateway for mess or guest-house services.
- Full visitor identity verification solely through QR.
- Guaranteed offline operation of every feature.
- Multi-university production tenancy in the first release.

Integrations with existing systems are possible only after discovery of available APIs, data ownership, security requirements and institutional approval.

## 10. Product principles

1. **Human accountability:** AI may assist; authorized humans decide consequential matters.
2. **Privacy by design:** collect the minimum information needed for a defined purpose.
3. **Least privilege:** access is scoped by role and responsibility.
4. **Traceability:** sensitive actions are attributable and auditable.
5. **Graceful degradation:** essential workflows continue if AI, push delivery or a third-party service fails.
6. **Configurability:** institution-specific policy should live in configuration where practical.
7. **Accessibility and usability:** clear language, predictable navigation and usable forms.
8. **Incremental delivery:** validate one end-to-end workflow at a time.

## 11. Success measures

Baselines and targets must be agreed after discovery. Candidate measures:
- Percentage of requests submitted digitally.
- Median time from submission to first staff action.
- Median resolution time by complaint category.
- Percentage of complaints with a valid owner and status.
- Visitor pass verification success/failure rates.
- Leave request processing time.
- Notification delivery and in-app acknowledgement rates.
- Student/staff task completion and satisfaction.
- RAG answer groundedness, retrieval recall and citation correctness.
- Complaint model precision, recall, macro-F1 and calibration.

Do not fabricate numerical outcomes. Report pilot measurements with sample size, time period, data source and limitations.

## 12. Constraints, risks and open questions

| Topic | Current status / question |
|---|---|
| Official hostel and leave policy | Must be obtained and validated |
| Student/staff identity source | Unknown; investigate ERP/official roster options |
| Visitor verification rules | Must be agreed with security/administration |
| Complaint departments and SLAs | Must be mapped with actual owners |
| Guest-house inventory and rules | Requires administrator discovery |
| Mess booking/payment scope | Not decided |
| Emergency response ownership | Must be operationally agreed before launch |
| Offline map provider and licensing | Technical discovery required |
| Hosting and data residency | Institutional decision required |
| Data retention and consent | Requires policy/legal review |
| MVP feature sequence | Must be finalized after stakeholder interviews |

## 13. Working definition of done

A feature is not complete merely because a screen exists. It should have:
- Validated requirements and an agreed workflow.
- Role- and scope-based authorization.
- Input validation and safe error handling.
- Persistence and audit events where required.
- Unit and integration tests.
- User-visible loading, empty, success and failure states.
- Documentation and operational ownership.
- Security/privacy review appropriate to the data.
- Acceptance testing with representative users.
