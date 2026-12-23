## JaypeeHood

**Integrated Campus Operations and Hostel Management System**

JaypeeHood is a proposed digital platform for coordinating student-facing campus services and the operational workflows of university staff. Its initial target is Jaypee University, Guna, with a design direction that can later support configuration and deployment at other institutions.

### Built By

<h1><a href="https://github.com/onlyarnav">Arnav Purohit</a></h1>
<h1><a href="https://github.com/Aryansinghparmar2321">Aryan Parmar</a></h1>
<h1><a href="https://github.com/">Shivam Saxena</a></h1>

### Core Features

- **Visitor Management** — Streamlined visitor registration, tracking, and gate entry workflows.
- **Student Leave Management** — Digital leave applications and authorized staff approval workflows.
- **Complaint Management** — Issue reporting, routing, and resolution tracking for campus and hostel facilities.
- **Lost & Found** — Centralized reporting and recovery of lost items across campus.
- **Campus Map** — Interactive navigation and location discovery across university buildings and facilities.
- **Mess Information & Services** — Daily menus, schedules, and mess-related updates.
- **Guest-House Booking** — Room availability and reservation management for campus guests.
- **Announcements & Notifications** — Real-time campus-wide and targeted alerts for students and staff.
- **Emergency Assistance** — Quick-access emergency support and incident escalation.
- **AI Modules** — Intelligent Complaint Management (automated categorization/prioritization) and a RAG-based Campus Assistant for answering campus queries.

### Documentation

Read the documents in this order:

1. [`docs/01_PROJECT_OVERVIEW.md`](docs/01_PROJECT_OVERVIEW.md) — product vision, scope, stakeholders and feature catalogue.
2. [`docs/02_REQUIREMENTS.md`](docs/02_REQUIREMENTS.md) — functional requirements, roles, permissions, workflows and quality requirements.
3. [`docs/03_SYSTEM_ARCHITECTURE.md`](docs/03_SYSTEM_ARCHITECTURE.md) — proposed architecture, components, integrations, deployment and key technical decisions.
4. [`docs/04_DATABASE_AND_API_DESIGN.md`](docs/04_DATABASE_AND_API_DESIGN.md) — conceptual data model, database conventions and API contract direction.
5. [`docs/05_AI_ML_DESIGN.md`](docs/05_AI_ML_DESIGN.md) — intelligent complaint management and the RAG campus assistant.
6. [`docs/06_UI_UX_DESIGN.md`](docs/06_UI_UX_DESIGN.md) — application surfaces, navigation, screens and interaction principles.
7. [`docs/07_DEVELOPMENT_GUIDE.md`](docs/07_DEVELOPMENT_GUIDE.md) — local setup, repository structure, engineering workflow, testing and AI-assistant instructions.

## Proposed technology baseline

- Student mobile app: React Native with Expo
- Staff/admin web application: React
- Core backend: Java with Spring Boot
- AI services: Python, exposed through FastAPI where appropriate
- Primary database: PostgreSQL
- Geospatial support: PostGIS, if campus mapping requirements justify it
- Vector retrieval: pgvector, if selected for the RAG implementation
- Cache / short-lived coordination: Redis
- Asynchronous messaging: RabbitMQ
- File/object storage: S3-compatible storage
- Development and deployment: Docker, Git and GitHub

These are the working technology choices discussed so far, not a mandate to use every component immediately. The architecture document explains which components are justified for the initial release and which can be deferred.

## Important status convention

This documentation distinguishes:
- **Agreed direction** — explicitly selected or established in project discussions.
- **Proposed baseline** — a recommended starting design that should be reviewed before implementation.
- **To validate** — requires confirmation from university stakeholders, technical discovery, or a prototype.

Do not treat illustrative policies, API names, data fields, or workflows as official university policy until validated.

## Project principles

1. Build a useful, reliable campus service platform rather than a collection of disconnected demos.
2. Keep core workflows operational even when AI services are unavailable.
3. Apply least-privilege access and protect student, visitor and staff data.
4. Make consequential decisions—such as leave approval—through authorized humans, not an ML prediction.
5. Prefer a modular, understandable first release over premature microservices.
6. Record decisions and assumptions; do not silently invent institutional rules.
7. Develop incrementally with tests, reviewable changes and clear acceptance criteria.

## Current scope at a glance

The core feature areas are visitor management, student leave management, complaint management, lost and found, campus map, mess information and services, guest-house booking, announcements/notifications, and emergency assistance. The two selected AI modules are (1) intelligent complaint management and (2) a retrieval-augmented-generation (RAG) campus assistant.

The exact MVP, policy rules, integrations, deployment environment, and operational ownership remain to be confirmed with the university.

## How to use this package with an AI coding assistant

Treat these documents as the current project context, not as permission to make unreviewed product or architecture decisions. Before implementation:
- Read all seven documents.
- Identify contradictions, missing requirements and assumptions.
- Ask focused questions when a decision materially affects correctness.
- Propose changes before rewriting agreed requirements.
- Do not fabricate institutional policies, credentials, sample performance metrics or completed integrations.
- Prefer teaching-oriented, milestone-based guidance: explain the concept, define a small task, state acceptance criteria, and review the user's implementation rather than generating the entire implementation by default.
