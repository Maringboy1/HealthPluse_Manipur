import { initializeApp } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { FieldValue, getFirestore } from "firebase-admin/firestore";
import { onCall, HttpsError } from "firebase-functions/v2/https";
import { onDocumentUpdated } from "firebase-functions/v2/firestore";
import { defineSecret } from "firebase-functions/params";
import { getMessaging } from "firebase-admin/messaging";
import { randomUUID } from "node:crypto";
import { logger } from "firebase-functions";

initializeApp();

const db = getFirestore();
const GEMINI_API_KEY = defineSecret("GEMINI_API_KEY");
const REGION = "asia-south1";
const MODEL_CACHE_MS = 30 * 60 * 1000;
let cachedModel = null;
let cachedModelAt = 0;

async function findGeminiModel(apiKey) {
  if (cachedModel && Date.now() - cachedModelAt < MODEL_CACHE_MS) {
    return cachedModel;
  }

  const response = await fetch(
    `https://generativelanguage.googleapis.com/v1beta/models?key=${encodeURIComponent(apiKey)}`,
    { signal: AbortSignal.timeout(8000) }
  );
  if (!response.ok) {
    throw new Error(`Gemini model discovery failed with HTTP ${response.status}`);
  }

  const body = await response.json();
  const models = (body.models ?? []).filter((model) =>
    model.supportedGenerationMethods?.includes("generateContent")
  );
  
  const knownWorking = [
    "models/gemini-flash-lite-latest",
    "models/gemini-flash-latest",
    "models/gemini-3.1-flash-lite",
    "models/gemini-3.5-flash-lite",
    "models/gemini-3.8-flash"
  ];
  const model = models.find((m) => knownWorking.includes(m.name)) ||
    models.find((candidate) => !/2\.5/i.test(candidate.name) && /flash/i.test(candidate.name)) ||
    models[0];

  if (!model) {
    throw new Error("No Gemini Flash model with generateContent is available.");
  }

  cachedModel = model.name.replace(/^models\//, "");
  cachedModelAt = Date.now();
  return cachedModel;
}

function getGeminiApiKey() {
  return GEMINI_API_KEY.value();
}

export const checkAiConnection = onCall(
  { region: REGION, secrets: [GEMINI_API_KEY] },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Sign in to use the AI assistant.");
    }

    try {
      const model = await findGeminiModel(getGeminiApiKey());
      return { online: true, model };
    } catch (error) {
      logger.error("AI connection check failed", error);
      throw new HttpsError("unavailable", "The AI service is not configured or is temporarily unavailable.");
    }
  }
);

function normalizeVillageAssignment(value) {
  return typeof value === "string"
    ? value.normalize("NFKC").trim().replace(/[\p{P}\p{S}]+/gu, " ").replace(/\s+/g, " ").toLocaleLowerCase("en-IN")
    : "";
}

function patientAlertText(value, maxLength) {
  return typeof value === "string" ? value.trim().slice(0, maxLength) : "";
}

export const dispatchVillageSos = onCall(
  { region: REGION, timeoutSeconds: 30, maxInstances: 10 },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Sign in before sending an SOS alert.");
    }

    const patientSnapshot = await db.collection("patients").doc(request.auth.uid).get();
    if (!patientSnapshot.exists) {
      throw new HttpsError("permission-denied", "Only a registered patient can send a village SOS alert.");
    }

    const patient = patientSnapshot.data() ?? {};
    const district = typeof patient.district === "string" ? patient.district.trim() : "";
    const village = typeof patient.village === "string" ? patient.village.trim() : "";
    if (!district || !village) {
      throw new HttpsError("failed-precondition", "Add your district and village to your patient profile before using village alerts.");
    }

    const latitude = request.data?.latitude;
    const longitude = request.data?.longitude;
    const hasLatitude = typeof latitude === "number";
    const hasLongitude = typeof longitude === "number";
    if (hasLatitude !== hasLongitude ||
        (hasLatitude && (!Number.isFinite(latitude) || latitude < -90 || latitude > 90 ||
          !Number.isFinite(longitude) || longitude < -180 || longitude > 180))) {
      throw new HttpsError("invalid-argument", "The current location is invalid.");
    }
    const mapsUrl = hasLatitude
      ? `https://maps.google.com/?q=${latitude},${longitude}`
      : "";

    const ashaSnapshot = await db.collection("asha_directory")
      .where("district", "==", district)
      .get();
    const normalizedVillage = normalizeVillageAssignment(village);
    const villageMatches = ashaSnapshot.docs.filter((document) =>
      normalizeVillageAssignment(document.get("assignedVillage")) === normalizedVillage
    );
    const approvedAshaIds = (await Promise.all(villageMatches.map(async (document) => {
      const profile = await db.collection("asha_workers").doc(document.id).get();
      return profile.exists && profile.get("verificationStatus") === "APPROVED"
        ? document.id
        : null;
    }))).filter(Boolean);

    if (approvedAshaIds.length === 0) {
      return { status: "no_matching_asha", matchedAshaCount: 0, acceptedDeviceCount: 0 };
    }

    const alertId = randomUUID();
    const alertRecord = {
      alertId,
      patientName: patientAlertText(patient.name, 100),
      patientPhone: patientAlertText(patient.phone, 32),
      district,
      village,
      bloodGroup: patientAlertText(patient.bloodGroup, 20),
      allergies: patientAlertText(patient.allergies, 500),
      status: "OPEN",
      createdAt: FieldValue.serverTimestamp(),
      ...(hasLatitude ? { latitude, longitude, mapsUrl } : {})
    };

    for (let offset = 0; offset < approvedAshaIds.length; offset += 500) {
      const batch = db.batch();
      for (const ashaUid of approvedAshaIds.slice(offset, offset + 500)) {
        const alertRef = db.collection("asha_workers").doc(ashaUid)
          .collection("sos_alerts").doc(alertId);
        batch.create(alertRef, alertRecord);
      }
      await batch.commit();
    }

    let enabledDeviceCount = 0;
    let acceptedDeviceCount = 0;
    let sendFailed = false;
    const staleTokenRefs = [];

    for (const ashaUid of approvedAshaIds) {
      const tokenSnapshot = await db.collection("asha_devices").doc(ashaUid)
        .collection("tokens")
        .where("notificationsEnabled", "==", true)
        .get();
      const tokenRecords = tokenSnapshot.docs
        .map((document) => ({ ref: document.ref, token: document.get("token") }))
        .filter((record) => typeof record.token === "string" && record.token.length > 0);
      enabledDeviceCount += tokenRecords.length;

      for (let offset = 0; offset < tokenRecords.length; offset += 500) {
        const batch = tokenRecords.slice(offset, offset + 500);
        try {
          const result = await getMessaging().sendEachForMulticast({
            tokens: batch.map((record) => record.token),
            data: {
              type: "VILLAGE_SOS",
              alertId,
              ashaUid,
              district,
              village,
              mapsUrl
            },
            android: {
              priority: "high",
              ttl: 5 * 60 * 1000,
              collapseKey: alertId
            }
          });
          acceptedDeviceCount += result.successCount;
          result.responses.forEach((response, index) => {
            const code = response.error?.code;
            if (code === "messaging/registration-token-not-registered" ||
                code === "messaging/invalid-registration-token") {
              staleTokenRefs.push(batch[index].ref);
            }
          });
        } catch (error) {
          sendFailed = true;
          logger.error("Village SOS push batch failed", { code: error?.code ?? "unknown" });
        }
      }
    }

    if (staleTokenRefs.length > 0) {
      await Promise.all(staleTokenRefs.map((ref) => ref.delete().catch(() => undefined)));
    }

    const status = acceptedDeviceCount > 0
      ? "sent"
      : enabledDeviceCount === 0
        ? "no_enabled_device"
        : "delivery_failed";
    if (sendFailed && acceptedDeviceCount === 0) {
      logger.warn("No village SOS notification was accepted by FCM", {
        matchedAshaCount: approvedAshaIds.length,
        enabledDeviceCount
      });
    }
    return {
      status,
      matchedAshaCount: approvedAshaIds.length,
      enabledDeviceCount,
      acceptedDeviceCount
    };
  }
);

export const removeApprovedProviderAccess = onCall(
  { region: REGION, timeoutSeconds: 30 },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Sign in as an administrator.");
    }

    const adminUid = request.auth.uid;
    const adminDoc = await db.collection("admin_users").doc(adminUid).get();
    if (!adminDoc.exists || adminDoc.data()?.active !== true) {
      throw new HttpsError("permission-denied", "This account is not authorized to remove provider access.");
    }

    const uid = typeof request.data?.uid === "string" ? request.data.uid.trim() : "";
    const role = request.data?.role;
    const reason = typeof request.data?.reason === "string"
      ? request.data.reason.trim().slice(0, 300)
      : "";
    const collectionName = role === "DOCTOR"
      ? "doctors"
      : role === "ASHA_WORKER"
        ? "asha_workers"
        : "";
    const directoryName = role === "DOCTOR" ? "doctor_directory" : "asha_directory";

    if (!uid || !collectionName) {
      throw new HttpsError("invalid-argument", "Choose a valid approved provider.");
    }

    const profileRef = db.collection(collectionName).doc(uid);
    const directoryRef = db.collection(directoryName).doc(uid);
    const removedAt = Date.now();
    const adminName = adminDoc.data()?.name || request.auth.token.email || "Administrator";

    await db.runTransaction(async (transaction) => {
      const profileSnapshot = await transaction.get(profileRef);
      if (!profileSnapshot.exists) {
        throw new HttpsError("not-found", "The provider registration was not found.");
      }
      if (profileSnapshot.data()?.verificationStatus !== "APPROVED") {
        throw new HttpsError("failed-precondition", "Only approved providers can be removed.");
      }
      transaction.update(profileRef, {
        verificationStatus: "REMOVED",
        reviewedBy: adminName,
        reviewedAt: removedAt,
        removedBy: adminUid,
        removedAt,
        removalReason: reason
      });
      transaction.delete(directoryRef);
    });

    if (role === "ASHA_WORKER") {
      const tokens = await db.collection("asha_devices").doc(uid).collection("tokens").list();
      await Promise.all(tokens.docs.map((tokenDoc) => tokenDoc.ref.delete()));
    }

    try {
      await getAuth().deleteUser(uid);
    } catch (error) {
      if (error?.code !== "auth/user-not-found") {
        throw error;
      }
    }

    return { removed: true, uid };
  }
);

export const answerMedicalQuestion = onCall(
  { region: REGION, secrets: [GEMINI_API_KEY], timeoutSeconds: 30 },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Sign in to use the AI assistant.");
    }

    const question = typeof request.data?.question === "string"
      ? request.data.question.trim()
      : "";
    const systemInstruction = typeof request.data?.systemInstruction === "string"
      ? request.data.systemInstruction.trim()
      : "";
    const history = Array.isArray(request.data?.history) ? request.data.history : [];

    if (!question || question.length > 2000 || systemInstruction.length > 12000 || history.length > 8) {
      throw new HttpsError("invalid-argument", "The message or conversation context is invalid.");
    }

    try {
      const apiKey = getGeminiApiKey();
      const model = await findGeminiModel(apiKey);
      const contents = [];
      let expectedRole = "user";
      for (const item of history) {
        const role = item?.role === "user" ? "user" : item?.role === "model" ? "model" : null;
        const text = typeof item?.text === "string" ? item.text.trim().slice(0, 3000) : "";
        if (role && text && role === expectedRole) {
          contents.push({ role, parts: [{ text }] });
          expectedRole = role === "user" ? "model" : "user";
        }
      }
      if (contents.at(-1)?.role === "user") contents.pop();
      contents.push({ role: "user", parts: [{ text: question }] });

      const response = await fetch(
        `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(apiKey)}`,
        {
          method: "POST",
          headers: { "content-type": "application/json" },
          body: JSON.stringify({
            system_instruction: { parts: [{ text: systemInstruction }] },
            generationConfig: { temperature: 0.2, maxOutputTokens: 300 },
            contents
          }),
          signal: AbortSignal.timeout(25000)
        }
      );
      if (!response.ok) {
        logger.error("Gemini request failed", { status: response.status });
        throw new Error(`Gemini request failed with HTTP ${response.status}`);
      }

      const body = await response.json();
      const text = body.candidates?.[0]?.content?.parts
        ?.map((part) => typeof part.text === "string" ? part.text : "")
        .join("")
        .trim();
      if (!text) throw new Error("Gemini returned an empty answer.");
      return { text };
    } catch (error) {
      logger.error("AI answer generation failed", error);
      throw new HttpsError("unavailable", "The AI service is temporarily unavailable.");
    }
  }
);

async function queueApprovalEmail(event, collection, roleLabel, portalLabel) {
  const before = event.data?.before.data();
  const after = event.data?.after.data();
  if (
    !before ||
    !after ||
    before.verificationStatus === "APPROVED" ||
    after.verificationStatus !== "APPROVED"
  ) {
    return;
  }

  const email = typeof after.email === "string" ? after.email.trim() : "";
  const name = typeof after.name === "string" ? after.name.trim() : "";
  if (!email || !name) {
    logger.error("Approved registration has no usable email or name", {
      collection,
      uid: event.params.uid
    });
    await event.data.after.ref.update({
      approvalEmailStatus: "FAILED",
      approvalEmailUpdatedAt: FieldValue.serverTimestamp()
    });
    return;
  }

  const eventRef = db.collection("approval_email_events").doc(event.id);
  const mailRef = db.collection("mail").doc(event.id);
  await db.runTransaction(async (transaction) => {
    const existing = await transaction.get(eventRef);
    if (existing.exists) return;

    transaction.create(eventRef, {
      uid: event.params.uid,
      role: roleLabel,
      status: "QUEUED",
      createdAt: FieldValue.serverTimestamp()
    });
    transaction.create(mailRef, {
      to: email,
      message: {
        subject: "HealthPulse Manipur account approved",
        text: `Hello ${name},\n\nYour ${roleLabel} registration for HealthPulse Manipur has been approved. You can now sign in to the ${portalLabel} using your registered email address.\n\nThis is an automated notification. Please contact your District Health Authority if you need assistance.`
      }
    });
    transaction.update(event.data.after.ref, {
      approvalEmailStatus: "QUEUED",
      approvalEmailUpdatedAt: FieldValue.serverTimestamp()
    });
  });
}

export const queueDoctorApprovalEmail = onDocumentUpdated(
  { document: "doctors/{uid}", region: REGION },
  (event) => queueApprovalEmail(event, "doctors", "Doctor", "Doctor Portal")
);

export const queueAshaApprovalEmail = onDocumentUpdated(
  { document: "asha_workers/{uid}", region: REGION },
  (event) => queueApprovalEmail(event, "asha_workers", "ASHA worker", "ASHA Portal")
);
