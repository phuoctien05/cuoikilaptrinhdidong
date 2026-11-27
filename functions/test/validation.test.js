"use strict";

const test = require("node:test");
const assert = require("node:assert/strict");
const {
  CheckoutInputError,
  validateCheckoutDetails,
  validateIdempotencyKey,
} = require("../src/validation");

test("checkout details are trimmed and optional notes may be empty", () => {
  assert.deepEqual(
    validateCheckoutDetails({
      recipientName: "  Nguyen An ",
      phone: " 0912-345-678 ",
      address: " 12 Nguyen Trai ",
      note: "   ",
    }),
    {
      recipientName: "Nguyen An",
      phone: "0912-345-678",
      address: "12 Nguyen Trai",
      note: "",
    },
  );
});

test("checkout details reject invalid phone numbers and oversized notes", () => {
  assert.throws(
    () =>
      validateCheckoutDetails({
        recipientName: "Nguyen An",
        phone: "not-a-phone",
        address: "12 Nguyen Trai",
        note: "",
      }),
    CheckoutInputError,
  );
  assert.throws(
    () =>
      validateCheckoutDetails({
        recipientName: "Nguyen An",
        phone: "0912345678",
        address: "12 Nguyen Trai",
        note: "x".repeat(501),
      }),
    CheckoutInputError,
  );
});

test("idempotency keys reject malformed or short values", () => {
  assert.equal(validateIdempotencyKey("request_key_123456789"), "request_key_123456789");
  assert.throws(() => validateIdempotencyKey("short"), CheckoutInputError);
  assert.throws(
    () => validateIdempotencyKey("request_key_123456789!"),
    CheckoutInputError,
  );
});
