# AI Usage and Safety Notes

This document describes AI features in the HealthPulse app and their limits. It does not claim regulatory compliance, clinical validation, deterministic correctness, or a measurable percentage of AI-generated source code.

## Runtime AI

- The patient AI chat is implemented in `app/src/main/kotlin/com/example/hackathon/data/ai/MedicalAiService.kt`.
- A local, deterministic `RedFlagRules` check runs before any network call. A detected red flag returns local emergency guidance and does **not** call the AI backend.
- For other questions, `answerMedicalQuestion` sends an HTTPS POST to the configured chat endpoint (`https://healthpulse-manipur.vercel.app/api/chat`) with the question, a limited conversation history, and a clinical context. The request includes `Authorization: Bearer <Firebase ID token>` from the signed-in user. If no usable token is available, the app fails closed: it does not send the request and shows a fixed "Live AI guidance is unavailable" message.
- There is **no offline AI generation**. Local red-flag rules and the fixed unavailable message are deterministic code, not locally generated answers. A live answer requires network access, a signed-in user, and a working backend.
- `checkConnection` performs an HTTP health check. It does not prove that the endpoint verifies tokens or that a model will produce an answer.
- `generateDoctorSummary` is deterministic Kotlin over recorded check-ins and rules; it is not a Gemini-generated diagnosis.
- The Firebase Functions source in `functions/index.js` defines callable AI functions that rely on Firebase Authentication. Those callables are a different integration from the direct HTTPS endpoint used by the Android client.

The Firebase Functions source is not proof of deployment. Cloud Functions require a billing-enabled plan, the Gemini secret, and a correctly configured Firebase project. See [README.md](README.md).

## Authentication boundary

The Android app attaching a Firebase ID token to an HTTP `Authorization` header is **not equivalent to backend verification**. A header is client-supplied data and can be forged. The service that receives `/api/chat` must verify the token with Firebase Admin (`verifyIdToken()`) or an equivalent trusted Firebase mechanism before trusting the request, including its signature, issuer/audience, expiry, and verified UID. Firebase callable functions enforce authentication automatically; the direct Vercel endpoint must do its own verification.

This repository does not contain the Vercel endpoint's source, so its token-verification behavior cannot be confirmed here. Configuring and auditing that backend check is an unresolved integration requirement.

## Explicit, non-identifying personalization

- The "Use non-identifying health context" switch in the AI chat is **off by default** and is stored only on the device through `ConsentPreferences`. Turning it on is an explicit user action.
- When on, the app builds a short context with `PersonalizedContextBuilder` from only three categories: blood group, broad condition labels, and broad allergy categories. The builder emits fixed allow-listed labels; it never receives a profile object and never reads free-text fields.
- **Excluded at all times:** name, phone, village, health card number, exact address, patient UID, and any exact identifier. Identifiers embedded in a source string are discarded with the unrecognized remainder rather than echoed back. The app has no stored broad condition labels, so none are invented.
- When off (or when the built string is blank), the optional context is not added to the prompt at all. The baseline anonymized context described below is still used for any live chat request.

## Baseline data sent to the AI service

Before a chat request is sent, the app builds a clinical context from selected health data and applies `PrivacySanitizer` to the user's question and conversation history. The baseline context is designed to include broad age band, gender, allergy category, symptoms, recorded duration, pain severity, and available vitals. The sanitizer attempts to replace identifiers it can recognize, including the current profile/family-member names, Indian mobile-number patterns, saved emergency-contact text, insurance/card identifiers, and the saved village and district.

This is **best-effort redaction, not guaranteed anonymization**. It may not recognize a different person's name, an unusual identifier, or identifying details typed in free text. Do not enter passwords, account credentials, or unnecessary identifying details. The request is sent over HTTPS to the configured endpoint and may be processed by Google Gemini under the project's configured service terms. Review the current service terms before enabling the cloud feature.

The AI system prompt and local safety rules ask for concise health education and emergency escalation. Prompt instructions and automated tests reduce some risks but cannot guarantee that every response is correct or safe. AI answers are informational, not certain, and not a substitute for examination or advice from a qualified health professional.

## Safety boundaries

- The app does not use generative AI to dispatch an ambulance or determine whether an emergency service has received an SOS.
- The emergency screen must not be treated as proof of delivery. Call 108 directly in an emergency.
- AI answers and local safety notices are informational only. They do not replace a clinician, and the app does not claim the AI is a doctor or that its answers are certain.
- `PrivacyAnonymizerTest`, `PersonalizedContextBuilderTest`, `MedicalAiBotIntegrationTest`, and `RedFlagAndAdaptiveFlowTest` check selected code paths and examples. The default JVM suite is hermetic: the live AI test runs only with `-Dhealthpulse.liveAiTest=true` or `HEALTHPULSE_RUN_LIVE_AI_TEST=true`, while the default clinical-engine test asserts that an unauthenticated client receives the fixed unavailable message instead of an invented answer. Passing tests is not clinical validation or a privacy certification.

## Development disclosure

AI tools have assisted parts of the software-development and documentation workflow. The repository does not provide a reliable per-file or percentage breakdown of that assistance. Project maintainers remain responsible for reviewing, testing, and validating the code and content before use.
