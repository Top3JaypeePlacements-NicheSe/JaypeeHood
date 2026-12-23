# 06 — UI/UX Design Specification

**Status:** Product-level interaction direction. Visual design system, final screen inventory and institutional branding are to be developed with user feedback.

## 1. UX goals

JaypeeHood should make common tasks obvious, quick and trustworthy. A student should not need to understand university organizational structure to find the right service. Staff should be able to process queues efficiently without seeing unrelated personal information.

Design for:
- Mobile-first student use.
- Desktop/tablet staff workflows.
- Variable network quality.
- Users with different levels of technical familiarity.
- Clear status and next steps.
- Accessibility and readable language.
- Sensitive actions that require deliberate confirmation.

## 2. Product surfaces

### Student mobile app
React Native + Expo is the selected direction. The app is the primary student interface.

### Staff web dashboard
React is the selected direction. It provides role-aware queues, tables, review details, publishing tools and operational summaries.

### Shared design language
Both surfaces should share terminology, status colors, icons and component behavior where practical. Do not force mobile layouts into desktop tables or desktop workflows into cramped mobile screens.

## 3. Information architecture — student app

Suggested primary navigation:
- **Home**
- **Services**
- **Requests**
- **Notifications**
- **Profile**

Potential service catalogue:
- Visitors
- Leave
- Complaints
- Lost & Found
- Campus Map
- Mess
- Guest House
- Emergency / SOS
- Campus Assistant

Home should prioritize:
- Important announcements.
- Active request summaries.
- Quick actions for common tasks.
- Relevant mess/menu or campus information.
- Emergency access that is visible but not easy to trigger accidentally.

The final navigation model should be validated with students. Avoid overcrowding the home screen with every feature.

## 4. Student screen inventory

### 4.1 Authentication and onboarding
- Sign-in.
- Account verification or institution identity flow.
- Permission explanation for notifications/location if requested.
- Basic profile confirmation.
- Terms/privacy information.

Do not ask for location, contacts or notification permission before explaining why it is needed.

### 4.2 Home
- Greeting without exposing sensitive details on a shared screen.
- Announcements relevant to the student.
- Active request cards.
- Quick service shortcuts.
- Notification indicator.
- Optional campus information widgets.

### 4.3 Visitor management
- Visitor list/history.
- Create visitor form.
- Pass details and QR view.
- Pass status, validity and cancellation.
- Clear instructions for visitor and student.
- Error state for expired/revoked pass.

Do not display unnecessary visitor identity data on a lock screen or public-facing screen.

### 4.4 Leave management
- My leave requests.
- Create normal/emergency request.
- Request details and attachment upload.
- Timeline/status history.
- Decision reason and reviewer-visible next step.
- Emergency guidance and contact route.

Emergency leave should be visually distinct but not sensationalized. Confirm submission and clearly explain that submission is not approval.

### 4.5 Complaints
- My complaints.
- New complaint form.
- Category/location selection.
- Description and attachment.
- Complaint detail/timeline.
- Staff response and resolution.
- Reopen/feedback action if policy allows.
- AI suggestions are staff-facing by default; student-facing AI claims should be carefully evaluated.

### 4.6 Lost and found
- Search/filter listings.
- Create lost/found listing.
- Listing detail.
- Claim/contact flow.
- Mark recovered.
- Report listing.

Avoid publishing private phone numbers by default. Use an in-app contact mechanism if implemented.

### 4.7 Campus map
- Map view.
- Search.
- Category filters.
- Place detail.
- Directions/route if supported.
- Download/offline data manager.
- Map freshness and offline indicator.

### 4.8 Mess
- Current menu.
- Weekly menu.
- Meal timing/service information.
- Optional booking/feedback only if approved.

### 4.9 Guest house
- Booking information.
- Availability view if supported.
- Booking request form.
- Request status/history.
- Cancellation or modification rules.

### 4.10 Announcements and notifications
- Announcement feed.
- Announcement detail.
- Notification inbox.
- Read/unread state.
- Category and audience labels where useful.

### 4.11 SOS
- Clear emergency action.
- Confirmation/hold interaction to reduce accidental activation.
- Explanation of what information is shared and with whom.
- Submitted/acknowledged/in-progress/closed state.
- Fallback contact instructions if the system is unavailable.

Do not imply the SOS feature is monitored unless a staffed operational process exists.

### 4.12 AI campus assistant
- Conversation interface.
- Suggested common questions.
- Source citations shown with answer.
- Clear “not found in official sources” response.
- Feedback action.
- Notice that it can make mistakes and is not a substitute for official confirmation on ambiguous/high-impact matters.

## 5. Staff dashboard information architecture

The dashboard should be role-aware. A user sees only authorized modules.

Possible navigation:
- Overview
- Work Queue
- Visitors / Gate
- Leave Requests
- Complaints
- Lost & Found moderation
- Mess
- Guest House
- Announcements
- Emergency Alerts
- Campus Data
- Reports
- Administration / Settings

Not every role sees every item.

## 6. Staff workflows and screens

### Warden
- Pending leave queue.
- Request detail and student-provided information.
- Approve/reject/request clarification actions.
- Decision reason.
- Request history.
- Hostel-scoped operational overview.

### Security
- QR scanner/manual verification.
- Verification result with minimal necessary visitor details.
- Entry/exit action.
- Recent gate events within assigned gate.
- Offline/error state with clear instruction not to treat an unverified pass as valid.

### Complaint department
- Assigned queue.
- Filters by category, priority, location, age and status.
- Complaint detail and evidence.
- Assignment/reassignment.
- Status transition and work notes.
- AI suggestion panel with accept/edit/dismiss.
- Resolution record.

### Mess operator
- Menu editor.
- Publish/unpublish schedule.
- Service timing information.
- Optional guest meal requests if in scope.

### Guest-house operator
- Room inventory.
- Availability calendar.
- Booking queue.
- Booking detail and decision.
- Check-in/check-out workflow.
- Conflict warning.

### Administrator
- User/role management.
- Department, hostel, gate and facility master data.
- Policy/configuration values.
- Announcement publishing.
- Knowledge-document management.
- Audit and aggregate reports.
- AI model/document status visibility without exposing raw sensitive content unnecessarily.

## 7. Design patterns

### Status timeline
Show current state, previous steps, timestamps and actor labels when the user is authorized to see them.

### Queue design
Provide filters, search, sorting and pagination. Make priority and age visible without relying on color alone.

### Forms
- Group related fields.
- Mark required fields.
- Use sensible defaults only when safe.
- Validate inline and on submit.
- Preserve entered values after recoverable errors.
- Explain attachment type/size constraints.
- Avoid asking the same information twice.

### Confirmation
Require confirmation for irreversible or consequential actions such as leave decisions, pass revocation, booking cancellation and SOS activation. Confirmation text should explain the effect.

### Empty and error states
Every major screen should define:
- Loading.
- Empty.
- No search results.
- Offline.
- Permission denied.
- Validation error.
- Server error/retry.
- Success.

### Notifications
Push notifications should be concise and avoid sensitive data. Link to the authenticated detail screen. In-app notifications should remain available even if push is disabled.

## 8. Visual design direction

A calm, professional campus-product aesthetic is recommended:
- Clear hierarchy and generous spacing.
- Consistent typography and readable line lengths.
- Restrained color palette.
- Distinctive but consistent status indicators.
- Familiar platform interactions.
- Avoid excessive gradients, decorative cards and animation that distract from task completion.

Brand colors, logo, typography and institutional co-branding are not finalized. Do not invent official Jaypee branding or use protected logos without approval.

## 9. Accessibility and inclusion

- Support scalable text and screen-reader labels.
- Maintain sufficient contrast.
- Do not communicate status through color alone.
- Use touch targets appropriate for mobile.
- Provide keyboard navigation and visible focus on web.
- Label form controls and errors programmatically.
- Avoid time-limited actions unless required and explained.
- Use plain language and explain administrative terminology.
- Consider multilingual support as a future requirement; languages are TBD.

## 10. Responsive behavior

### Mobile
- Single-column workflows.
- Bottom navigation for primary areas.
- Forms split into logical steps only when necessary.
- Large touch targets.
- Camera permission requested only when scanning is initiated.

### Desktop
- Sidebar navigation.
- Dense but readable tables.
- Detail pane or dedicated detail page for queue processing.
- Keyboard-accessible filters and actions.
- Responsive layout for tablets used by guards or staff.

## 11. Privacy-aware UX

- Mask personal details when full values are unnecessary.
- Avoid exposing student identifiers in URLs or notifications.
- Explain location sharing before SOS use.
- Show which staff role can view a submitted record.
- Warn before sharing or uploading sensitive documents.
- Do not display private visitor or leave data on shared/public screens.
- Provide clear logout/session-expiry behavior on shared security terminals.

## 12. UX validation plan

Conduct task-based usability sessions with representative students and staff. Candidate tasks:
- Register a visitor and find the QR pass.
- Submit leave and locate its current status.
- Submit a complaint with a photo.
- Find a campus building.
- Find a mess menu.
- Process a leave request as a warden.
- Verify a visitor as a guard.
- Assign and resolve a complaint.
- Find the source of an AI campus assistant answer.

Measure task completion, time, error rate, assistance required and qualitative confusion. Do not rely only on aesthetic preference surveys.

## 13. Frontend architecture direction

### Mobile
- Feature-oriented folders.
- Shared API client and authentication/session layer.
- Centralized navigation and deep-link handling.
- Form validation and reusable input components.
- Query/cache strategy with explicit stale/offline states.
- Secure storage for credentials.
- Push notification registration and routing.
- Camera integration for QR scanning.
- Map module isolated behind a provider abstraction.

### Web
- Feature-oriented route structure.
- Shared API client.
- Role-aware route guards for UX only; backend remains authoritative.
- Reusable table, filter, form, dialog and status components.
- Centralized error handling.
- Accessible keyboard interactions.
- Avoid duplicating business rules that belong in the backend.

### State management
Choose a lightweight approach based on actual complexity. Server state should be handled through a query/cache library; local form and UI state should remain local where possible. Avoid global state for data that can be fetched securely from the API.

## 14. Example frontend structure

```text
mobile/
  app/
  src/
    features/
      auth/
      home/
      visitors/
      leave/
      complaints/
      lost-found/
      map/
      mess/
      guest-house/
      announcements/
      emergency/
      assistant/
    shared/
      api/
      components/
      hooks/
      navigation/
      storage/
      theme/
      validation/

web/
  src/
    app/
    features/
      auth/
      dashboard/
      visitors/
      leave/
      complaints/
      lost-found/
      mess/
      guest-house/
      announcements/
      emergency/
      admin/
    shared/
      api/
      components/
      hooks/
      permissions/
      theme/
      utils/
```

This is a suggested structure, not a requirement to create every folder immediately.
