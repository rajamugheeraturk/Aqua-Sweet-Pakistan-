const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "customer_123";
const OTHER_UID = "other_456";
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "rajamugheeraturk@gmail.com";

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

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminCtx() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function customerCtx(uid = CUSTOMER_UID) {
  return testEnv.authenticatedContext(uid, {
    email: "customer@example.pk",
    email_verified: true,
  });
}

test("Unauthenticated users are denied everywhere", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("products").where("published", "==", true).get());
  await assertFails(unauth.collection("product_costs").get());
  await assertFails(unauth.collection("plant_assemblies").get());
  await assertFails(unauth.collection("orders").where("userId", "==", CUSTOMER_UID).get());
});

test("Email spoofing with email_verified=false cannot gain admin access", async () => {
  const spoof = spoofedAdminCtx().firestore();
  await assertFails(spoof.collection("product_costs").get());
  await assertFails(spoof.collection("plant_assemblies").get());
  await assertFails(spoof.collection("pricing_settings").get());
});

test("Public product catalog: customers read published only; never see draft or private costs", async () => {
  const now = new Date(Date.now() - 1000);
  const adminDb = adminCtx().firestore();
  const custDb = customerCtx().firestore();

  await assertSucceeds(
    adminDb.collection("products").doc("prod_dom_5").set({
      sku: "ASP-DOM-005",
      name: "5 Stage Domestic RO",
      category: "DOMESTIC_RO",
      subCategory: "Home Systems",
      description: "Five stage reverse osmosis system.",
      specifications: "50 GPD membrane, 3.2G tank",
      brand: "Aqua Sweet",
      model: "AS-5S",
      capacity: "50 GPD",
      sellingPrice: 26000,
      stockQuantity: 10,
      availabilityStatus: "IN_STOCK",
      published: true,
      quoteOnly: false,
      priceApproved: true,
      imageAssetKey: "domestic_ro",
      imageMediaIds: [],
      unit: "Set",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("product_costs").doc("prod_dom_5").set({
      sku: "ASP-DOM-005",
      purchasePrice: 20000,
      profitMargin: 30,
      marketReferencePrice: 28000,
      marketPriceSource: "Local supplier check",
      marketVerificationDate: "2026-12-01",
      manualPriceOverride: false,
      autoRecalculate: true,
      adminReviewRequired: false,
      minStockLevel: 3,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("products").doc("prod_draft").set({
      sku: "ASP-DRF-001",
      name: "Draft Industrial Unit",
      category: "INDUSTRIAL_RO",
      sellingPrice: 0,
      stockQuantity: 0,
      availabilityStatus: "QUOTE_ONLY",
      published: false,
      quoteOnly: true,
      priceApproved: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customer filtered query succeeds
  await assertSucceeds(custDb.collection("products").where("published", "==", true).get());
  // Customer unfiltered query fails
  await assertFails(custDb.collection("products").get());
  // Customer cannot read draft product
  await assertFails(custDb.collection("products").doc("prod_draft").get());
  // Customer cannot read private product costs or margins
  await assertFails(custDb.collection("product_costs").doc("prod_dom_5").get());
  await assertFails(custDb.collection("product_costs").get());
  // Customer cannot write products
  await assertFails(custDb.collection("products").doc("prod_dom_5").update({ sellingPrice: 1, updatedAt: now }));
  // Shadow field rejected
  await assertFails(
    adminDb.collection("products").doc("prod_bad").set({
      sku: "ASP-BAD",
      name: "Bad",
      category: "DOMESTIC_RO",
      sellingPrice: 100,
      purchasePrice: 50,
      stockQuantity: 1,
      availabilityStatus: "IN_STOCK",
      published: true,
      quoteOnly: false,
      priceApproved: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Plant Assembly Records (BOM) and Inventory Transactions are strictly Admin-only", async () => {
  const now = new Date(Date.now() - 1000);
  const adminDb = adminCtx().firestore();
  const custDb = customerCtx().firestore();

  await assertSucceeds(
    adminDb.collection("plant_assemblies").doc("bom_001").set({
      plantCode: "BOM-COM-1000",
      plantName: "1000 LPH Commercial Skid",
      plantCategory: "COMMERCIAL_RO",
      plantCapacity: "1000 LPH",
      plantModel: "ASP-1000L",
      assemblyDate: "2026-12-28",
      customerName: "City Hospital",
      status: "IN_PROGRESS",
      components: [{ name: "4040 Membrane", qty: 2, unitCost: 22000, total: 44000 }],
      membraneCost: 44000,
      pumpCost: 0,
      filterCost: 0,
      fittingsCost: 0,
      tankCost: 0,
      electricalCost: 0,
      otherMaterialCost: 0,
      labourCost: 15000,
      transportationCost: 5000,
      otherExpenses: 0,
      totalAssemblyCost: 64000,
      deductFromInventory: true,
      inventoryDeducted: false,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customers MUST be blocked from BOM and inventory ledger
  await assertFails(custDb.collection("plant_assemblies").doc("bom_001").get());
  await assertFails(custDb.collection("plant_assemblies").get());
  await assertFails(custDb.collection("inventory_transactions").get());

  // Admin can append immutable inventory transaction
  await assertSucceeds(
    adminDb.collection("inventory_transactions").doc("tx_001").set({
      productId: "prod_dom_5",
      productName: "5 Stage Domestic RO",
      sku: "ASP-DOM-005",
      type: "STOCK_IN",
      quantityChange: 5,
      previousStock: 10,
      newStock: 15,
      note: "Opening stock",
      performedBy: ADMIN_UID,
      createdAt: now,
    })
  );
  // Ledger cannot be modified or deleted even by admin
  await assertFails(adminDb.collection("inventory_transactions").doc("tx_001").delete());
});

test("Orders isolation: owner can create PENDING and cancel; cannot read others' orders", async () => {
  const now = new Date(Date.now() - 1000);
  const custDb = customerCtx(CUSTOMER_UID).firestore();
  const otherDb = customerCtx(OTHER_UID).firestore();
  const adminDb = adminCtx().firestore();

  await assertSucceeds(
    custDb.collection("orders").doc("ord_1").set({
      userId: CUSTOMER_UID,
      orderNumber: "ORD-2026-001",
      customerName: "Ali Khan",
      customerPhone: "0346-0001112",
      deliveryAddress: "Block B, Gulberg",
      city: "Lahore",
      items: [{ productId: "prod_dom_5", name: "5 Stage RO", qty: 1, unitPrice: 26000, lineTotal: 26000 }],
      subtotal: 26000,
      totalAmount: 26000,
      status: "PENDING",
      inventoryDeducted: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(custDb.collection("orders").where("userId", "==", CUSTOMER_UID).get());
  await assertFails(custDb.collection("orders").get());
  await assertFails(otherDb.collection("orders").doc("ord_1").get());
  await assertSucceeds(adminDb.collection("orders").doc("ord_1").update({ status: "CONFIRMED", updatedAt: now }));
  // Customer cannot self-confirm
  await assertFails(custDb.collection("orders").doc("ord_1").update({ status: "DELIVERED", updatedAt: now }));
});
