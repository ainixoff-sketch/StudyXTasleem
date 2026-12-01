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

test("Unauthenticated user cannot read or write any user subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set({
      userId: ALICE_UID,
      title: "Study",
      subject: "Math",
      priority: "HIGH",
      completed: false,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Authenticated user can create, list, update, and delete own study notes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      className: "Class 12",
      subject: "Physics",
      title: "Electrostatics Laws",
      content: "Gauss law relates electric flux to enclosed charge.",
      pinned: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      title: "Electrostatics & Gauss Law",
      pinned: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject ghost `id` field from @DocumentId misuse
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set({
      id: "note_2",
      userId: ALICE_UID,
      className: "Class 10",
      subject: "Math",
      title: "Bad ID",
      content: "Should fail",
      pinned: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete()
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's tasks, flashcards, and scores", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Revise Trigonometry",
      subject: "Math",
      priority: "HIGH",
      completed: false,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(ALICE_UID).collection("flashcards").doc("card_1").set({
      userId: ALICE_UID,
      subject: "Chemistry",
      front: "Avogadro number",
      back: "6.022 x 10^23",
      mastered: false,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(ALICE_UID).collection("game_scores").doc("game_2048").set({
      userId: ALICE_UID,
      gameKey: "game_2048",
      highScore: 4096,
      gamesPlayed: 5,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({ completed: true, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("flashcards").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("game_scores").doc("game_2048").get());
});

test("Tasks, flashcards, and game_scores enforce schema validation and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid task
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t_valid").set({
      userId: ALICE_UID,
      title: "Solve 20 Calculus problems",
      subject: "Mathematics",
      priority: "MEDIUM",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid priority enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t_bad").set({
      userId: ALICE_UID,
      title: "Bad priority",
      subject: "Math",
      priority: "URGENT",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid flashcard + partial mastery update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").set({
      userId: ALICE_UID,
      subject: "Physics",
      front: "Force equation",
      back: "F = m * a",
      mastered: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").update({
      mastered: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid game score + update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_scores").doc("math_blitz").set({
      userId: ALICE_UID,
      gameKey: "math_blitz",
      highScore: 240,
      gamesPlayed: 1,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_scores").doc("math_blitz").update({
      highScore: 360,
      gamesPlayed: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Negative score rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_scores").doc("math_blitz").update({
      highScore: -10,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t_future").set({
      userId: ALICE_UID,
      title: "Future task",
      subject: "Math",
      priority: "LOW",
      completed: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Class manager courses enforce ownership, schedule schema, day bounds, and immutability", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Unauthenticated access denied
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("classes").get());

  // Valid course creation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("classes").doc("class_1").set({
      userId: ALICE_UID,
      courseName: "Quantum Mechanics I",
      courseCode: "PHY-301",
      professorName: "Dr. Elena Vance",
      roomLocation: "Science Hall 402",
      daysOfWeek: ["Mon", "Wed", "Fri"],
      startTime: "09:00 AM",
      endTime: "10:15 AM",
      colorTag: "CYAN",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List & update own course
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("classes").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("classes").doc("class_1").update({
      roomLocation: "Physics Annex 210",
      professorName: "Prof. E. Vance",
      colorTag: "EMERALD",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("classes").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("classes").doc("class_1").update({
      roomLocation: "Hijacked Room",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("classes").doc("class_1").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Empty daysOfWeek or invalid day string rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("classes").doc("class_bad_days").set({
      userId: ALICE_UID,
      courseName: "Linear Algebra",
      courseCode: "MATH-202",
      professorName: "Dr. Rao",
      roomLocation: "Room 101",
      daysOfWeek: [],
      startTime: "11:00 AM",
      endTime: "12:00 PM",
      colorTag: "GOLD",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("classes").doc("class_bad_day_name").set({
      userId: ALICE_UID,
      courseName: "Linear Algebra",
      courseCode: "MATH-202",
      professorName: "Dr. Rao",
      roomLocation: "Room 101",
      daysOfWeek: ["Funday"],
      startTime: "11:00 AM",
      endTime: "12:00 PM",
      colorTag: "GOLD",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Ghost @DocumentId `id` field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("classes").doc("class_ghost").set({
      id: "class_ghost",
      userId: ALICE_UID,
      courseName: "Organic Chemistry",
      courseCode: "CHEM-205",
      professorName: "Dr. Lin",
      roomLocation: "Lab B2",
      daysOfWeek: ["Tue", "Thu"],
      startTime: "01:00 PM",
      endTime: "02:30 PM",
      colorTag: "VIOLET",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner can delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("classes").doc("class_1").delete()
  );
});

