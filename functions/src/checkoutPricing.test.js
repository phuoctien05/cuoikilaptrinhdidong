"use strict";

const test = require("node:test");
const assert = require("node:assert/strict");
const { calculateShippingFee } = require("./checkoutPricing");

test("shipping is charged below the free-shipping threshold", () => {
  assert.equal(calculateShippingFee(499_999), 30_000);
});

test("shipping is free at and above the threshold", () => {
  assert.equal(calculateShippingFee(500_000), 0);
  assert.equal(calculateShippingFee(650_000), 0);
});

test("shipping rejects invalid subtotals", () => {
  assert.throws(() => calculateShippingFee(-1), RangeError);
  assert.throws(() => calculateShippingFee(1.5), RangeError);
});
