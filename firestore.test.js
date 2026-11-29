const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_nutri_123";
const BOB_UID = "bob_nutri_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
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

// --- 1. UNAUTHENTICATED ACCESS DENIAL ---
test("Unauthenticated users cannot read or write any NutriAI collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = pastTime();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      language: "en",
      foodPreference: "VEGETARIAN",
      foodAllergies: ["Peanuts"],
      dietaryRestrictions: [],
      cuisinePreference: "PAN_INDIAN",
      dailyWaterGoalMl: 2500,
      onboardingCompleted: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("mealPlans").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("waterLogs").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chatMessages").get());
});

// --- 2. USER PROFILE CRUD, IMMUTABILITY & SHADOW UPDATE ---
test("UserProfile: owner can create and partially update; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Aarav Sharma",
      language: "en",
      foodPreference: "VEGETARIAN",
      foodAllergies: ["Peanuts", "Dairy"],
      dietaryRestrictions: ["High Protein"],
      cuisinePreference: "NORTH_INDIAN",
      dailyWaterGoalMl: 2500,
      onboardingCompleted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner read succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Owner partial update (language switch to Hindi + allergy update) succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "hi",
      foodAllergies: ["Peanuts"],
      dailyWaterGoalMl: 3000,
      updatedAt: pastTime(1000),
    })
  );

  // Reject ghost field (Shadow Update Test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastTime(500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      name: "Future User",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ name: "Hijacked", updatedAt: pastTime(500) }));
  await assertFails(bobDb.collection("users").get());
});

// --- 3. MEAL PLANS & WEEKLY CHARTS ---
test("MealPlans and WeeklyCharts: valid Kotlin payloads & list queries succeed; invalid/cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mealPlans").doc("plan_1").set({
      userId: ALICE_UID,
      title: "Balanced Veg North Indian Day",
      goalFocus: "Balanced Energy",
      language: "en",
      breakfast: "Moong dal chilla with mint chutney",
      lunch: "2 whole-wheat rotis, yellow dal tadka, palak sabzi, cucumber salad",
      snacks: "Roasted makhana and seasonal fruit",
      dinner: "Vegetable khichdi with curd",
      nutritionNote: "Rich in plant protein, fiber, and complex carbs.",
      excludedAllergens: ["Peanuts"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject payload containing @DocumentId 'id'
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("mealPlans").doc("plan_2").set({
      id: "plan_2",
      userId: ALICE_UID,
      title: "Bad Plan",
      goalFocus: "Energy",
      language: "en",
      breakfast: "Idli",
      lunch: "Dal rice",
      snacks: "Fruit",
      dinner: "Roti sabzi",
      nutritionNote: "Good",
      excludedAllergens: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner list succeeds; cross-user list fails
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("mealPlans").orderBy("createdAt", "desc").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("mealPlans").get());

  // Weekly chart create & list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weeklyCharts").doc("week_1").set({
      userId: ALICE_UID,
      title: "7-Day Wholesome Indian Chart",
      language: "hi",
      cuisineStyle: "PAN_INDIAN",
      days: [
        { day: "Monday", breakfast: "Poha", lunch: "Dal Roti", snacks: "Chana", dinner: "Khichdi", tip: "Stay hydrated" },
      ],
      wellnessNote: "Balanced weekly variety with whole grains and lentils.",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("weeklyCharts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("weeklyCharts").get());
});

// --- 4. WATER LOGS, FOOD SCANS, RECIPES, CHAT MESSAGES ---
test("WaterLogs, FoodScans, SavedRecipes, ChatMessages enforce ownership and schema bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(8000);

  // Water log create + partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("waterLogs").doc("2026-11-28").set({
      userId: ALICE_UID,
      dateKey: "2026-11-28",
      totalMl: 500,
      goalMl: 2500,
      glassesCount: 2,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("waterLogs").doc("2026-11-28").update({
      totalMl: 750,
      glassesCount: 3,
      updatedAt: pastTime(1000),
    })
  );
  // Water log out-of-range rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("waterLogs").doc("2026-11-28").update({
      totalMl: 99999,
      updatedAt: pastTime(500),
    })
  );

  // Food scan create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("foodScans").doc("scan_1").set({
      userId: ALICE_UID,
      dishName: "Palak Paneer with Roti",
      visibleIngredients: ["Spinach", "Paneer", "Whole wheat roti"],
      allergyAlerts: ["Dairy (Paneer)"],
      nutritionInsights: "Good source of calcium, iron, and protein.",
      healthyPairingTip: "Add lemon juice to support iron absorption.",
      language: "en",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("foodScans").get());

  // Saved recipe create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("recipes").doc("recipe_1").set({
      userId: ALICE_UID,
      title: "Moong Dal Chilla",
      cuisine: "North Indian",
      mealType: "Breakfast",
      prepMinutes: 20,
      ingredients: ["1 cup soaked moong dal", "Ginger", "Coriander"],
      steps: ["Blend dal smoothly", "Cook on lightly greased tawa"],
      nutritionHighlight: "Plant protein and dietary fiber.",
      language: "en",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("recipes").get());

  // Chat message create & delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_1").set({
      userId: ALICE_UID,
      role: "user",
      content: "What is a healthy Indian vegetarian breakfast?",
      language: "en",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_bad").set({
      userId: ALICE_UID,
      role: "system_admin",
      content: "Invalid role",
      language: "en",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").orderBy("createdAt", "asc").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_1").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chatMessages").get());
});
