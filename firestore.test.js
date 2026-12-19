const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_qm_001";
const BOB_UID = "bob_qm_002";
const ADMIN_UID = "admin_ttri_001";
const ADMIN_EMAIL = "nirwaniryansah@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("User profile: works without defaultLocation, owner-only access", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 5000);

  const profilePayload = {
    userId: ALICE_UID,
    fullName: "Alice Pratama",
    employeeNik: "TTRI-QM-001",
    division: "QM-GP",
    department: "Quality Management",
    company: "PT. TTRI",
    position: "Inspektor Slab Baja",
    notificationsEnabled: true,
    createdAt: past,
    updatedAt: past,
  };

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(profilePayload));

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(profilePayload));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      position: "Supervisor QM-GP",
      notificationsEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(aliceDb.collection("users").get());
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Hazard reports: new slab zone Q1 GRINDING TRANSFER, isolation, terminal lock", async () => {
  const past = new Date(Date.now() - 5000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const validHazard = {
    userId: ALICE_UID,
    participantUids: [ALICE_UID],
    reporterName: "Alice Pratama",
    reporterNik: "TTRI-QM-001",
    division: "QM-GP",
    department: "Quality Management",
    locationZone: "Q1 GRINDING TRANSFER",
    specificSpot: "Jalur Crane Slab #3",
    hazardCategory: "MEKANIK_LISTRIK",
    title: "Kabel Gantry Terkelupas",
    description: "Pelindung kabel pada jalur transfer slab baja mulai terbuka.",
    likelihoodScore: 4,
    severityScore: 4,
    riskScore: 16,
    riskLevel: "KRITIS",
    controlMeasure: "Matikan daya sementara dan laporkan ke maintenance.",
    status: "TERBUKA",
    hasPhotoEvidence: true,
    createdAt: past,
    updatedAt: past,
  };

  await assertSucceeds(aliceDb.collection("hazard_reports").doc("hz_001").set(validHazard));
  await assertSucceeds(
    aliceDb.collection("hazard_reports").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("hazard_reports").doc("hz_001").get());

  await assertSucceeds(
    aliceDb.collection("hazard_reports").doc("hz_001").update({
      status: "SELESAI",
      controlMeasure: "Kabel diganti & diuji aman.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Regular user cannot reopen SELESAI record
  await assertFails(
    aliceDb.collection("hazard_reports").doc("hz_001").update({
      status: "TERBUKA",
      controlMeasure: "Reopen",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("K3 documents: all employees can read, ONLY verified Admin can create/update/delete", async () => {
  const past = new Date(Date.now() - 5000);
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@ttri.co.id",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const validDoc = {
    docNumber: "SOP-K3-QMGP-001",
    title: "SOP Keselamatan Pemeriksaan Slab Baja",
    category: "SOP",
    version: "Rev. 1.0",
    summary: "Prosedur keselamatan wajib untuk area inspeksi slab baja KM2, G6-G9, dan K5-6.",
    content: "1. Gunakan helm, sepatu safety, sarung tangan kulit, dan rompi high-vis.\n2. Jaga jarak aman minimal 3 meter dari jalur gantry crane.",
    effectiveDate: "2026-12-19",
    referenceUrl: "https://example.com/sop-k3-slab.pdf",
    updatedByUid: ADMIN_UID,
    updatedByName: "Admin K3 QM-GP",
    createdAt: past,
    updatedAt: past,
  };

  // Unauthenticated denied
  await assertFails(unauthDb.collection("k3_documents").get());

  // Regular employee cannot create
  await assertFails(
    aliceDb.collection("k3_documents").doc("doc_001").set({
      ...validDoc,
      updatedByUid: ALICE_UID,
    })
  );

  // Unverified spoof admin cannot create
  await assertFails(
    spoofAdminDb.collection("k3_documents").doc("doc_001").set({
      ...validDoc,
      updatedByUid: "spoof_uid",
    })
  );

  // Verified Admin can create
  await assertSucceeds(adminDb.collection("k3_documents").doc("doc_001").set(validDoc));

  // Regular employee can get and list
  await assertSucceeds(aliceDb.collection("k3_documents").doc("doc_001").get());
  await assertSucceeds(aliceDb.collection("k3_documents").get());

  // Regular employee cannot update or delete
  await assertFails(
    aliceDb.collection("k3_documents").doc("doc_001").update({
      title: "Hijack SOP",
      updatedByUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("k3_documents").doc("doc_001").delete());

  // Verified Admin can update and delete
  await assertSucceeds(
    adminDb.collection("k3_documents").doc("doc_001").update({
      version: "Rev. 1.1",
      updatedByUid: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(adminDb.collection("k3_documents").doc("doc_001").delete());
});
