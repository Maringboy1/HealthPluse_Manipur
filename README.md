<div align="center">

<img src="assets/logo.png" alt="HealthPulse Manipur logo" width="170" />

# HealthPulse Manipur

**One app. Four roles. Honest healthcare workflows for Manipur.**

> ### 🏥 Healthcare, Wellbeing & Service Delivery

`Kotlin` · `Jetpack Compose` · `Material 3` · `MapLibre Native` · `Firebase`

<table>
  <tr>
    <td colspan="2" align="center">
      <b>🏆 Team MedX</b><br />
      <sub>NIELIT, Imphal</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <b>Dr. Gayatri Mutum</b><br />
      <sub>Member · NIELIT, Imphal</sub>
    </td>
    <td align="center">
      <b>Koning Moshilning</b><br />
      <sub>Member · NIELIT, Imphal</sub>
    </td>
  </tr>
</table>

</div>

---

> **Clear note for viewers:** This is a high-quality Android prototype, not a certified medical device. It never claims a confirmed appointment, real payment success, ambulance dispatch, delivery receipt, legal consent, or certified hospital data unless a real service has actually confirmed it.

---

## ⚡ At a glance

| Item | Detail |
|---|---|
| **Product** | Offline-aware healthcare companion for patients, doctors, ASHA workers, and administrators. |
| **Theme** | Healthcare, Wellbeing & Service Delivery. |
| **Team** | **MedX** — Dr. Gayatri Mutum and Koning Moshilning, NIELIT, Imphal. |
| **Platform** | Native Android, Kotlin, Jetpack Compose, Material 3, Navigation 3. |
| **App variants** | **User** `com.example.hackathon` and **Admin** `com.example.hackathon.admin`. |
| **Core strength** | Structured daily check-ins → shared cases → provider review → honest reply status. |
| **Map** | Native Kotlin + MapLibre Android map of Manipur with 16 district boundaries and 127 facility records. |
| **Booking** | Service-driven appointment URL, payment WebView, service-issued QR ticket, and labelled demo ticket. |
| **Language** | English, Hindi, Manipuri/Meitei; map labels also support English/Meiteilon. Maring is future support. |
| **Design** | Calm clinical palette, dark mode, large readable text, audio help, low-literacy friendly flow. |
| **Safety** | No fake KPIs, no fake delivery counts, no guessed pins, no localhost links, no payment secrets in APK. |
| **Public release** | Showcase only: README, license, and visual assets. Source stays private during the hackathon. |

---

## 🧭 How the full product will work

> **Status key:** **Now** = working prototype · **Next** = planned first production pass · **Later** = planned after real services are deployed. No future item is shown as already live.

### 1 · Full care and data flow

```mermaid
flowchart TD
  subgraph ACCESS["1 · Access and role resolution · Now"]
    A[Open app: splash, language, permissions] --> B{Firebase session found?}
    B -- No --> C[Patient or registration flow]
    B -- Yes --> D[Resolve role: patient, doctor, ASHA, admin]
  end

  subgraph CAPTURE["2 · Patient capture · Now"]
    D --> E[Patient Home: check-in, voice, reports, MCH, reminders]
    E --> F[Local red-flag rules before any network call]
    F --> G[Save locally first]
    G --> H[Build shared case: selected check-ins, voice note, optional fresh GPS]
  end

  subgraph SYNC["3 · Sync and honesty · Now + Next"]
    H --> I{Network available?}
    I -- No --> J[WorkManager queue with backoff and retry]
    J --> I
    I -- Yes --> K[Firebase ID token]
    K --> L[Upload voice and media before case state changes]
    L --> M{Firestore accepts case?}
    M -- No --> N[Local failed state with manual retry]
    N --> I
    M -- Yes --> O[State: Sent to cloud]
  end

  subgraph REVIEW["4 · Provider review · Now"]
    O --> P{Assigned provider}
    P -- Doctor --> Q[Doctor shared-case queue]
    P -- ASHA --> R[ASHA patient queue]
    Q --> S[Open evidence: summary, vitals, symptoms, voice, map link]
    R --> S
    S --> T[Audited open event]
    T --> U[Text reply or voice prescription]
  end

  subgraph UPDATE["5 · Patient update · Now + Next"]
    U --> V[Write reply to shared case]
    V --> W[Patient Updates screen]
    W --> X[Mark seen only when opened]
    X --> Y[Push notification and deep link: Next]
  end

  subgraph AI["6 · AI and voice boundary · Now"]
    E --> Z[MediBot request with sanitized context]
    Z --> AA{Signed in and HTTPS endpoint reachable?}
    AA -- No --> AB[Fail closed with clear unavailable message]
    AA -- Yes --> AC[Informational answer with read-aloud]
    AC --> AD[Never a diagnosis]
  end

  subgraph ADMIN["7 · Admin governance · Now + Later"]
    D --> AE[Admin app: approvals, village assignment, access removal]
    AE --> AF[Server-provisioned admin authority]
    AF --> AG[Verification checklist, moderation, dashboard: Later]
  end
```

### 2 · Map, booking, payment and ticket flow

```mermaid
flowchart TD
  subgraph MAP["Map to care navigation · Now"]
    A[Open native Manipur map] --> B[Load state outline and 16 district boundaries]
    B --> C[Merge 127 facility records: published pins only]
    C --> D[Search, filters, saved places and detail card]
    D --> E{Choose action}
  end

  E -- Route --> F[OSRM drive, walk or cycle with straight-line fallback]
  E -- Emergency --> G[108 or 102 guidance, SMS, share and Plus Code]
  E -- Book --> H[Prefill handoff with stable facility ID]

  subgraph BOOK["HTTPS booking service · Real service only"]
    H --> I{HTTPS URL configured by administrator?}
    I -- No --> J[Block with clear setup message]
    I -- Yes --> K[Booking form: doctor, date, time and reason]
    K --> L[Server-side Cashfree checkout]
    L --> M[Service polls real payment status]
    M --> N{Service confirms payment?}
    N -- No --> O[Show pending or failed; no success claim]
    N -- Yes --> P[Service issues QR ticket]
    P --> Q[PDF download, scan and history stay in service]
  end

  P --> R[Native bridge returns service-issued ticket]
  R --> S[App stores and displays ticket locally]
  S --> T[Demo path labelled: Demo, no payment taken]
```

### 3 · Weak network and SOS flow

```mermaid
flowchart TD
  A[SOS pressed] --> B{Cellular SMS available?}
  B -- Yes --> C[Send SMS with location link to configured contacts]
  B -- No --> D[Open 108 dialer fallback]
  C --> E[Show: request sent, delivery not confirmed]
  D --> F[Show: calling 108, no automatic dispatch]

  G[Normal data flow on weak network] --> H[Local drafts stay on device]
  H --> I{Network returns?}
  I -- No --> J[Honest waiting state, no delivery claim]
  I -- Yes --> K[Upload media, sync case, retry failed rows]
  K --> L[Planned: store-and-forward and verified responder roles]
```

### The journey in plain words

1. **Capture:** The patient records symptoms, BP, pulse, stroke observations, notes, or a voice note. Local red-flag rules run before any network call.
2. **Save first:** Data is saved on the device. If the network is weak, it waits in a queue with backoff and retry; it is not called delivered.
3. **Sync honestly:** In the full version, media uploads first and the case is marked synced only after the backend accepts it.
4. **Review:** The shared case appears to the assigned doctor or ASHA worker with structured evidence, not just a free-text message.
5. **Reply:** The provider sends text or a voice reply. Delivery and read states will only appear when the client and server actually confirm them.
6. **Update:** The patient sees the reply in Updates. Push notifications and deep links are the next communication upgrade.
7. **Find care:** The native map shows published facility pins, address-only records, district boundaries, filters, routing, SOS, and helplines.
8. **Book and pay:** A facility handoff opens a real HTTPS booking service. Payment success and QR tickets come only from that service, never from the app alone.
9. **Escalate:** SOS stays usable through SMS and the 108 dialer. Offline responder workflows are planned, not claimed as live dispatch.

### State dictionary

| State | Meaning | Rule |
|---|---|---|
| **Draft / Waiting** | Saved only on the device. | Never shown as delivered. |
| **Queued** | Waiting for network or retry. | Backoff and manual retry are visible. |
| **Sending** | Upload is in progress. | Media is uploaded before case state changes. |
| **Sent to cloud** | Backend accepted the case. | This is not the same as reviewed. |
| **Reviewed** | Provider replied. | Never renamed to “Viewed”. |
| **Delivered / Read** | Receipt confirmed by a real client or server event. | Planned only; not claimed now. |
| **Paid** | Payment confirmed by the booking service. | App never invents payment success. |
| **Demo** | Local showcase path. | Clearly labelled “Demo — no payment taken”. |

### Trust gates in every step

- **No fake confirmation:** Queued, sent, reviewed, delivered, and paid are separate states.
- **No local secrets:** Payment and webhook secrets stay server-side.
- **No loopback links:** No localhost, emulator loopback, or hidden demo URL is embedded in the app.
- **No guessed care data:** Unverified facilities stay address-only; AI output is informational, not diagnosis.

---

## 💡 MVP focus and uniqueness

- **MVP:** A focused bridge from daily check-in → structured shared case → doctor/ASHA review → honest reply, usable on weak networks.
- **Uniqueness:** One app connects patients, doctors, ASHA workers, and administrators with the same case record, plus a native Manipur map and service-driven booking handoff.
- **Why BP and stroke first:** They can be captured with simple questions and explained clearly to a care team. The same case model can expand to more conditions later.
- **Low-infrastructure first:** Device-local drafts, queued sync, retry, SMS/dialer SOS, read-aloud help, and large touch targets come before decorative features.
- **Operational decisions still open:** Dedicated doctor availability, NGO responder roles, and hardware support for remote BP/temperature measurement are product decisions for the full rollout, not current claims.

---

## 🎯 What the app does

- Records daily health check-ins with symptoms, BP, pulse, stroke observations, notes, and voice.
- Turns check-ins into structured shared cases for doctors and ASHA workers.
- Lets patients build a care team from approved providers.
- Shows honest case states: **Waiting**, **Not sent**, **Sent to cloud**, **Reviewed**.
- Gives doctors and ASHA workers a review queue, evidence view, and text/voice reply workflow.
- Gives administrators provider approval, village assignment, and access-removal tools.
- Provides medicine reminders, reports, MCH records, community notices, and health schemes.
- Opens a native interactive Manipur healthcare map with search, filters, routing, SOS, and saved places.
- Moves appointment, payment, and QR ticket handling to a real service URL supplied by an administrator.
- Keeps weak-network behavior honest with local drafts, queued sync, backoff, retry, and SMS/dialer SOS.
<<<<<<< HEAD
- Generates an **offline emergency health card** with a QR code containing blood group, allergies, emergency contact, current medicines, and last vitals — scannable by any doctor, ASHA worker, or paramedic without internet.
=======
>>>>>>> origin/main

---

## 🩺 Why it matters

| Field problem | HealthPulse answer |
|---|---|
| Weak network hides whether data reached a provider. | Local save, queued sync, and honest sent/reviewed wording; delivery receipts are only planned after real confirmation. |
| Low-literacy and language barriers slow care. | Voice notes, read-aloud help, large touch targets, and English, Hindi, and Meitei support. |
| Facility data can be stale or guessed. | Published pins only, address-only records for unverified data, and planned source/freshness chips. |
| Emergency help needs a usable fallback. | SMS and 108 dialer now; offline responder workflows are planned, not claimed as dispatch. |
| Appointments and payments are easy to fake in demos. | HTTPS service handoff, service-issued tickets, and a clearly labelled demo path. |

---

## 🎬 Demo path for reviewers

1. **Patient Home:** check the lower floating bar, splash-to-home entrance, and no back button on Home.
2. **Daily check-in:** record symptoms and a voice note, then see the honest local/synced state.
3. **Care Team:** share selected check-ins with a doctor or ASHA worker, with optional GPS.
4. **Doctor or ASHA view:** open the shared case, review evidence, and reply with text or voice.
5. **Map:** open the native Manipur map, search a facility, filter, route, and check SOS/helplines.
6. **Appointment:** use a configured HTTPS booking service only; demo mode stays labelled “no payment taken”.

> Reviewers should judge the honesty of states as carefully as the screens: the app never invents delivery, payment, consent, dispatch, or certified data.

---

## 👥 Four role experiences

### 1. Patient

- **Home dashboard:** today’s status, clinical overview, nearby care, notices, shortcuts, and emergency action.
- **Floating bottom bar:** Home · Medicines · Appointments · Care Team · Updates.
  - Rounded, elevated, placed low above system navigation.
  - Hidden during the splash screen; slides in smoothly on Home.
  - Hides while scrolling and returns when scrolling settles.
  - No back button on Patient Home.
- **Daily check-in:** adaptive questions, feeling/severity/duration/trend, symptoms, BP, pulse, stroke checks, notes, and voice note.
- **Voice-note-only check-in:** records audio without forcing questionnaire answers. Upload success is “Sent to cloud”; failure stays local with retry.
- **MediBot AI chat:** informational guidance, local red-flag rules first, read-aloud playback, and fail-closed behavior without a Firebase ID token.
- **Care team:** browse approved doctors/ASHAs, filter by district, add/remove members.
- **Share report:** choose doctor/ASHA/both, select check-ins and date range, add voice, optionally include GPS.
- **Updates:** see provider replies and app notices; an update is marked seen only when opened.
- **Medicines:** daily alarms, snooze, mark-taken, boot/time receivers, notification channel.
- **Reports:** store report photos locally and share files with Android FileProvider.
- **MCH:** mother profile, ANC milestones, danger signs, vaccine schedule, growth records, reminders.
- **Notices:** health camps, vaccination, outbreak warnings, expiry, and read-aloud.
- **Schemes:** CMHT, PM-JAY, JSSK information with voice summaries.
- **Health Pass:** dedicated future-facing screen; QR issuance is not claimed as complete.
<<<<<<< HEAD
- **Emergency health card:** one tap from Home or Profile opens a full-screen offline QR card with blood group, allergies, emergency contact, current medicines, and last vitals. Includes consent gate, Hide/Renew controls, and a share sheet.
=======
>>>>>>> origin/main
- **Profile:** theme control, privacy-conscious AI preference, device-local consent acknowledgement, feedback email draft.

### 2. Doctor

- **Docked navigation:** Queue · Patients · Alerts · Analytics.
- Reviews shared cases assigned to the signed-in doctor.
- Opens structured evidence: patient summary, check-ins, vitals, symptoms, notes, voice, and optional map link.
- Sees a blood-pressure trend card with honest “patient-entered, not measured by app” labelling.
- Sends text replies or voice prescriptions.
- Audit-logged case opening and replies.
- Local visit summaries from deterministic Kotlin rules, not a certified diagnosis.
- Real local KPIs: shared cases, red-priority count, AI-handover availability, active notices.
- Notice and e-prescription wording clearly says what is local and what has not been sent.
<<<<<<< HEAD
- **Scan health card:** on the Patients tab, a "Scan a health card" button opens the photo picker, decodes the patient's emergency QR, and shows blood group, allergies, contact, medicines, and vitals with a staleness warning if the card is more than 30 days old.
=======
>>>>>>> origin/main

### 3. ASHA worker

- **Docked navigation:** Patients · Overdue · Alerts · Log Visit · Area Stats.
- Reviews assigned patients and patient-shared updates.
- Replies with text or voice.
- Works with village assignments and district information.
- Publishes community notices with local daily limit and honest sync wording.
- Receives village SOS alerts when Firebase messaging is deployed/configured.
- Shows real receipt counts only when available; otherwise says receipts are unavailable.
- Home-visit logging is clearly labelled **draft only** and not saved/sent.
<<<<<<< HEAD
- **Scan health card:** on the roster screen, a "Scan a patient health card" button decodes the emergency QR and displays blood group, allergies, contact, medicines, and vitals for field use.
=======
>>>>>>> origin/main

### 4. Administrator

- Separate Admin app identity.
- Reviews pending doctor and ASHA registrations.
- Approves providers.
- Browses approved providers.
- Assigns ASHA villages and districts.
- Removes provider access.
- Admin privileges are provisioned server-side, not created by the app itself.

---

## 🗺️ Native Manipur healthcare map

- **Native Kotlin + MapLibre Android** screen; the HTML map is kept as the authoritative feature reference and fallback artifact.
- Bundled Manipur state outline and **16 district boundaries**.
- **127 facility records** with published-pin/address-only handling.
- Only published, plausible coordinates become pins. Address-only and `not_verified` records never get guessed locations.
- Cluster view at low zoom; individual pins and labels at high zoom.

### Map controls

- Deep zoom, pinch zoom, fly-to, and “Manipur view”.
- Standard / satellite basemaps.
- Light / dark map theme.
- English / Meiteilon labels.
- Locate-me with real device GPS/network fix.
- Drop-pin reference point.
- Live coordinate readout and scale information.
- Clean-map/immersive mode.
- Help legend and layered hardware-back handling.

### Search and filters

- Search names, aliases, districts, landmarks, addresses, and ownership.
- Live suggestions, keyboard navigation, `/` focus, and friendly empty state.
- Nominatim fallback for unknown place names.
- Facility tier filters and service filters.
- Saved places stored on the device.
- Facility and district detail cards.
- Local photos where available.

### Field and emergency tools

- OSRM routing with **drive / walk / cycle** modes.
- Distance and travel-time estimates.
- Straight-line fallback when live routing is unavailable.
- Nearest emergency facility and helpline sheet.
- 108/102 guidance, Plus Code, SMS, share, and copy actions.
- Suggest Exact Pin JSON export for field-verified corrections.
- Offline-cache request with progress; not claimed as a guaranteed full offline map.
- Prefilled booking handoff using the stable facility ID.

---

## 🧾 Appointment → payment → ticket

1. Choose a listed Manipur health centre and fill doctor, date, time, and reason.
2. The app prefills the centre from the bundled facility directory.
3. An administrator supplies an **HTTPS booking-service URL**.
4. No localhost, emulator loopback, hidden demo URL, or payment secret is embedded in the APK.
5. The booking service handles the real form steps, Cashfree checkout, status polling, QR ticket, PDF download, scanning, and history.
6. The service returns a service-issued ticket to the app through a native bridge.
7. The app stores and displays the ticket locally.

- **Demo path:** clearly labelled **“Demo — no payment taken”**.
- **Real payment:** only claimed when the booking service confirms it.
- **Ticket:** service-issued, never invented by the Android app.

---

## 🛡️ Trust built in

- **No false Viewed state:** a reply means Reviewed, never “Viewed”.
- **No invented metrics:** doctor KPIs, notices, and ASHA alerts avoid fake numbers and fake progress.
- **No silent data loss:** sign-out warns when unsent records exist and offers “Stay signed in”.
- **UID-scoped cleanup:** clearing queue data does not discard another account’s unsent records.
- **Backoff and retry:** WorkManager uses persisted unique work, connectivity constraints, exponential backoff, retry records, and explicit retry for failed rows.
- **Owner-scoped rules:** voice notes and shared cases use owner-scoped Firestore/Storage rules.
- **Honest AI boundary:** AI chat requires a Firebase ID token and fails closed when unavailable.
- **Device-local acknowledgement:** consent tap is not legal consent or DPDP proof.
- **Honest SOS:** SMS permission is checked, 108 dialer fallback is available, and no delivery/dispatch is claimed.
- **Honest map data:** working directory, not a certified live register.
- **No secrets in APK:** Cashfree/webhook/ticket secrets stay server-side.

---

## 🔧 The full system around the app

| Layer | Full version | Honest boundary |
|---|---|---|
| **Identity and roles** | Firebase Auth resolves patient, doctor, ASHA, and admin roles. | Admin privileges are provisioned server-side; the app does not grant itself authority. |
| **Clinical data** | Check-ins and shared cases live in owner-scoped cloud records with local drafts. | A local acknowledgement is not legal consent. |
| **Sync** | Media uploads first, then case state updates; failed work retries with backoff. | Queued data is never shown as delivered. |
| **Communication** | Planned conversations, attachments, push notifications, deep links, and real receipt states. | Current build has in-app updates and replies, not read receipts. |
| **AI and voice** | Signed-in HTTPS AI/TTS endpoints with sanitized context and local red-flag rules. | No offline AI generation and no diagnosis. |
| **Map services** | Native MapLibre screen, bundled boundaries/directory, OSRM routing, Nominatim fallback, and offline cache request. | Tiles, routing, lookup, and photos need internet; cache is not guaranteed offline coverage. |
| **Booking and payment** | Administrator-supplied HTTPS service handles checkout, status polling, QR ticket, PDF, and history. | APK contains no payment secrets and never invents success. |
| **Operations** | Provider verification, notice moderation, role history, and an admin dashboard are planned. | Current admin tools cover approval, assignment, browsing, and access removal. |
| **Quality** | CI builds, unit/instrumented tests, rules tests, lint, privacy-safe monitoring, and deployment docs are planned. | Verification snapshot below lists what has already passed. |

---

## 🧠 AI and voice, with boundaries

- Local red-flag rules run before any AI network request.
- Live AI needs network access and a signed-in Firebase user.
- No offline AI generation; deterministic rules and fixed unavailable messages are not “AI answers”.
- Optional profile context is off by default and uses only allow-listed broad labels.
- Excluded from optional context: name, phone, village, exact address, IDs, UIDs, health-card numbers.
- Device speech-to-text shows a candidate transcript with **Use this text / Discard**.
- Nothing is applied until the user confirms.
- Unsupported Meitei/Maring transcription is not mislabelled as successful English transcription.
- AI answers are informational, not a diagnosis.

---

## 🎨 Design and accessibility

- Material 3 components and theme-aware colors in light/dark mode.
- Plus Jakarta Sans display type; Bodoni Moda used sparingly.
- Health status colors: green = positive, amber = caution, red = emergency.
- 48dp practical touch targets and clear content descriptions.
- Speak-aloud actions for low-literacy support.
- System animation-scale respect and restrained motion.
- Consistent 72dp minimum headers on detail screens.
- Shared docked role bars for doctor, ASHA, and admin.
- Floating rounded patient bar with smooth entrance and idle restore.

---

## 📦 What is inside this folder

- `README.md` — this direct, GitHub-rendered overview.
- `assets/` — logo used in the showcase.
- `LICENSE` — MIT license.

Only the showcase material is kept here. The project source code is not included in this public release.

---

## 🚀 Full roadmap — what will be added

> This is a plan, not a promise of live service. Every item says **what it adds** and **how it will work**. Future features stay labelled as future; current limits are listed below.

### 🥇 Next — communication v2

| Feature | What it adds | How it will work |
|---|---|---|
| **Push notifications** | Patient, doctor, and ASHA workers get alerts for new cases, replies, notices, and SOS. | Server-side triggers send FCM tokens and open the exact case, conversation, or updates screen. |
| **Real sync and delivery states** | `QUEUED`, `SENDING`, `SENT`, `DELIVERED`, `READ`, and `FAILED` replace optimistic wording. | Client state changes only after local storage, server acceptance, device receipt, or an actual open event confirms it. |
| **Threaded conversations** | Follow-up questions stay attached to the original shared case. | A conversation and message thread sit around the case; the case remains the clinical source of truth. |
| **Case-opened receipt** | Patients can see that a provider opened the report. | The provider opening the evidence writes an audited opened/read event; “Viewed” is never faked. |
| **Attachments and Storage** | Lab reports, prescriptions, scans, photos, and audio can be shared. | Files are validated, uploaded first, and linked to the case only after upload succeeds; signed URLs expire. |
| **Deep links** | A notification opens the right screen, not just the app home. | App links point to case, conversation, notice, or updates routes with role checks. |
| **Voice transcript summaries** | Voice notes become searchable text for providers. | On-device or server transcription shows **transcript pending** or **failed** honestly; audio stays primary. |
| **Message translation** | English, Hindi, Meitei, and later Maring conversations become readable across roles. | Original text, translated text, and language tag are stored together; original is always viewable. |
| **Referral workflow** | ASHA workers can refer to a doctor and track closure. | A referral record carries sender, receiver, reason, case link, status, and follow-up date. |
| **Appointment or consult request** | Care becomes actionable after review. | Patient suggests a slot, provider accepts or reschedules, and the real booking service confirms it. |
| **Follow-up tasks** | Providers can ask for another check-in after consultation. | A task with due date and reminder appears for the patient; completion links back to the case. |
| **Provider availability and filters** | Patients see doctors and ASHAs by specialty, availability, language, and consultation mode. | Directory fields are added and queried server-side; no full-directory download is required. |

### 🧑‍⚕️ Next — patient and personal health

<details>
<summary><b>Show all patient-facing additions</b></summary>

| Feature | What it adds | How it will work |
|---|---|---|
| **Voice-first assistant** | Patients record care information by voice without answering every question. | Voice capture is the first step; structured fields are optional and the recording remains the source. |
| **Audio-to-text guide** | Instructions and questions are spoken in supported languages. | Text-to-speech reads guided steps; native Android speech fallback covers failures. |
| **Plain-language first screen** | A simple “What do you need today?” entry point for low-literacy users. | Large voice-enabled tiles replace dense menus for the most common actions. |
| **Guided care journey** | One path from check-in to follow-up. | check-in → risk result → shared case → reply → follow-up, with state shown at every step. |
| **Symptom trend explanations** | Plain-language changes instead of raw numbers only. | Deterministic rules compare recent entries and say “better”, “worse”, or “not enough data” without diagnosis. |
| **Full vitals graphs** | BP, pulse, pain, temperature, and SpO2 can be plotted over time. | Patient-entered or device-supplied values are labelled by source; missing data is never filled in. |
| **Medicine change history** | Patients see who changed a medicine, when, and why. | Medication events are appended to the care timeline and shown beside adherence. |
| **Medication adherence loop** | Reminders connect to care review. | Marking taken or missed is recorded; missed doses can trigger ASHA follow-up only with consent. |
| **Family caregiver mode** | A trusted family member can help with limited access. | Explicit patient consent defines which actions are allowed and can be revoked. |
<<<<<<< HEAD
| **Accessible emergency card** ✅ Now | Blood group, allergies, conditions, and emergency contact are available offline. | A minimal patient-held QR shows verified essentials; sensitive PDFs are not encoded into the QR. |
| **Patient-held QR health pass** ✅ Now | Faster identification at a facility. | A signed QR contains minimal verified data and expires or refreshes under policy. |
=======
| **Accessible emergency card** | Blood group, allergies, conditions, and emergency contact are available offline. | A minimal patient-held QR shows verified essentials; sensitive PDFs are not encoded into the QR. |
| **Patient-held QR health pass** | Faster identification at a facility. | A signed QR contains minimal verified data and expires or refreshes under policy. |
>>>>>>> origin/main
| **Personal health record** | Labs, prescriptions, vaccinations, MCH records, and visit summaries live together. | Each item carries source, date, and visibility; patient-controlled sharing applies. |
| **Trusted source badges** | Approved doctor, verified ASHA, and data freshness are visible. | Badges come from server records and last-verified dates, not from local guesses. |
| **Personalised AI assistant** | AI can use relevant health context with consent. | Only allow-listed broad labels are used; names, phones, addresses, IDs, UIDs, and health-card numbers stay excluded. |
| **Governed AI hospital suggestions** | Hospital ideas use health context and location. | Suggestions explain why they appeared, use verified directory fields, and are never presented as certified or definitive. |
| **Profile feedback by email** | App reviews reach a real recipient. | A configured server-side mail endpoint sends the review; the app does not pretend a draft was delivered. |

</details>

### 🩺 Next — doctor, ASHA, admin, and operations

<details>
<summary><b>Show all role and operations additions</b></summary>

| Feature | What it adds | How it will work |
|---|---|---|
| **Doctor priority inbox** | Critical cases and unanswered items come first. | Sorting uses risk, unread state, and waiting time; no fake priority numbers. |
| **Doctor queue filters** | District, village, risk, unread, age group, and MCH flag narrow the list. | Filters run on server queries and keep role scope. |
| **Case comparison view** | Current evidence sits beside earlier check-ins and replies. | The evidence panel loads linked history with timestamps and source labels. |
| **Quick reply templates** | Local-language replies are faster to send. | Templates are editable before sending and never auto-send. |
| **Voice prescription workflow** | Doctors record, replay, then send voice instructions. | Playback confirmation comes before upload; sent state follows server acceptance. |
| **Referral and follow-up buttons** | Available directly inside case detail. | The case links to referral and task records instead of duplicating data. |
| **Non-binding decision support** | Local rules and AI can highlight things to review. | Output is marked informational and cannot override clinician judgement. |
| **ASHA village task list** | Overdue check-ins, red flags, referrals, and follow-ups appear in one list. | Tasks are derived from assigned village records and real server state. |
| **One-tap SOS acknowledgement** | Sender sees that an ASHA received the alert. | Acknowledgement is written only when the responder device confirms it. |
| **Offline-first roster and inbox** | Field workers keep working with poor connectivity. | Assigned cases and messages are cached; replies queue locally and resolve by server timestamp. |
| **Voice home-visit logging** | A visit can be recorded quickly by voice. | Audio is attached to the visit record with draft and synced states. |
| **Notice approval workflow** | ASHA drafts are reviewed before publication. | Draft → admin approval → publish, with expiry and read-aloud support. |
| **MCH due list** | ANC, vaccines, and danger-sign follow-ups are grouped by village. | Due items come from MCH records and schedules; completed items require confirmation. |
| **Doctor availability for SOS** | Escalation has a defined recipient. | Availability, on-call windows, and assignment rules are configured server-side. |
| **NGO responder roles** | Another verified responder type can support or replace ASHA workflows. | Roles are server-provisioned with scoped permissions and audit trails. |
| **Dedicated doctor model** | A named doctor can own a care panel. | Assignment is an admin/server decision, not something the app self-assigns. |
| **Provider verification checklist** | Doctor and ASHA approval becomes auditable. | ID, license, district, village, languages, and contact verification are recorded before approval. |
| **Role change history** | Every role change is traceable. | Append-only audit records store actor, reason, time, and affected user. |
| **Access removal reason and appeal** | Removal is explainable and reviewable. | Reason and appeal path are stored with the access record. |
| **Content moderation** | Community notices can be reviewed before wide release. | Admin queue holds flagged notices and publishes only after approval. |
| **Operational dashboard** | Admins see active patients, pending approvals, failed syncs, and FCM failures. | Aggregates come from server data and show real counts only. |

</details>

### 🗺️ Later — map roadmap

<details>
<summary><b>Show all map additions</b></summary>

| Feature | What it adds | How it will work |
|---|---|---|
| **Open now status** | An hours parser shows current open/closed state. | OPD hours are parsed against local time and shown as a badge and filter. |
| **Nearest list** | Facilities sort by distance from the user or reference pin. | Haversine distance ranks address-free or published-pin records only; address-only records stay in a separate list. |
| **Shareable view URL** | A map view can be bookmarked or shared. | Center, zoom, and selected facility are encoded into a link and restored on open. |
| **Print and CSV export** | A district view becomes usable offline. | The visible facility list exports with source and freshness columns. |
| **Map accessibility pass** | Keyboard and screen-reader use becomes reliable. | Focus order, ARIA labels, high-contrast focus rings, and result-count announcements are added. |
| **Auto theme by system** | The map follows light or dark system setting. | System preference is the default and manual override remains available. |
| **Density heatmap and coverage stats** | Planning view shows gaps. | Facilities per district, zero-facility districts, and verified-coordinate percentage are computed from the directory. |
| **Compare and shortlist** | Two or three facilities can be compared. | Type, distance, services, beds, hours, and source freshness appear side by side. |
| **Blood bank and pharmacy finder** | One-tap nearest results for critical needs. | Existing service tags filter the directory and rank by distance. |
| **Route alternatives** | More than one route can be offered. | OSRM alternatives and avoid options are requested and fall back honestly when unavailable. |
| **Facility photos with lightbox** | Visual confirmation support is added. | Photos are optional, credited, and show a placeholder when absent. |
| **Correction queue** | Field-verified fixes can be reviewed. | Suggested pins and data fixes enter an exportable queue for maintainers; they do not silently alter the register. |
| **Stronger offline map** | More map areas work without internet. | Tiles, boundaries, and directory data are cached with clear coverage status and expiry. |
| **Installable HTML reference app** | The fallback map can install as a PWA. | Manifest and service worker cache the app shell and data for controlled offline use. |
| **Hindi and more languages** | Map labels and controls widen. | The i18n table grows with native-speaker review; unsupported languages fall back clearly. |
| **Live facility backend** | Directory updates no longer require rebuilding the app. | A governed API/CMS serves facilities, hours, coordinates, and last-verified dates. |
| **Accounts and synced saved places** | Saved facilities follow the user across devices. | Saved places are user-scoped and sync with conflict rules. |
| **Emergency mode with call confirm** | A focused one-screen SOS is added. | Nearest facility is confirmed before dialing and location can be shared with a chosen contact. |
| **First-run map hints** | New users understand controls faster. | Short hints explain search, filters, locate, routing, and SOS without blocking the map. |
| **Restrained map motion** | Pins and panels feel smoother. | Motion respects reduced-motion settings and stays interruptible. |
| **Scale bar and north indicator** | Field orientation improves. | Scale follows zoom and the north marker stays fixed. |
| **Freshness chip per facility** | Users see how old the record is. | Source and verification dates drive the chip; missing dates say unknown. |

</details>

### 🔐 Later — safety, offline, and platform

<details>
<summary><b>Show all trust, offline, and engineering additions</b></summary>

| Feature | What it adds | How it will work |
|---|---|---|
| **Legal and DPDP-ready consent** | Consent becomes versioned and auditable. | A sign-in or registration popup records version, purpose, choice, time, and revocation; device-local acknowledgement remains separate. |
| **Granular consent center** | Location, audio, attachments, referrals, and caregiver access are controlled separately. | Each purpose has its own toggle, expiry, and revocation path. |
| **Auto-expiry** | Sensitive location and attachments do not live forever. | Policies expire links and records after a defined period with clear user notice. |
| **Redaction tools** | Names and IDs can be hidden in shared images. | Blur tools run before upload and originals stay on device unless the user chooses otherwise. |
| **Audit log for sensitive reads** | Case opens, attachment views, location views, replies, and revokes are traceable. | Append-only records include actor, role, time, and object. |
| **Provider identity verification** | Approved status and assigned area are visible. | Badges read from server verification records. |
| **Patient-controlled revoke** | Revocation extends beyond cases. | Messages, attachments, and caregiver access can be revoked with server propagation. |
| **Offline SOS beyond SMS and dialer** | Poor-network escalation gets more options. | Store-and-forward alerts and device-supported local responder paths are attempted; dispatch is never claimed until confirmed. |
| **Full offline field operation** | Weak-infrastructure areas keep more functionality. | Critical records, rosters, and queues are cached with conflict handling and sync status. |
| **Hardware guidance** | Remote BP and temperature input becomes more reliable. | Verified external devices or guided manual measurement are documented; the app does not invent readings. |
| **Accessibility for non-touch use** | Patients who cannot physically operate the app still get care access. | Voice control, switch access, large targets, screen-reader labels, and caregiver mode are supported. |
| **AI and TTS hardening** | Public endpoints become safer. | Rate limiting, Firebase ID token verification, no secret logging, and input validation are applied. |
| **File and URL safety** | Attachments are safer to share. | MIME type, size, and extension validation plus short-lived signed URLs. |
| **App integrity checks** | Release builds detect risky environments where supported. | Play Integrity checks are added without blocking legitimate low-end devices. |
| **Firestore rules tests** | Ownership and role boundaries are verified automatically. | Rules tests cover patient writes, assigned provider reads, reply fields, revocation, and attachment paths. |
| **Instrumented tests** | Real UI flows are verified on devices. | Share validation, offline queue to sent state, voice playback, and notification deep links are covered. |
| **CI and release checks** | Every change gets the same verification. | Unit tests, lint, debug builds, functions lint, and rules tests run automatically. |
| **Privacy-safe monitoring** | Crashes and slow screens are found without exposing care data. | Breadcrumbs exclude names, IDs, addresses, and clinical text. |
| **Reliability engineering** | Failed work recovers cleanly. | Retry buttons, conflict handling, token refresh, network-aware uploads, and FCM token cleanup are added. |
| **Performance engineering** | Large lists and directories stay smooth. | Pagination, image compression, shared image loading, cache reuse, and lazy-list profiling are applied. |
| **Localization review** | Local languages are trustworthy. | English, Hindi, Meitei, and Maring strings are reviewed by native speakers; unsupported content falls back clearly. |
| **Deployment documentation** | Real services can be reproduced safely. | Exact Firebase, Storage, Functions, FCM, rules, indexes, admin bootstrap, and env steps are documented; secrets never enter Git. |

</details>

### Phase order

1. **Phase 0 — unblock:** Storage, token verification, honest sync states, push notifications.
2. **Phase 1 — communication v2:** Threads, attachments, receipts, deep links, referrals, appointments.
3. **Phase 2 — clinical workflow:** Full vitals graphs, follow-ups, availability, server-side search.
4. **Phase 3 — scale and quality:** Offline operations, live facility backend, stronger consent, CI, monitoring, full localization.

---

## 🔎 Review checklist

- **Navigation:** Patient Home has no back button; the floating bar sits low, appears smoothly after splash, and returns at idle.
- **Data honesty:** Queued, synced, reviewed, delivered, and paid are never mixed into one claim.
- **Map safety:** Unverified facilities stay address-only; no guessed coordinates and no localhost links.
- **Emergency:** SOS clearly offers SMS and 108 dialer fallback without promising dispatch or delivery.
- **Booking:** Real confirmation and QR tickets come only from the configured HTTPS service.
- **AI:** Answers are informational, require sign-in for live use, and fail closed when unavailable.
- **Accessibility:** Voice, read-aloud, large targets, and light/dark themes are visible in the prototype.

---

## ✅ Verification snapshot

- `git diff --check` passed.
- User and admin Kotlin compilation passed.
- User and admin unit-test suites passed.
- User and admin debug APK assembly passed.
<<<<<<< HEAD
- Health card QR payload round-trip unit tests added and passing.
- Regression tests cover native-map assets and library, no-localhost booking, payment/ticket bridge, floating bar placement and entrance, splash gating, safe MapLibre initialization, role navigation, status honesty, backend rules, facility parsing/filtering, speech policy, AI context allow-listing, and health card payload round-trip.
=======
- Regression tests cover native-map assets and library, no-localhost booking, payment/ticket bridge, floating bar placement and entrance, splash gating, safe MapLibre initialization, role navigation, status honesty, backend rules, facility parsing/filtering, speech policy, and AI context allow-listing.
>>>>>>> origin/main
- Previous builds were installed and smoke-tested on a USB device; the latest placement/splash/map-startup fixes require device reconnection to install.
- Public GitHub tree and all README asset links were checked; the repository contains only `README.md`, `LICENSE`, and `assets/`.

---

## ⚠️ Honest limits

- Raster tiles, OSRM routes, Nominatim lookup, and Wikimedia photos need internet.
- Offline cache request is not a guarantee of a fully cached map.
- Firebase deployment, Storage setup, FCM delivery, and external AI token verification depend on target project configuration.
- Real payment needs a configured HTTPS booking service, server-side secrets, webhook, and confirmed response.
- Booking prototype storage is in-memory and can lose tickets on restart.
- Facility data is a working directory, not a certified live register.
- AI answers can be wrong and are not a substitute for a clinician.
- SOS is SMS/dialer-based and does not dispatch help or confirm delivery.
- The app is not a certified medical device and has not been clinically validated.

---

## 🧾 Document status

<<<<<<< HEAD
- **Last updated:** 7 December 2026.
=======
- **Last updated:** 29 November 2026.
>>>>>>> origin/main
- **Scope:** GitHub showcase README, license, and logo only.
- **Source code:** private during the hackathon for security; planned to be open sourced after the hackathon.

---

## 📄 License

MIT — see [LICENSE](LICENSE).

<div align="center">

**Built with care for Manipur — careful with data, honest about limits, and useful when the network is not.**

</div>

---

## 🔒 Source code availability

The project source code is intentionally kept private during the hackathon for security reasons. Only this README, the visual assets, and the license are published here. The full source will be made open source after the hackathon is finished.
