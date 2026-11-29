<div align="center">

<img src="assets/logo.png" alt="HealthPulse Manipur logo" width="170" />

# HealthPulse Manipur

**One app. Four roles. Honest healthcare workflows for Manipur.**

`Kotlin` · `Jetpack Compose` · `Material 3` · `MapLibre Native` · `Firebase`

<br />

<img src="assets/app_icon.png" alt="App icon" width="76" />
<img src="assets/icon_home.png" alt="Home" width="76" />
<img src="assets/icon_medicine.png" alt="Medicines" width="76" />
<img src="assets/icon_care_team.png" alt="Care team" width="76" />
<img src="assets/icon_updates.png" alt="Updates" width="76" />

<sub>Brand mark, app icon, and bottom-navigation artwork.</sub>

</div>

---

> **Clear note for viewers:** This is a high-quality Android prototype, not a certified medical device. It never claims a confirmed appointment, real payment success, ambulance dispatch, delivery receipt, legal consent, or certified hospital data unless a real service has actually confirmed it.

---

## ⚡ At a glance

| Item | Detail |
|---|---|
| **Product** | Offline-aware healthcare companion for patients, doctors, ASHA workers, and administrators. |
| **Platform** | Native Android, Kotlin, Jetpack Compose, Material 3, Navigation 3. |
| **App variants** | **User** `com.example.hackathon` and **Admin** `com.example.hackathon.admin`. |
| **Core strength** | Structured daily check-ins → shared cases → provider review → honest reply status. |
| **Map** | Native Kotlin + MapLibre Android map of Manipur with 16 district boundaries and 127 facility records. |
| **Booking** | Service-driven appointment URL, payment WebView, service-issued QR ticket, and labelled demo ticket. |
| **Language** | English, Hindi, Manipuri/Meitei; map labels also support English/Meiteilon. Maring is future support. |
| **Design** | Calm clinical palette, dark mode, large readable text, audio help, low-literacy friendly flow. |
| **Safety** | No fake KPIs, no fake delivery counts, no guessed pins, no localhost links, no payment secrets in APK. |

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

---

<div align="center">
  <img src="assets/feature_daily_checkin.gif" alt="Daily check-in" width="72" />
  <img src="assets/feature_location.gif" alt="Nearby care" width="72" />
  <img src="assets/feature_clinical.gif" alt="Clinical overview" width="72" />
  <img src="assets/feature_sos.gif" alt="Emergency SOS" width="72" />
  <img src="assets/action_call.gif" alt="Call action" width="72" />
  <img src="assets/action_share.gif" alt="Share action" width="72" />
  <br />
  <sub>Bundled feature artwork used across the patient and map flows.</sub>
</div>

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

### 3. ASHA worker

- **Docked navigation:** Patients · Overdue · Alerts · Log Visit · Area Stats.
- Reviews assigned patients and patient-shared updates.
- Replies with text or voice.
- Works with village assignments and district information.
- Publishes community notices with local daily limit and honest sync wording.
- Receives village SOS alerts when Firebase messaging is deployed/configured.
- Shows real receipt counts only when available; otherwise says receipts are unavailable.
- Home-visit logging is clearly labelled **draft only** and not saved/sent.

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
- `assets/` — logo, app icon, and feature icons/GIFs.
- `LICENSE` — MIT license.

Only the showcase material is kept here. The project source code is not included in this public release.

---

## 🔜 Planned later

- Broader voice-first assistant beyond voice-note-only check-in.
- Wider audio-to-text guidance and more supported voice-guide languages.
- Offline SOS beyond SMS/dialer, plus doctor availability and NGO responder roles.
- Full multi-vitals graphing beyond the current BP trend card.
- Legal/DPDP-approved consent with versioning, revocation, and audited storage.
- Real appointment slots, ownership, lifecycle, and durable user-scoped ticket history.
- Clearly governed AI-ranked hospital suggestions using health context and location.
- Real feedback recipient and mail backend for profile reviews.
- Server-side push notifications and deep links for patient/doctor/ASHA updates.
- True read/delivery receipts for shared cases and village notices.
- Stronger full-offline operation for poor-infrastructure field use.
- Hardware guidance or verified external devices for temperature/BP measurement.
- Accessibility modes for patients who cannot physically use the app.
- Map roadmap: open-now status, nearest list, shareable view URL, print/export, heatmap, compare, blood/pharmacy finder, route alternatives, live facility backend, and synced saved places.

---

## ✅ Verification snapshot

- `git diff --check` passed.
- User and admin Kotlin compilation passed.
- User and admin unit-test suites passed.
- User and admin debug APK assembly passed.
- Regression tests cover native-map assets and library, no-localhost booking, payment/ticket bridge, floating bar placement and entrance, splash gating, safe MapLibre initialization, role navigation, status honesty, backend rules, facility parsing/filtering, speech policy, and AI context allow-listing.
- Previous builds were installed and smoke-tested on a USB device; the latest placement/splash/map-startup fixes require device reconnection to install.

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

## 📄 License

MIT — see [LICENSE](LICENSE).

<div align="center">

**Built with care for Manipur — careful with data, honest about limits, and useful when the network is not.**

</div>

---

## 🔒 Source code availability

The project source code is intentionally kept private during the hackathon for security reasons. Only this README, the visual assets, and the license are published here. The full source will be made open source after the hackathon is finished.
