"use strict";

const crypto = require("node:crypto");
const fs = require("node:fs");
const path = require("node:path");

const DATA_FILE = path.resolve(__dirname, "../../seed-data/products.sample.json");
const records = JSON.parse(fs.readFileSync(DATA_FILE, "utf8"));
const mode = process.argv[2] || "--check";

function assert(condition, message) {
  if (!condition) {
    throw new Error(message);
  }
}

function normalizeCategoryName(value) {
  return value.normalize("NFC").trim().replace(/\s+/g, " ").toLocaleLowerCase("vi-VN");
}

function productDocumentId(sku) {
  const hash = crypto.createHash("sha256").update(sku).digest("hex").slice(0, 24);
  return `seed_${hash}`;
}

function validateRecords() {
  assert(Array.isArray(records) && records.length === 30, "Expected exactly 30 products.");

  const skus = new Set();
  const names = new Set();
  for (const [index, product] of records.entries()) {
    const row = index + 1;
    assert(
      typeof product.sku === "string" && /^[A-Z0-9-]{5,40}$/.test(product.sku),
      `Row ${row}: invalid SKU.`,
    );
    assert(!skus.has(product.sku), `Row ${row}: duplicate SKU ${product.sku}.`);
    skus.add(product.sku);

    assert(typeof product.name === "string" && product.name.trim().length > 0,
      `Row ${row}: product name is required.`);
    const normalizedName = product.name.trim().toLocaleLowerCase("vi-VN");
    assert(!names.has(normalizedName), `Row ${row}: duplicate product name.`);
    names.add(normalizedName);

    assert(typeof product.categoryName === "string" && product.categoryName.trim().length > 0,
      `Row ${row}: category name is required.`);
    assert(typeof product.description === "string", `Row ${row}: description is required.`);
    assert(typeof product.brand === "string" && product.brand.trim().length > 0,
      `Row ${row}: brand is required.`);
    assert(Number.isSafeInteger(product.purchasePriceVnd) && product.purchasePriceVnd > 0,
      `Row ${row}: invalid estimated purchase price.`);
    assert(Number.isSafeInteger(product.priceVnd) && product.priceVnd > product.purchasePriceVnd,
      `Row ${row}: selling price must exceed estimated purchase price.`);
    assert(Number.isSafeInteger(product.stock) && product.stock >= 0,
      `Row ${row}: invalid stock.`);
    assert(
      product.imageUrl === "" ||
        (typeof product.imageUrl === "string" &&
          product.imageUrl.startsWith("https://res.cloudinary.com/")),
      `Row ${row}: imageUrl must be blank or a Cloudinary URL.`,
    );
    assert(typeof product.isActive === "boolean", `Row ${row}: isActive must be boolean.`);
    assert(typeof product.isFeatured === "boolean", `Row ${row}: isFeatured must be boolean.`);
  }
}

function printSummary() {
  const categories = [...new Set(records.map((product) => product.categoryName))];
  const activeCount = records.filter((product) => product.isActive).length;
  const featuredCount = records.filter((product) => product.isFeatured).length;
  const missingImageCount = records.filter((product) => product.imageUrl === "").length;

  console.log(`Validated ${records.length} sample products.`);
  console.log(`Categories to resolve from Firestore: ${categories.length}`);
  console.log(`Active: ${activeCount}; inactive: ${records.length - activeCount}; featured: ${featuredCount}`);
  console.log(`Images awaiting Cloudinary upload: ${missingImageCount}`);
  console.log("SKU and estimated purchase prices remain in the local dataset, not product fields.");
}

async function loadFirestore() {
  const projectId = process.env.FIREBASE_PROJECT_ID;
  assert(projectId, "Set FIREBASE_PROJECT_ID to the intended Firebase project before connecting.");

  const { applicationDefault, initializeApp } = require("firebase-admin/app");
  const { FieldValue, getFirestore } = require("firebase-admin/firestore");
  initializeApp({
    credential: applicationDefault(),
    projectId,
  });
  return { db: getFirestore(), FieldValue, projectId };
}

async function resolveCategories(db) {
  const snapshot = await db.collection("categories").where("isActive", "==", true).get();
  const categoriesByName = new Map();
  for (const document of snapshot.docs) {
    const name = document.get("name");
    if (typeof name !== "string") continue;
    const key = normalizeCategoryName(name);
    const matches = categoriesByName.get(key) || [];
    matches.push(document.id);
    categoriesByName.set(key, matches);
  }

  const resolved = new Map();
  const missing = new Set();
  const ambiguous = new Set();
  for (const product of records) {
    const key = normalizeCategoryName(product.categoryName);
    const ids = categoriesByName.get(key) || [];
    if (ids.length === 0) missing.add(product.categoryName);
    else if (ids.length > 1) ambiguous.add(product.categoryName);
    else resolved.set(key, ids[0]);
  }

  assert(
    missing.size === 0 && ambiguous.size === 0,
    [
      missing.size ? `Missing active categories: ${[...missing].join(", ")}.` : "",
      ambiguous.size ? `Ambiguous category names: ${[...ambiguous].join(", ")}.` : "",
    ].filter(Boolean).join(" "),
  );
  return resolved;
}

function toFirestoreDocument(product, categoryId, FieldValue) {
  return {
    name: product.name,
    description: product.description,
    price: product.priceVnd,
    imageUrl: product.imageUrl,
    categoryId,
    stock: product.stock,
    brand: product.brand,
    isActive: product.isActive,
    isFeatured: product.isFeatured,
    createdAt: FieldValue.serverTimestamp(),
    updatedAt: FieldValue.serverTimestamp(),
  };
}

async function main() {
  validateRecords();
  printSummary();
  if (mode === "--check") return;
  assert(mode === "--dry-run" || mode === "--apply", "Use --check, --dry-run, or --apply.");

  const { db, FieldValue, projectId } = await loadFirestore();
  const categoryIds = await resolveCategories(db);
  const planned = records.map((product) => ({
    product,
    documentId: productDocumentId(product.sku),
    categoryId: categoryIds.get(normalizeCategoryName(product.categoryName)),
  }));
  const existingProducts = await Promise.all(
    planned.map(({ documentId }) => db.collection("products").doc(documentId).get()),
  );
  const conflicts = existingProducts
    .map((snapshot, index) => snapshot.exists ? planned[index].product.sku : null)
    .filter(Boolean);
  assert(conflicts.length === 0, `Refusing to overwrite existing sample IDs: ${conflicts.join(", ")}.`);

  console.log(`Target Firebase project: ${projectId}`);
  for (const entry of planned) {
    console.log(
      `${entry.product.sku} -> ${entry.documentId} | ${entry.product.categoryName}` +
        ` (${entry.categoryId}) | ${entry.product.name} | ${entry.product.priceVnd} VND`,
    );
  }

  if (mode === "--dry-run") {
    console.log("Dry run complete; no Firestore documents were written.");
    return;
  }

  assert(
    process.env.AUTOSHOP_CONFIRM_FIRESTORE_WRITE === projectId,
    "Set AUTOSHOP_CONFIRM_FIRESTORE_WRITE to the exact project ID to confirm this write.",
  );
  const batch = db.batch();
  for (const { product, documentId, categoryId } of planned) {
    batch.create(
      db.collection("products").doc(documentId),
      toFirestoreDocument(product, categoryId, FieldValue),
    );
  }
  await batch.commit();
  console.log(`Created ${planned.length} product documents in ${projectId}.`);
}

main().catch((error) => {
  console.error(error.message || error);
  process.exitCode = 1;
});
