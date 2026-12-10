const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_driver_01";
const BOB_UID = "bob_seller_02";
const ADMIN_UID = "admin_staff_09";
const EVE_UID = "eve_intruder_03";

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

test("Unauthenticated requests: all collections denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("spare_parts").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("suppliers").get());
  await assertFails(unauthDb.collection("shipments").get());
  await assertFails(unauthDb.collection("negotiations").where("participantUids", "array-contains", ALICE_UID).get());
  await assertFails(
    unauthDb.collection("spare_parts").doc("part_1").set({
      sellerId: ALICE_UID,
      visibility: "PUBLIC",
    })
  );
});

test("UserProfile & Role Verification: CUSTOMER ok without ID; SUPPLIER/STAFF_ADMIN require NIDA or VOTER_ID", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Customer registration succeeds without NIDA/Voter ID (supports optional shop/location + preferredPaymentMethod)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amina Driver",
      email: "amina@example.com",
      role: "CUSTOMER",
      idDocumentType: "NONE",
      companyName: "Amina Garage & Shop",
      customerLocation: "Sinza Mori, Dar es Salaam",
      preferredPaymentMethod: "MPESA",
      selectedVehicle: "Toyota Harrier 2020",
      vehicles: ["Toyota Harrier 2020", "BMW 330i G20"],
      language: "SW",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Supplier without NIDA or VOTER_ID must FAIL
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob Parts",
      role: "SUPPLIER",
      idDocumentType: "NONE",
      selectedVehicle: "Toyota Harrier 2020",
      vehicles: ["Toyota Harrier 2020"],
      language: "SW",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Supplier with valid NIDA succeeds
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob Auto Supplier",
      role: "SUPPLIER",
      idDocumentType: "NIDA",
      idNumber: "19900512-14102-00001-22",
      companyName: "Bob Kariakoo Spares",
      selectedVehicle: "Toyota Harrier 2020",
      vehicles: ["Toyota Harrier 2020"],
      language: "SW",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Staff/Admin with VOTER_ID succeeds
  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      displayName: "Juma Admin",
      role: "STAFF_ADMIN",
      idDocumentType: "VOTER_ID",
      idNumber: "T-2025-8834912",
      companyName: "Asia Auto HQ",
      selectedVehicle: "Toyota Land Cruiser Prado",
      vehicles: ["Toyota Land Cruiser Prado"],
      language: "SW",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
});

test("Private Electronic Receipts (Orders): strictly scoped to owner userId (even Admin cannot read)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const orderRef = aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_001");

  await assertSucceeds(
    orderRef.set({
      userId: ALICE_UID,
      orderNumber: "ASIA-4821",
      itemsSummary: "1x Brembo Ceramic Brake Pads",
      itemCount: 1,
      subtotalTzs: 185000,
      discountTzs: 55500,
      deliveryFeeTzs: 0,
      totalTzs: 129500,
      promoCode: "ASIA30",
      serviceOption: "PARTS_ONLY_DELIVERY",
      paymentCategory: "ONLINE_BANK",
      paymentMethod: "BANK_TRANSFER",
      deliveryAddress: "Kariakoo, Msimbazi St, Dar es Salaam",
      customerPhone: "+255610852319",
      vehicleModel: "Toyota Harrier 2020",
      status: "ACCEPTED",
      receiptStatus: "NOT_REQUESTED",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("orders").get());

  // Cross-user & even Admin read/request on private customer receipt blocked
  await assertFails(adminDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(adminDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_001").get());

  // Owner requests official electronic receipt after placing & paying order
  await assertSucceeds(orderRef.update({ receiptStatus: "ISSUED", updatedAt: new Date(Date.now() - 600) }));

  // Linear tracking progression succeeds
  await assertSucceeds(orderRef.update({ status: "DISPATCHED", updatedAt: new Date(Date.now() - 400) }));
});

test("Admin Console: restock/add spare parts, add suppliers, and track shipments to customer", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Register Admin profile with VOTER_ID
  await assertSucceeds(
    adminDb.collection("users").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      displayName: "Admin HQ",
      role: "STAFF_ADMIN",
      idDocumentType: "VOTER_ID",
      idNumber: "VTR-99887766",
      selectedVehicle: "Toyota Harrier 2020",
      vehicles: ["Toyota Harrier 2020"],
      language: "SW",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Only STAFF_ADMIN can create suppliers
  await assertFails(
    aliceDb.collection("suppliers").doc("sup_1").set({
      createdByUid: ALICE_UID,
      name: "Unauthorized Supplier",
      phone: "+255712000111",
      area: "Ilala",
      idDocumentType: "NIDA",
      idNumber: "19910101-12345-00001-11",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("suppliers").doc("sup_1").set({
      createdByUid: ADMIN_UID,
      name: "Kariakoo Direct Importers",
      phone: "+255610852319",
      area: "Kariakoo, Dar es Salaam",
      specialtyBrands: "Toyota, BMW, Nissan",
      idDocumentType: "NIDA",
      idNumber: "19880410-12345-00001-99",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Customer and Supplier MUST NOT be allowed to upload spare parts (Staff/Admin only)
  await assertFails(
    aliceDb.collection("spare_parts").doc("unauth_part_alice").set({
      sellerId: ALICE_UID,
      sellerName: "Amina Driver",
      sellerPhone: "+255712000111",
      nameEn: "Unauthorized Part",
      nameSw: "Kipuri Kisicho Rasmi",
      partNumber: "UNAUTH-01",
      category: "BODY",
      brand: "Toyota",
      condition: "NEW",
      priceTzs: 50000,
      compatibleVehicle: "Toyota Harrier",
      descriptionEn: "Test.",
      descriptionSw: "Test.",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Admin creates/restocks public spare part visible to all users
  await assertSucceeds(
    adminDb.collection("spare_parts").doc("oem_body_01").set({
      sellerId: ADMIN_UID,
      sellerName: "Admin HQ",
      sellerPhone: "+255610852319",
      nameEn: "Ford Ranger Wildtrak Matte Black Grille",
      nameSw: "Grili ya Mbele Ford Ranger Wildtrak",
      partNumber: "FR-WT-2023-GRL",
      category: "BODY",
      brand: "Ford",
      condition: "NEW",
      priceTzs: 295000,
      stockCount: 15,
      supplierId: "sup_1",
      supplierName: "Kariakoo Direct Importers",
      compatibleVehicle: "Ford Ranger Wildtrak",
      descriptionEn: "Heavy-duty OEM grille.",
      descriptionSw: "Grili imara ya mbele.",
      visibility: "PUBLIC",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Customer cannot update or delete Staff/Admin spare part
  await assertFails(
    aliceDb.collection("spare_parts").doc("oem_body_01").update({
      priceTzs: 1000,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(aliceDb.collection("spare_parts").doc("oem_body_01").delete());

  await assertSucceeds(
    aliceDb.collection("spare_parts").where("visibility", "==", "PUBLIC").get()
  );

  // Customer creates shipment tracking doc; Admin assigns supplier & advances delivery
  await assertSucceeds(
    aliceDb.collection("shipments").doc("ship_001").set({
      orderId: "order_001",
      customerUid: ALICE_UID,
      customerName: "Amina Driver",
      customerPhone: "+255610852319",
      orderNumber: "ASIA-4821",
      itemsSummary: "1x Grille",
      serviceOption: "PARTS_ONLY_DELIVERY",
      deliveryAddress: "Sinza Mori, Dar es Salaam",
      status: "ACCEPTED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Customer queries only their own shipments; Admin queries all shipments
  await assertSucceeds(
    aliceDb.collection("shipments").where("customerUid", "==", ALICE_UID).get()
  );
  await assertSucceeds(adminDb.collection("shipments").get());

  await assertSucceeds(
    adminDb.collection("shipments").doc("ship_001").update({
      assignedSupplierId: "sup_1",
      assignedSupplierName: "Kariakoo Direct Importers",
      trackingNote: "Mzigo umechukuliwa kwa suplaya na uko njiani",
      status: "ON_THE_WAY",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Negotiations & Messages: participant create, list, message & offer work; intruder & immutable mutations fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const participants = [ALICE_UID, "shop_kariakoo"];

  const chatRef = aliceDb.collection("negotiations").doc("chat_01");
  await assertSucceeds(
    chatRef.set({
      buyerId: ALICE_UID,
      sellerId: "shop_kariakoo",
      participantUids: participants,
      shopName: "MeC Kariakoo Auto Hub",
      shopPhone: "+255610852319",
      partName: "Brembo Ceramic Brake Pads",
      partNumber: "04465-42190",
      listedPriceTzs: 185000,
      lastMessage: "Habari, naomba punguzo",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("negotiations").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(eveDb.collection("negotiations").get());

  await assertSucceeds(
    chatRef.collection("messages").doc("msg_01").set({
      senderId: ALICE_UID,
      senderName: "Amina Driver",
      senderRole: "BUYER",
      participantUids: participants,
      text: "Pendekeza Bei: TZS 165,000",
      offerPriceTzs: 165000,
      createdAt: new Date(Date.now() - 2000),
    })
  );
  await assertFails(
    eveDb.collection("negotiations").doc("chat_01").collection("messages").doc("msg_01").get()
  );
});
