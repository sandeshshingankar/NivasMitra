const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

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

const past = (ms = 5000) => new Date(Date.now() - ms);
const future = (ms = 60000) => new Date(Date.now() + ms);

test("Unauthenticated users cannot read or write any NivasMitra collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("visitors").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauthorized",
      societyId: "demo-heights",
      activeRole: "resident",
      flatNo: "Unit-101",
      createdAt: past(),
      updatedAt: past(),
    })
  );
});

test("UserProfile: owner create, partial update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = past(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alex Sample",
      societyId: "demo-heights",
      activeRole: "resident",
      flatNo: "Unit-101",
      seeded: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed keys only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeRole: "admin",
      updatedAt: past(1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isSuperAdmin: true,
      updatedAt: past(500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: past(500),
      updatedAt: past(500),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      flatNo: "Unit-999",
      updatedAt: past(500),
    })
  );

  // Reject invalid future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      societyId: "demo-heights",
      activeRole: "resident",
      flatNo: "Unit-102",
      createdAt: future(),
      updatedAt: future(),
    })
  );
});

test("Visitors: owner CRUD, status update, @DocumentId rejection, and list isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = past(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("visitors").doc("vis_001").set({
      name: "Guest Alpha",
      flatNo: "Unit-101",
      vehicleNo: "DEMO-0001",
      purpose: "Parcel Delivery",
      category: "Delivery",
      phone: "000-000-0201",
      status: "PENDING",
      timeIn: "02:15 PM",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("visitors").doc("vis_001").update({
      status: "APPROVED",
      updatedAt: past(1000),
    })
  );

  // List succeeds for owner even when empty or populated
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("visitors").get()
  );

  // List fails for another user
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("visitors").get()
  );

  // Reject @DocumentId `id` key inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("visitors").doc("vis_002").set({
      id: "vis_002",
      name: "Bad Payload",
      flatNo: "Unit-101",
      purpose: "Guest",
      status: "IN",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid status enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("visitors").doc("vis_003").set({
      name: "Invalid Status",
      flatNo: "Unit-101",
      purpose: "Guest",
      status: "UNKNOWN_STATUS",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Bills, Residents, Guards, Notices, Complaints, Bookings, Fines, ChatMessages parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = past(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bills").doc("bill_jan_2026").set({
      flatNo: "Unit-101",
      monthLabel: "Jan 2026",
      dueDate: "01/01/2026",
      amount: 2000,
      fine: 0,
      status: "OVERDUE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bills").doc("bill_jan_2026").update({
      status: "PAID",
      receiptNo: "DH-2026-01",
      updatedAt: past(1000),
    })
  );
  // Cannot mutate bill amount via partial update allowlist
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bills").doc("bill_jan_2026").update({
      amount: 1,
      updatedAt: past(500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("residents").doc("flat_u101").set({
      flatNo: "Unit-101",
      ownerName: "Alex Sample",
      phone: "000-000-0101",
      floor: "1st Floor",
      vehiclesSummary: "2 (1 Two-wheeler, 1 Four-wheeler)",
      vehicleNumbers: "DEMO-0001",
      pets: "1 Dog",
      familyMembers: 4,
      occupancy: "Owner Occupied",
      maintenanceStatus: "Paid (March 2026)",
      emergencyContact: "000-000-0199",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("guards").doc("guard_1").set({
      name: "Guard Alpha",
      phone: "000-000-0301",
      agency: "Demo Security Services",
      altPhone: "000-000-0311",
      shift: "Day Shift",
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notices").doc("notice_1").set({
      title: "Water Tank Cleaning",
      body: "Overhead tanks will be cleaned on Sunday from 9 AM to 1 PM.",
      category: "Maintenance",
      dateLabel: "21 Dec 2026",
      pinned: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("complaints").doc("comp_1").set({
      title: "Corridor Light Flickering",
      description: "First floor lobby light near lift 2 needs replacement.",
      flatNo: "Unit-101",
      category: "Electrical",
      status: "OPEN",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("book_1").set({
      amenity: "Clubhouse Hall",
      dateLabel: "28 Dec 2026",
      timeSlot: "06:00 PM - 10:00 PM",
      flatNo: "Unit-101",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fines").doc("fine_1").set({
      flatNo: "Unit-204",
      reason: "Visitor parking overnight without pass",
      amount: 500,
      dateLabel: "15 Dec 2026",
      status: "UNPAID",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_1").set({
      sender: "user",
      text: "Unit-203",
      createdAt: created,
    })
  );

  // Cross-user isolation on subcollections
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bills").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("residents").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("guards").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chatMessages").get());
});
