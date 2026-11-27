"use strict";

const ORDER_STATUS_TRANSITIONS = Object.freeze({
  pending: Object.freeze(["confirmed", "cancelled"]),
  confirmed: Object.freeze(["shipping", "cancelled"]),
  shipping: Object.freeze(["completed"]),
  completed: Object.freeze([]),
  cancelled: Object.freeze([]),
});

function isOrderStatus(value) {
  return Object.prototype.hasOwnProperty.call(ORDER_STATUS_TRANSITIONS, value);
}

function canTransitionOrderStatus(currentStatus, nextStatus) {
  return ORDER_STATUS_TRANSITIONS[currentStatus]?.includes(nextStatus) === true;
}

module.exports = {
  canTransitionOrderStatus,
  isOrderStatus,
};
