"use strict";

const FREE_SHIPPING_THRESHOLD = 500_000;
const SHIPPING_FEE = 30_000;

function calculateShippingFee(subtotal) {
  if (!Number.isSafeInteger(subtotal) || subtotal < 0) {
    throw new RangeError("Subtotal must be a non-negative safe integer.");
  }
  return subtotal >= FREE_SHIPPING_THRESHOLD ? 0 : SHIPPING_FEE;
}

module.exports = {
  calculateShippingFee,
  FREE_SHIPPING_THRESHOLD,
  SHIPPING_FEE,
};
