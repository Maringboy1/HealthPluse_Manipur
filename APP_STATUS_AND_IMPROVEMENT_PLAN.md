# HealthPulse Manipur — Current Working Status and Improvement Plan

> Prepared from the current working tree in `/home/komo/Downloads/Hackathon`.
> Line numbers refer to the current source and may shift after future edits.
> This document describes the prototype as it works today, then gives a practical improvement roadmap focused on patient–doctor–ASHA communication, health report sharing, features, and quality.

---

## 1. Executive summary

HealthPulse Manipur is a Kotlin + Jetpack Compose Android app with three user worlds:

- **Patient**: daily check-in, AI MediBot, care team, health reports, reminders, emergency SOS, schemes, facilities, MCH, and notifications.
- **Doctor**: shared-case queue, patient evidence review, typed/voice replies, audit logs, and visit summaries.
- **ASHA worker**: village roster, shared patient updates, notices, SOS alerts, and area work.
- **Admin authority**: approve doctors/ASHAs, assign villages/districts, and remove access.

The strongest part of the current app is the **shared-case workflow**: a patient can select check-ins, choose a doctor/ASHA/both, add a voice note and optional fresh location, and send a structured health summary for review. The doctor or ASHA can open the case and reply with text or a voice prescription. The patient can see replies in the notifications/updates screen.

The biggest communication gaps are:

1. **No real threaded chat** between patient, doctor, and ASHA.
2. **No push notification** when a shared case arrives or a provider replies.
3. **No delivery/read receipts**; “Report sent” is optimistic because sending is queued through sync.
4. **Report sharing is mostly check-in based**, not a full health-record/lab-report/PDF workflow.
5. **Provider discovery loads full directories and filters on-device**, which will not scale.
6. **No appointment, referral, follow-up, or consultation workflow** beyond shared cases.
7. **Docs are stale**: README/AI_USAGE still describe Gemini/Firebase AI, while the app now uses a Vercel Groq chat endpoint and a Vercel TTS endpoint.

This document recommends turning the current “shared case + reply” model into a **secure care conversation platform**: structured cases remain the clinical source of truth, while conversations, messages, attachments, notifications, and delivery state are added around them.

---

## 2. Current architecture

### 2.1 Client

- **Language**: Kotlin.
- **UI**: Jetpack Compose + Material 3.
- **Navigation**: Navigation 3 (`rememberNavBackStack`, `NavDisplay`, typed nav keys).
- **App flavors** (`app/build.gradle.kts`):
  - `user`: patient, doctor, and ASHA flows; application ID `com.example.hackathon`.
  - `admin`: authority approval flow; application ID `com.example.hackathon.admin`.
- **Main entry**:
  - `MainActivity.kt` initializes `HealthDataManager`, TTS, reminder channels, and `CommunityAlertsSync`.
  - `Navigation.kt` starts at `AppSplashNavKey`, then routes by first-run/session state.

### 2.2 Backend and services

- **Firebase**:
  - Firebase Auth.
  - Cloud Firestore.
  - Firebase Storage rules.
  - Firebase Cloud Functions in `functions/index.js`, Node.js 22, region `asia-south1`.
  - FCM used by village SOS flow.
- **Vercel AI backend** (separate repo `/tmp/opencode/HealthPluse_AIBot`, pushed to `Maringboy1/HealthPluse_AIBot`):
  - Chat: `https://healthpulse-manipur.vercel.app/api/chat`
  - TTS: `https://healthpulse-manipur.vercel.app/api/tts`
  - Website: `https://healthpulse-manipur.vercel.app/`
  - Provider: Groq.
  - TTS: `msedge-tts`, primary voice `en-IN-NeerjaExpressiveNeural`, fallback `en-IN-NeerjaNeural`.
- **Local storage**:
  - `LocalHealthDatabaseHelper`, SharedPreferences, and audio files under app files.
  - WorkManager sync via `SyncManager` and `FirestoreSyncWorker`.

### 2.3 Important source map

| Area | Main files |
|---|---|
| Navigation | `app/src/main/kotlin/com/example/hackathon/Navigation.kt`, `NavigationKeys.kt` |
| Patient home | `ui/patient/PatientHomeScreen.kt` |
| Daily check-in | `ui/patient/DailyCheckInScreen.kt` |
| AI chat | `ui/patient/MedicalAiChatScreen.kt`, `data/ai/MedicalAiService.kt` |
| Care team | `ui/patient/CareTeamScreen.kt` |
| Report sharing UI | `ui/patient/ShareHealthReportDialog.kt` |
| Shared-case case builder | `data/CareConnectionManager.kt` |
| Local state/orchestration | `data/HealthDataManager.kt` |
| Firebase repository | `data/firebase/FirebaseHealthRepository.kt` |
| Sync queue | `data/sync/FirestoreSyncWorker.kt` |
| Shared-case UI | `ui/shared/SharedCaseUi.kt` |
| Doctor dashboard | `ui/doctor/DoctorDashboardScreen.kt` |
| ASHA dashboard | `ui/asha/AshaDashboardScreen.kt` |
| Admin dashboard | `ui/admin/AdminDashboardScreen.kt` |
| Community alerts | `data/alerts/CommunityAlertsManager.kt`, `CommunityAlertsSync.kt` |
| SOS | `data/emergency/EmergencyManager.kt`, `AshaSosMessagingService.kt`, `ui/asha/AshaSosAlertActivity.kt` |
| Firestore rules | `firestore.rules`, `firestore.indexes.json`, `storage.rules` |
| Cloud functions | `functions/index.js` |

---

## 3. What the app does today

### 3.1 Onboarding and access

- First run:
  - Splash screen → language selection → permissions → role/session flow.
- Returning users:
  - `FirebaseHealthRepository.resolveCurrentSession()` maps role to dashboard:
    - `DOCTOR` → doctor dashboard.
    - `ASHA_WORKER` → ASHA dashboard.
    - `ADMIN_AUTHORITY` → admin dashboard.
    - otherwise → patient home.
- Provider removal is actively observed; removed doctors/ASHAs are sent back to registration/login.
- Back navigation is blocked at main dashboard destinations.

### 3.2 Patient features

| Feature | Current behavior |
|---|---|
| Patient home | Dashboard with quick actions for check-in, AI chat, facilities, MCH, reminders, SOS, schemes, reports, health pass, care team, and notifications. |
| Daily check-in | Adaptive questions, feeling/severity/duration/trend, symptoms, BP/pulse, stroke checks, notes, voice note, red-flag evaluation, local save + sync queue. |
| MediBot AI chat | Calls Vercel `/api/chat`; sends anonymized clinical context; hides names/phones/IDs/villages; shows streaming-style answer; supports TTS playback and stop. |
| Care team | Loads approved doctors and ASHAs; filters by district; add/remove team members. |
| Share health report | Select recipient mode (doctor, ASHA, both), choose check-ins/date range, add voice note, optionally include fresh GPS location, then send a `SharedCase`. |
| Notifications/updates | Observes patient shared cases; shows sent/synced/reviewed state and provider reply text/voice. |
| Reports | Stores report photos locally and can share selected files through Android `FileProvider`. |
| Health pass | Route exists, but no QR pass is generated or transmitted yet. |
| Medicine reminders | Daily alarms, snooze, mark taken, boot/time receivers, notification channel. |
| MCH | Mother profile, ANC milestones, danger signs, vaccine schedule, growth records, reminders, and `shareWithAsha` support. |
| Emergency SOS | Countdown, SMS to configured contacts, `tel:108` dial intent, location/map link, and village SOS callable. |
| Community notices | Local cache + Firestore sync; health camp, vaccination, general notice, outbreak warning; expiry countdown and read-aloud support. |
| Health schemes | Static JSON for CMHT, PMJAY, JSSK with list/detail voice summaries. |
| Nearby facilities | Static bundled JSON, live location/GPS prompts, district/facility filtering. |

### 3.3 Doctor features

- Queue, patients, alerts, and analytics tabs.
- Observes `shared_cases` where `doctorId == currentDoctorUid` and `isRevoked == false`.
- Opens shared-case evidence: patient summary, included check-ins, vitals, symptoms, notes, voice, and optional map link.
- Writes audited replies and can record/upload a voice prescription.
- Records audit log when opening a shared case.
- Generates local doctor visit summaries through `MedicalAiService`.
- Analytics are limited to shared-case data; the UI acknowledges unavailable screening/coverage metrics.

### 3.4 ASHA worker features

- Roster, overdue, alerts, log visit, and area stats tabs.
- Observes `shared_cases` where `ashaId == currentAshaUid` and `isRevoked == false`.
- Shows live updates shared by patients, including optional map link.
- Can reply to shared cases with text or voice.
- Can publish community notices with local daily limit.
- Receives village SOS FCM messages via `AshaSosMessagingService` and opens `AshaSosAlertActivity`.

### 3.5 Admin features

- Observes pending doctor/ASHA registrations.
- Reviews approvals.
- Views approved providers.
- Assigns ASHA villages/districts.
- Removes approved provider access.
- Admin records are expected in `admin_users/{uid}` with `active = true`; the Android app does not create admin records.

### 3.6 AI, TTS, privacy, and voice

- Current app AI endpoint:
  - `GET /api/chat` for online check.
  - `POST /api/chat` with `question`, `context`, and `history`.
  - Two attempts with 600 ms backoff.
- Privacy:
  - Local red-flag check runs before AI.
  - `PrivacySanitizer` removes/replaces names, phones, emergency contact text, card/ID-like numbers, village, and district.
  - `HealthDataManager.buildAnonymizedClinicalContext()` sends only age band, sex, general allergy class, symptom list, duration, peak pain, and vitals snapshot.
- TTS:
  - App uses `https://healthpulse-manipur.vercel.app/api/tts`.
  - `LocaleManager.speakAloud(...)` provides native Android fallback.
  - Chat speaker shows loading spinner, then a red stop button while speaking.
- Localization:
  - Languages modeled: English (`en`), Hindi (`hi`), Meitei (`mni`), Maring (`mrg`, future/English fallback).
  - Language selector currently shows English, Hindi, and Meitei.
  - Maring resources are effectively empty; native-speaker review is not claimed.

---

## 4. Current communication and report-sharing flow

### 4.1 Patient sends a report today

1. Patient opens **Care Team** (`ui/patient/CareTeamScreen.kt`).
2. Approved doctors/ASHAs are fetched from `doctor_directory` / `asha_directory` through `FirebaseHealthRepository`.
3. Patient can add providers to `patients/{patientId}/care_team/{memberId}`.
4. Patient taps **Share a health report**.
5. `ShareHealthReportDialog` allows:
   - Recipient mode: Doctor, ASHA worker, or Both.
   - Doctor/ASHA selection with district and village filters where applicable.
   - Check-in selection using last 7 days, last 30 days, select all, clear, and individual checkboxes.
   - Voice note recording.
   - Optional live location, requiring a fresh GPS fix within 5 minutes.
6. `HealthDataManager.sendCareTeamUpdate(...)`:
   - Uploads/copies patient and check-in audio best-effort.
   - Calls `CareConnectionManager.sendHealthUpdateToCareTeam(...)`.
7. `CareConnectionManager`:
   - Validates signed-in patient, recipients, date range, check-ins, and location freshness.
   - Builds a plain-text clinical summary.
   - Determines risk: `CRITICAL_RED`, `MODERATE`, `NORMAL`, or `UNASSESSED`.
   - Creates `SharedCase` with `syncStatus = "QUEUED"`.
8. `HealthDataManager.shareCaseWithDoctor(...)`:
   - Saves locally.
   - Enqueues `SHARED_CASE` in the sync queue.
   - Triggers WorkManager sync.
9. UI shows **“Report sent.”**

### 4.2 Provider reviews today

- Doctor/ASHA dashboard observes Firestore `shared_cases` using indexes for:
  - `doctorId + isRevoked`
  - `ashaId + isRevoked`
- Provider opens case detail:
  - `SharedCaseEvidenceSection` shows clinical overview and included check-ins.
  - Patient voice playback is available.
  - Map link opens if location was shared.
- Provider replies:
  - `PrescriptionReplySection` writes `doctorReply`, `doctorReviewed`, provider voice fields, provider name/role, and `updatedAt`.
  - Voice prescription is uploaded to `shared-case-audio/{patientUid}/{caseId}/prescription/...`.
  - Audit log is written for doctors.
- Patient sees reply in `PatientNotificationsScreen`.

### 4.3 What works well

- Strong role separation and Firestore ownership checks.
- Structured case data, not just free text.
- Voice-first support for low-literacy users.
- Offline queue for shared cases and check-ins.
- Revocation support for shared cases.
- Risk level at send time.
- ASHA SOS is already a working FCM-based communication path.
- Community notices already use Firestore sync and local cache.

### 4.4 Current limitations

| Limitation | Impact |
|---|---|
| No provider chat/thread | Patients cannot ask quick follow-up questions; everything must become a new report. |
| No FCM for shared cases/replies | Provider/patient must open the app or have an active listener. |
| “Report sent” is optimistic | Actual Firestore sync may still be pending or failed. |
| No attachments in share dialog | Lab reports, prescriptions, images, and PDFs cannot be attached to a shared case. |
| No read/delivery receipts | Patient does not know if doctor/ASHA opened the case. |
| No appointment/referral/follow-up | The app cannot coordinate what happens after review. |
| Full-directory fetch + client filter | Provider discovery will not scale and increases data exposure. |
| Patient reply flow is one-shot | Shared case has reply fields, not an ongoing conversation. |
| No server-side notification service for shared cases | Notifications are only in-app. |
| Storage deployment blocked | Firebase Storage has not been set up in the console, so storage rules deployment failed previously. |

---

## 5. Recommended target model for communication

### 5.1 Keep `shared_cases` as the clinical dossier

Do **not** replace `shared_cases` with generic chat. The case should remain the structured clinical handoff containing:

- Patient identity snapshot.
- Recipient doctor/ASHA.
- Risk level.
- Chief complaint.
- `briefJson`.
- Included check-ins.
- Date range.
- Voice note.
- Optional location.
- Reply/review state.
- Revocation state.

Source: `data/model/SharedCase.kt:8-65`.

### 5.2 Add conversations and messages around cases

Recommended Firestore shape:

```text
conversations/{conversationId}
  caseId
  patientId
  doctorId?
  ashaId?
  participants: [uids]
  participantRoles
  lastMessageText
  lastMessageType
  lastMessageAt
  createdAt
  updatedAt
  status: OPEN | NEEDS_REPLY | RESOLVED | CLOSED

conversations/{conversationId}/messages/{messageId}
  senderUid
  senderRole
  type: TEXT | AUDIO | IMAGE | PDF | SYSTEM | CASE_LINK | PRESCRIPTION
  text
  attachmentPath
  attachmentMimeType
  attachmentDurationSec
  createdAt
  deliveredAt?
  readBy: [uids]
  clientMessageId
  syncStatus: SENDING | SENT | FAILED
```

Why this is better:

- Keeps clinical structure intact.
- Enables follow-up questions without creating a new case each time.
- Supports read receipts, delivery state, and attachments.
- Works for patient, doctor, and ASHA in one place.
- Can be moderated/audited.

### 5.3 Add server-side notifications

Add Cloud Functions for:

- `onSharedCaseCreated` → notify assigned doctor/ASHA.
- `onSharedCaseReply` → notify patient.
- `onMessageCreated` → notify other conversation participants.
- `onCommunityAlertPublished` → optionally notify opted-in patients.
- `onSosAlertCreated` → existing SOS path already covers this.

Notification payload should support deep links:

```text
healthpulse://case/{caseId}
healthpulse://conversation/{conversationId}
healthpulse://notifications
```

### 5.4 Add delivery and read state

Current app can show “Sent” when the local queue is created, but it should later update to:

- `QUEUED` — stored locally, waiting for network.
- `SENDING` — WorkManager is uploading.
- `SENT` — accepted by Firestore.
- `DELIVERED` — recipient device received FCM.
- `READ` — recipient opened case/message.
- `FAILED` — needs retry.

This removes confusion and makes communication trustworthy.

---

## 6. Communication improvement ideas

### P0 — highest value, do these first

| # | Idea | Why it matters | Suggested implementation |
|---|---|---|---|
| 1 | **Push notifications for shared cases and replies** | Biggest communication gap today. Providers/patients will not miss updates. | Add Firestore triggers in `functions/index.js`, register FCM tokens per role, deep-link to case/thread. |
| 2 | **Real status labels instead of optimistic “Report sent”** | Patients need to know whether the report actually reached the provider. | Surface `syncStatus` from `SharedCase`; show queued/sending/sent/failed and allow retry. |
| 3 | **Threaded conversation per shared case** | Removes one-shot reply limitation. | Add `conversations` + `messages` subcollections; keep `shared_cases` as source of truth. |
| 4 | **Case opened/read receipt** | Patient knows a doctor/ASHA actually reviewed the report. | On provider case open, write `openedAt`, `openedBy`, `readAt`; notify patient once. |
| 5 | **Storage setup + deployment verification** | Voice notes, prescriptions, and future attachments depend on Storage. | Enable Firebase Storage in console, deploy `storage.rules`, then retest audio upload/playback. |
| 6 | **Fix stale documentation** | Current README/AI_USAGE describe old Gemini/Firebase AI behavior. | Update docs to Vercel Groq chat + TTS, current build commands, current known blockers. |

### P1 — strong product improvements

| # | Idea | Why it matters | Suggested implementation |
|---|---|---|---|
| 7 | **Attachment support in report sharing** | Patients need to share lab reports, prescriptions, scans, and photos. | Add image/PDF picker, compress images, upload to `shared-case-attachments/{patientUid}/{caseId}/...`, show thumbnails in case evidence. |
| 8 | **Structured vitals trend view** | Doctors need trends, not only isolated entries. | Draw BP/pulse/pain/spO2 timeline from `includedCheckIns`; add “worsening/improving” badge. |
| 9 | **Referral workflow** | ASHA can refer to doctor and track closure. | Add `referrals/{id}` with `fromAshaUid`, `toDoctorId`, `reason`, `status`, `caseId`, `followUpAt`. |
| 10 | **Appointment/consult request** | Communication becomes actionable. | Let patient request a time slot; doctor accepts/reschedules; notifications + calendar reminder. |
| 11 | **Follow-up tasks and reminders** | Improves adherence after consultation. | Provider creates follow-up task; patient gets reminder and can reply with check-in/voice note. |
| 12 | **Voice-to-text summaries for low-literacy users** | Voice notes are useful, but providers may want searchable text. | Use on-device or server transcription where available; show “transcript pending/failed” honestly. |
| 13 | **Translation of patient/provider messages** | Manipur needs English/Hindi/Meitei/Maring support. | Store original text + translated text + language tag; always show original on tap. |
| 14 | **Provider availability and specialty filters** | Patients currently see all approved doctors. | Add specialty, availability, languages spoken, and consultation mode fields to directories. |
| 15 | **Server-side provider search** | Full-directory fetch will not scale. | Add Firestore query endpoints/functions by district, village, specialty, availability with pagination. |

### P2 — advanced but valuable

| # | Idea | Why it matters | Suggested implementation |
|---|---|---|---|
| 16 | **Secure audio/video consultation** | Faster care for remote patients. | Use a HIPAA-aware provider or WebRTC with short-lived tokens; never invent homegrown encryption. |
| 17 | **Care timeline for patient** | Gives patient one simple story of care. | Combine check-ins, shared cases, replies, referrals, appointments, medicine changes into one timeline. |
| 18 | **Public-health dashboard for ASHA/admin** | Better village-level planning. | Aggregate anonymized counts: symptoms, red flags, overdue check-ins, vaccination gaps. |
| 19 | **Medication adherence loop** | Connects reminders with doctor feedback. | Patient marks taken; doctor sees adherence; missed doses trigger ASHA follow-up if consented. |
| 20 | **Smart escalation rules** | Red flags should reach the right person. | If check-in is `CRITICAL_RED`, create urgent case + notify ASHA/doctor + show 108 guidance. |
| 21 | **Consent center** | Builds trust and privacy. | Per-share consent, referral consent, location consent expiry, audio consent, and data retention controls. |
| 22 | **Audit log for all sensitive actions** | Important for clinical accountability. | Extend current audit logs to case open, reply, revoke, attachment view, location view. |
| 23 | **Patient-held QR health pass** | Faster identification at facility. | Generate signed QR containing minimal verified data; do not store sensitive PDFs in the QR. |
| 24 | **Offline provider inbox** | Field workers often have poor connectivity. | Cache assigned cases/messages, queue replies, show sync state, resolve conflicts by server timestamp. |

---

## 7. Broader app feature improvement ideas

### 7.1 Patient experience

- **Plain-language first screen**: “What do you need today?” with large voice-enabled tiles.
- **Guided care journey**: check-in → risk result → shared case → provider reply → follow-up.
- **Symptom trend explanations**: “Your headache is worse than last week” instead of raw numbers only.
- **Medicine change history**: who changed a medicine, when, and why.
- **Family caregiver mode**: allow a trusted family member to help, with explicit consent and limited access.
- **Accessible emergency card**: blood group, allergies, conditions, emergency contact, offline QR.
- **Personal health record**: lab reports, prescriptions, vaccinations, MCH records, and visit summaries in one place.
- **Trust badges**: “approved doctor”, “verified ASHA”, “source last verified date”.

### 7.2 Doctor experience

- **Priority inbox**: critical red cases first, then unread, then awaiting reply.
- **Case comparison view**: show current case beside previous check-ins and previous replies.
- **Quick reply templates** in local languages, editable before sending.
- **Voice prescription workflow** with playback before sending.
- **Referral and follow-up buttons** directly inside case detail.
- **Queue filters**: district, village, risk, unread, age group, MCH flag.
- **Clinical decision support** from local rules and AI, clearly marked as non-binding.

### 7.3 ASHA experience

- **Village task list**: overdue check-ins, pending referrals, red flags, follow-ups.
- **One-tap SOS acknowledgement**: doctor/patient sees that ASHA received it.
- **Offline-first roster**: cache assigned village data for low-network areas.
- **Visit logging with voice**: quick voice note after a home visit.
- **Notice approval workflow**: ASHA drafts, admin approves, then publishes.
- **MCH due list**: ANC, vaccines, and danger-sign follow-ups by village.

### 7.4 Admin experience

- **Provider verification checklist**: ID, license, district, village, languages, phone/email verification.
- **Role change history**.
- **Access removal reason and appeal workflow**.
- **Content moderation for community notices**.
- **Operational dashboard**: active patients, pending approvals, failed syncs, FCM delivery failures.

### 7.5 Trust, privacy, and safety

- **Data minimization**: send only what the recipient needs.
- **Granular consent**: separate consent for doctor, ASHA, location, audio, and attachments.
- **Auto-expiry**: location and attachments expire after a defined period.
- **Redaction tools**: blur names/IDs in uploaded report images before sharing.
- **Clear disclaimers**: MediBot is not a doctor; SOS does not dispatch ambulance automatically.
- **Provider identity verification**: show approval status and assigned area.
- **Patient-controlled revoke**: already exists for cases; extend to messages/attachments.

---

## 8. App quality improvement ideas

### 8.1 Correctness and testing

- Add Firestore rules unit tests for:
  - patient can read/write own check-ins.
  - only assigned approved doctor/ASHA can read non-revoked case.
  - patient can revoke but not alter reply fields.
  - provider can write only reply fields.
  - attachment paths match case participants.
- Add instrumented tests for:
  - share dialog validation.
  - offline queue → retry → sent status.
  - FCM deep link to case/message.
  - voice note playback and stop behavior.
- Keep existing unit tests and add CI:
  - `./gradlew testUserDebugUnitTest testAdminDebugUnitTest`
  - `./gradlew lintUserDebug lintAdminDebug`
  - `./gradlew assembleUserDebug assembleAdminDebug`
  - `npm run lint --prefix functions`

### 8.2 Security

- Put rate limiting and Firebase ID token verification on public Vercel `/api/chat` and `/api/tts`.
- Never log secrets or full patient context.
- Validate file MIME type, size, and extension on upload.
- Use short-lived signed URLs for attachments.
- Add audit logs for sensitive reads, not just writes.
- Review `firestore.rules` and `storage.rules` before every release.
- Add app integrity / Play Integrity checks where appropriate.

### 8.3 Reliability

- Show real sync state in UI.
- Add retry buttons for failed shared cases and messages.
- Add conflict handling when the same case is updated from two devices.
- Add network-aware image/audio upload with backoff.
- Track FCM token refresh and token removal on logout/provider removal.
- Add crash/performance monitoring with privacy-safe breadcrumbs.

### 8.4 Performance

- Replace full-directory fetch with paginated server queries.
- Paginate shared cases and messages.
- Compress images before upload.
- Cache provider avatars and scheme/facility JSON.
- Avoid rebuilding Coil `ImageLoader` per row; use a shared singleton/provider.
- Profile lazy lists with many check-ins and cases.

### 8.5 Accessibility and low-literacy design

- Keep large touch targets and strong contrast.
- Add screen-reader labels in local languages.
- Ensure every key action has audio explanation.
- Use icons + text + voice together, not icons alone.
- Test with slow network, low storage, muted device, and one-handed use.
- Validate Meitei and Maring with native speakers.

### 8.6 Documentation and deployment

- Update `README.md` and `AI_USAGE.md` to match current Vercel Groq/TTS setup.
- Add `DEPLOYMENT.md` with exact Firebase console steps, functions deploy, rules deploy, indexes deploy, and FCM setup.
- Document how to create the first `admin_users/{uid}` record.
- Document Storage setup and bucket rules.
- Add a “known limitations” section that is kept current.
- Never commit `.env`, `local.properties`, `keystore.properties`, or service account keys.

---

## 9. Recommended roadmap

### Phase 0 — immediately unblock and clean up

1. Enable Firebase Storage in the console and deploy `storage.rules`.
2. Verify voice note upload/playback end-to-end.
3. Add rate limiting and Firebase ID token verification to Vercel `/api/chat` and `/api/tts`.
4. Update `README.md` and `AI_USAGE.md` so they describe current behavior.
5. Make report delivery state visible: queued/sending/sent/failed.
6. Add FCM push for new shared cases and replies.

### Phase 1 — communication v2

1. Add `conversations` and `messages`.
2. Add threaded replies tied to a `SharedCase`.
3. Add delivery/read receipts.
4. Add image/PDF attachments.
5. Add deep links from notifications.
6. Add case-opened receipt for patient visibility.

### Phase 2 — clinical workflow

1. Add referrals from ASHA to doctor.
2. Add appointment/consult requests.
3. Add follow-up tasks and reminders.
4. Add vitals trend charts.
5. Add medication adherence loop.
6. Add provider availability/specialty/language filters.

### Phase 3 — scale and quality

1. Server-side paginated provider search.
2. Offline-first provider inbox.
3. Firestore rules tests and instrumented tests in CI.
4. Crash/performance monitoring.
5. Full localization review.
6. Privacy/auditing enhancements.

---

## 10. Current verified status

The following were completed and verified in the current session:

- Groq-backed chat endpoint live.
- Vercel TTS endpoint live with Neerja voices.
- Website shows real voice-service status.
- AI responses no longer start with generated titles.
- MediBot answer text uses bold, dark, modern styling with point-wise lead headings.
- Top header speaker buttons use animated `speaker_icon.gif`.
- `heart_beat_pulse.gif` removed from the first Daily Check-in question only.
- Community Notices dialog enlarged.
- CareTeam district dropdown lists all 16 Manipur districts.
- Global ripple/pressed rectangle removed.
- App verified with:

```bash
git diff --check
./gradlew compileUserDebugKotlin lintUserDebug assembleUserDebug
adb install -r app/build/outputs/apk/user/debug/app-user-debug.apk
adb shell am start -n com.example.hackathon/.MainActivity
```

All of the above succeeded.

Backend commits pushed:

```text
4ce059a Remove generated answer titles
05ff079 Show voice service status on site
1de4c0e Use working Microsoft Edge TTS client
2048d81 Use supported Vercel Node runtime
ac47851 Add Indian English TTS endpoint
0cf1381 Add consistent chat answer titles
df212b2 Use plain concise chat response format
a506638 Fix Groq chat history message format
```

The Android app working tree has many changes and new files; no app commit was created because none was requested.

---

## 11. Known blockers and risks

| Blocker/risk | Status |
|---|---|
| Firebase Storage console setup | Not completed; storage rules deployment previously failed. |
| Push notifications for shared cases/replies | Not implemented. |
| Patient–provider chat | Not implemented. |
| Firestore chat saving for MediBot | Not implemented. |
| Rate limiting / Firebase ID token verification on Vercel endpoints | Not implemented. |
| Health Pass QR | Placeholder only. |
| Maring language | Future support only; selector does not show it. |
| Facilities data | Only a small static sample; many districts missing. |
| Docs | README/AI_USAGE still describe old Gemini/Firebase AI behavior. |
| Clinical validation | Prototype only; not a certified medical device. |

---

## 12. Final recommendation

The best next build target is **“Communication v2”**:

1. Add FCM push notifications.
2. Add real delivery/status labels.
3. Add threaded conversation per shared case.
4. Add attachment sharing.
5. Add referral and follow-up workflow.

This keeps the current app’s strong clinical case structure, removes the biggest communication gaps, and gives patients, doctors, and ASHA workers a reliable shared workflow instead of isolated one-way reports.
