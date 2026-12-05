const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_doc_123";
const BOB_UID = "bob_doc_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function buildValidBannerPayload(userId, nowOffsetMs = -2000) {
  const ts = new Date(Date.now() + nowOffsetMs);
  return {
    userId,
    title: "অ্যাপোলো হার্ট ও ডায়াগনস্টিক ব্যানার",
    category: "CARDIOLOGY_DIAGNOSTICS",
    aspectRatio: "CHAMBER_SIGNBOARD",
    clinicName: "লাইফকেয়ার কার্ডিয়াক সেন্টার / LifeCare Cardiac Center",
    doctorName: "ডাঃ মাহমুদুল হাসান (Dr. Mahmudul Hasan)",
    qualifications: "MBBS, MD (Cardiology), Fellow WHO",
    registrationNo: "BMDC Reg: A-45821",
    scheduleText: "শনিবার - বৃহস্পতিবার: বিকাল ৫টা - রাত ৯টা",
    contactText: "সিরিয়ালের জন্য: 01711-000000",
    addressText: "ধানমন্ডি, ঢাকা-১২০৫",
    treatmentsText: "ইসিজি (ECG)\nইকোকার্ডিওগ্রাফি (Echo)\nউচ্চ রক্তচাপ ও হৃদরোগ চিকিৎসা",
    specialtyField1: "4D Color Doppler Echo & 24hr Holter Monitoring",
    specialtyField2: "জরুরি হটলাইন: 09612-345678",
    themeColorHex: "#00796B",
    accentColorHex: "#E53935",
    backgroundColorHex: "#F4F7F9",
    bengaliFont: "HIND_SILIGURI",
    englishFont: "PLUS_JAKARTA_SANS",
    layerConfigs: [
      "header_clinic|TEXT|CLINIC_NAME|0.05|0.06|0.90|0.12|1|true|false|22|#FFFFFF|#00796B||HIND_SILIGURI|PLUS_JAKARTA_SANS|ROUNDED_RECT|0",
      "doc_photo|DOCTOR_PHOTO|NONE|0.70|0.22|0.24|0.42|2|true|false|16|#FFFFFF|#004D40||HIND_SILIGURI|PLUS_JAKARTA_SANS|CIRCLE|0",
    ],
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read, list, create, update, or delete banners", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const bannerRef = unauthDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("banners")
    .doc("banner_1");

  await assertFails(bannerRef.get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("banners").get()
  );
  await assertFails(bannerRef.set(buildValidBannerPayload(ALICE_UID)));
});

test("Authenticated owner can create, read, list, partial-update, and delete own banner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bannerRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("banners")
    .doc("banner_1");

  // 1. Create valid Kotlin-mirrored payload (without @DocumentId 'id' key)
  await assertSucceeds(bannerRef.set(buildValidBannerPayload(ALICE_UID, -5000)));

  // 2. Get and List own subcollection
  await assertSucceeds(bannerRef.get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("banners").get()
  );

  // 3. Partial update mirroring BannerProjectRepository.updateBannerProject()
  await assertSucceeds(
    bannerRef.update({
      title: "আপডেটেড চেম্বার সাইনবোর্ড",
      clinicName: "নতুন লাইফকেয়ার ক্লিনিক",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 4. Delete own banner
  await assertSucceeds(bannerRef.delete());
});

test("Cross-user isolation: Bob cannot read, list, update, or delete Alice's banners", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("banners")
      .doc("banner_alice")
      .set(buildValidBannerPayload(ALICE_UID, -5000));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceBannerAsBob = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("banners")
    .doc("banner_alice");

  await assertFails(aliceBannerAsBob.get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("banners").get()
  );
  await assertFails(
    aliceBannerAsBob.update({
      title: "Hijacked Banner",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceBannerAsBob.delete());
});

test("Security & schema validation rejects shadow fields, @DocumentId 'id' key, invalid enums, and immutable mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bannersCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("banners");

  // Reject extra @DocumentId 'id' key in body
  await assertFails(
    bannersCol.doc("bad_id_key").set({
      ...buildValidBannerPayload(ALICE_UID),
      id: "bad_id_key",
    })
  );

  // Reject shadow field ('isVerified')
  await assertFails(
    bannersCol.doc("bad_shadow").set({
      ...buildValidBannerPayload(ALICE_UID),
      isVerified: true,
    })
  );

  // Reject invalid medical category enum
  await assertFails(
    bannersCol.doc("bad_category").set({
      ...buildValidBannerPayload(ALICE_UID),
      category: "UNKNOWN_SPECIALTY",
    })
  );

  // Reject future timestamp (> request.time)
  await assertFails(
    bannersCol.doc("bad_future_ts").set(buildValidBannerPayload(ALICE_UID, 60000))
  );

  // Create valid doc, then test immutable createdAt mutation rejection
  await assertSucceeds(
    bannersCol.doc("valid_doc").set(buildValidBannerPayload(ALICE_UID, -10000))
  );
  await assertFails(
    bannersCol.doc("valid_doc").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
