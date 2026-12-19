const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_clerk_123";
const BOB_UID = "bob_clerk_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    badgeName: "Marco",
    language: "IT",
    skinToneIndex: 1,
    hairStyleIndex: 2,
    hairColorIndex: 0,
    accessoryIndex: 1,
    uniformColorIndex: 0,
    electronicsName: "MegaByte Store",
    electronicsTheme: 0,
    clothingName: "Moda Caos",
    clothingTheme: 1,
    restaurantName: "Bistrot Stress",
    restaurantTheme: 0,
    accessoriesName: "Chic & Luccichii",
    accessoriesTheme: 2,
    supermarketName: "IperSclero",
    supermarketTheme: 0,
    pharmacyName: "Farmacia Pazienza",
    pharmacyTheme: 1,
    tobacconistName: "Tabacchi & Corsa",
    tobacconistTheme: 0,
    cafeName: "Bar Schiuma",
    cafeTheme: 2,
    unlockedQuoteIds: ["elec_01"],
    wishlistedPerks: [],
    totalEjected: 0,
    gamesPlayed: 0,
    soundEnabled: true,
    hapticsEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLeaderboardPayload(uid, ts) {
  return {
    userId: uid,
    visibility: "public",
    badgeName: "Marco",
    skinToneIndex: 1,
    hairStyleIndex: 2,
    hairColorIndex: 0,
    accessoryIndex: 1,
    uniformColorIndex: 0,
    favoriteShop: "SUPERMARKET",
    favoriteShopName: "IperSclero",
    bestElectronics: 1200,
    bestClothing: 800,
    bestRestaurant: 0,
    bestAccessories: 500,
    bestSupermarket: 950,
    bestPharmacy: 400,
    bestTobacconist: 0,
    bestCafe: 350,
    totalScore: 4200,
    totalEjected: 14,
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

test("Unauthenticated users are denied all access to users and leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("leaderboard").where("visibility", "==", "public").get()
  );
  await assertFails(
    unauthDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID, ts))
  );
});

test("Owner can create and update 8-shop profile, language, and supporter wishlist; cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Switch language to EN & customize pharmacy
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "EN",
      pharmacyName: "Zen Pharmacy",
      pharmacyTheme: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Toggle supporter perk wishlist
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      wishlistedPerks: ["coffee_pass"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid language fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "FR",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Cross-user read & write fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      badgeName: "Hacked",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Leaderboard validates 8-shop sum, public visibility query, and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID, created))
  );

  // Tampered totalScore fails
  await assertFails(
    bobDb.collection("leaderboard").doc(BOB_UID).set({
      ...validLeaderboardPayload(BOB_UID, created),
      totalScore: 99999,
    })
  );

  // Valid update for Tobacconist best succeeds
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      favoriteShop: "TOBACCONIST",
      favoriteShopName: "Tabacchi & Corsa",
      bestTobacconist: 1100,
      totalScore: 5300,
      totalEjected: 20,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered public query succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("leaderboard").where("visibility", "==", "public").limit(100).get()
  );
  await assertFails(bobDb.collection("leaderboard").get());
});
