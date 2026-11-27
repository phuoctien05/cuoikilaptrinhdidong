"use strict";

class CheckoutInputError extends Error {
  constructor(code, message) {
    super(message);
    this.code = code;
  }
}

function requireTrimmedString(value, field, maxLength, required = true) {
  if (typeof value !== "string") {
    throw new CheckoutInputError("invalid-argument", `Invalid ${field}.`);
  }

  const normalized = value.trim();
  if ((required && normalized.length === 0) || normalized.length > maxLength) {
    throw new CheckoutInputError("invalid-argument", `Invalid ${field}.`);
  }
  return normalized;
}

function validateIdempotencyKey(value) {
  if (
    typeof value !== "string" ||
    value.length < 20 ||
    value.length > 80 ||
    !/^[A-Za-z0-9_-]+$/.test(value)
  ) {
    throw new CheckoutInputError("invalid-argument", "Invalid request key.");
  }
  return value;
}

function validateCheckoutDetails(value) {
  if (!value || typeof value !== "object" || Array.isArray(value)) {
    throw new CheckoutInputError("invalid-argument", "Invalid checkout details.");
  }

  const recipientName = requireTrimmedString(value.recipientName, "recipient name", 100);
  const phone = requireTrimmedString(value.phone, "phone", 20);
  const normalizedPhone = phone.replace(/[\s().-]/g, "");
  if (!/^(?:\+?84|0)?[0-9]{9,12}$/.test(normalizedPhone)) {
    throw new CheckoutInputError("invalid-argument", "Invalid phone.");
  }

  return {
    recipientName,
    phone,
    address: requireTrimmedString(value.address, "address", 300),
    note: requireTrimmedString(value.note ?? "", "note", 500, false),
  };
}

module.exports = {
  CheckoutInputError,
  validateCheckoutDetails,
  validateIdempotencyKey,
};
