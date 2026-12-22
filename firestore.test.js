const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_dreamer";
const BOB = "bob_reader";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowMinus(ms = 2000) {
  return new Date(Date.now() - ms);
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function validStoryPayload(uid) {
  const ts = nowMinus(5000);
  return {
    userId: uid,
    title: "Lanterns of Dusk",
    author: "A. Nightvale",
    synopsis: "A rooftop wanderer charts floating sky lanterns across a sleeping citadel.",
    genre: "Fantasy",
    coverKey: "hero_lantern_city",
    atmosphere: "EMBERS",
    bookmarked: true,
    liked: false,
    currentChapter: 2,
    totalChapters: 12,
    customStory: false,
    readerNote: "Love the golden twilight palette.",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCharacterPayload(uid) {
  const ts = nowMinus(5000);
  return {
    userId: uid,
    name: "Jenna",
    title: "Starlight Weaver",
    realm: "Neon Nights",
    age: 24,
    birthday: "Oct 18",
    portraitKey: "portrait_jenna",
    hairColorHex: "#9013FE",
    accentColorHex: "#5CE1E6",
    hairStyles: ["Bangs", "Layered"],
    flaws: ["Arrogant", "Perfectionist"],
    habits: ["Late-night stargazing"],
    jewelry: ["Silver Ring"],
    competence: 86,
    drive: 78,
    passion: 94,
    agreeableness: 48,
    mystery: 82,
    backstory: "She discovered constellations hidden inside the city skyline.",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPanelPayload(uid) {
  const ts = nowMinus(5000);
  return {
    userId: uid,
    storyId: "story_lanterns",
    orderIndex: 0,
    layoutType: "FULL",
    backdropKey: "hero_lantern_city",
    atmosphere: "FIREFLIES",
    bubbleShape: "SPEECH",
    bubbleAnchor: "TOP_LEFT",
    dialogue: "Do the lanterns remember who lit them?",
    speakerName: "Jenna",
    moodColorHex: "#9B72FF",
    caption: "Rooftop prelude above the drifting lights",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPrefsPayload(uid) {
  return {
    userId: uid,
    soundscape: "STARLIGHT",
    defaultAtmosphere: "AURORA",
    readerTextScale: 100,
    autoScrollSpeed: 30,
    updatedAt: nowMinus(1000),
  };
}

test("Unauthenticated users cannot read or write any Dreamtale collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE).collection("stories").get());
  await assertFails(db.collection("users").doc(ALICE).collection("characters").doc("c1").set(validCharacterPayload(ALICE)));
  await assertFails(db.collection("users").doc(ALICE).collection("panels").doc("p1").set(validPanelPayload(ALICE)));
  await assertFails(db.collection("users").doc(ALICE).collection("preferences").doc("settings").get());
});

test("Owner can list, create, update, and delete stories while cross-user is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const storyRef = aliceDb.collection("users").doc(ALICE).collection("stories").doc("story_lanterns");

  // Empty collection list works without undefined property error
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).collection("stories").get());
  await assertFails(bobDb.collection("users").doc(ALICE).collection("stories").get());

  // Valid create
  await assertSucceeds(storyRef.set(validStoryPayload(ALICE)));

  // Reject ghost field / @DocumentId id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("stories").doc("story_bad").set({
      ...validStoryPayload(ALICE),
      id: "story_bad",
    })
  );

  // Valid partial update preserving createdAt
  await assertSucceeds(
    storyRef.update({
      currentChapter: 3,
      readerNote: "Chapter 3 twist!",
      updatedAt: nowMinus(500),
    })
  );

  // Reject mutating createdAt or customStory
  await assertFails(storyRef.update({ createdAt: nowMinus(100), updatedAt: nowMinus(100) }));
  await assertFails(storyRef.update({ futureTime: true, updatedAt: nowMinus(100) }));

  // Reject future timestamp
  await assertFails(storyRef.update({ updatedAt: new Date(Date.now() + 60000) }));

  // Cross-user read/write/delete denied
  const bobStoryRef = bobDb.collection("users").doc(ALICE).collection("stories").doc("story_lanterns");
  await assertFails(bobStoryRef.get());
  await assertFails(bobStoryRef.update({ liked: true, updatedAt: nowMinus(500) }));
  await assertFails(bobStoryRef.delete());

  // Owner delete succeeds
  await assertSucceeds(storyRef.delete());
});

test("Owner can manage characters with bounded chips & hex validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const charRef = aliceDb.collection("users").doc(ALICE).collection("characters").doc("char_jenna");

  await assertSucceeds(charRef.set(validCharacterPayload(ALICE)));
  await assertSucceeds(charRef.update({ age: 25, passion: 99, updatedAt: nowMinus(500) }));

  // Reject invalid hex color and out-of-range slider
  await assertFails(charRef.update({ hairColorHex: "purple", updatedAt: nowMinus(500) }));
  await assertFails(charRef.update({ competence: 150, updatedAt: nowMinus(500) }));
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("characters").doc("char_too_many").set({
      ...validCharacterPayload(ALICE),
      flaws: ["1", "2", "3", "4", "5", "6", "7", "8", "9"],
    })
  );
});

test("Owner can manage panels and reader preferences; invalid enums denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const panelRef = aliceDb.collection("users").doc(ALICE).collection("panels").doc("panel_1");
  const prefRef = aliceDb.collection("users").doc(ALICE).collection("preferences").doc("settings");

  await assertSucceeds(panelRef.set(validPanelPayload(ALICE)));
  await assertSucceeds(panelRef.update({ dialogue: "They always remember.", bubbleShape: "THOUGHT", updatedAt: nowMinus(500) }));
  await assertFails(panelRef.update({ layoutType: "INVALID", updatedAt: nowMinus(500) }));

  await assertSucceeds(prefRef.set(validPrefsPayload(ALICE)));
  await assertSucceeds(prefRef.update({ soundscape: "MUSIC_BOX", readerTextScale: 115, updatedAt: nowMinus(500) }));
  await assertFails(prefRef.update({ soundscape: "TECHNO", updatedAt: nowMinus(500) }));
  await assertFails(aliceDb.collection("users").doc(ALICE).collection("preferences").doc("other").set(validPrefsPayload(ALICE)));
});
