const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chat_sessions").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("s1").set({
      title: "Right to Equality",
      languageCode: "en",
      lastMessagePreview: "Article 14",
      messageCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("feedback").get());
});

test("Owner can create, update, list, and delete chat sessions and messages with strict schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Create session (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_1").set({
      title: "Fundamental Rights Query",
      languageCode: "en",
      lastMessagePreview: "What is Article 21?",
      messageCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Add message inside existing session
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("chat_sessions")
      .doc("sess_1")
      .collection("messages")
      .doc("msg_1")
      .set({
        role: "user",
        text: "What is Article 21 of the Constitution of India?",
        languageCode: "en",
        citations: ["Constitution of India - Article 21"],
        createdAt: created,
      })
  );

  // Partial update on session
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_1").update({
      lastMessagePreview: "Protection of life and personal liberty",
      messageCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / @DocumentId id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_2").set({
      id: "sess_2",
      title: "Invalid",
      languageCode: "en",
      lastMessagePreview: "",
      messageCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_3").set({
      title: "Future Time",
      languageCode: "hi",
      lastMessagePreview: "",
      messageCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // List sessions & messages
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_1").collection("messages").get()
  );
});

test("Cross-user access is strictly denied", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).collection("chat_sessions").doc("bob_s1").set({
      title: "Bob Session",
      languageCode: "gu",
      lastMessagePreview: "Sample",
      messageCount: 1,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("chat_sessions").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("chat_sessions").doc("bob_s1").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("chat_sessions").doc("bob_s1").update({ title: "Hijack" })
  );
});

test("Bookmarks and Feedback Reports validate schema and allow owner CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      documentId: "const_art_21",
      title: "Article 21 - Protection of Life and Personal Liberty",
      category: "CONSTITUTION",
      jurisdiction: "Union of India",
      createdAt: now,
    })
  );

  // Feedback without optional relatedDocId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("feedback").doc("fb_1").set({
      category: "SUGGESTION",
      subject: "Add more Gujarat High Court sample orders",
      details: "Would love additional sample metadata entries.",
      languageCode: "gu",
      status: "SUBMITTED",
      createdAt: now,
    })
  );

  // Feedback with optional relatedDocId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("feedback").doc("fb_2").set({
      category: "CITATION",
      subject: "Citation check",
      details: "Verify section label.",
      relatedDocId: "bns_2023_sample",
      languageCode: "hi",
      status: "SUBMITTED",
      createdAt: now,
    })
  );

  // Reject invalid feedback status
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("feedback").doc("fb_3").set({
      category: "BUG",
      subject: "Spoof status",
      details: "Trying invalid status",
      languageCode: "en",
      status: "RESOLVED",
      createdAt: now,
    })
  );
});
