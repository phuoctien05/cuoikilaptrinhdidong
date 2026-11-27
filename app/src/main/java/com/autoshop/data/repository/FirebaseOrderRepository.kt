package com.autoshop.data.repository

import com.autoshop.model.CheckoutDetails
import com.autoshop.model.OrderItemSnapshot
import com.autoshop.model.OrderStatus
import com.autoshop.model.OrderStatusHistoryEntry
import com.autoshop.model.PurchaseOrder
import com.autoshop.repository.CheckoutError
import com.autoshop.repository.OrderDetailsState
import com.autoshop.repository.OrderFeedState
import com.autoshop.repository.OrderReadError
import com.autoshop.repository.OrderRepository
import com.autoshop.repository.OrderStatusHistoryFeedState
import com.autoshop.repository.OrderUpdateError
import com.autoshop.repository.OrderUpdateResult
import com.autoshop.repository.PlaceOrderResult
import com.autoshop.repository.PlacedOrder
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseOrderRepository(
    private val functions: FirebaseFunctions =
        FirebaseFunctions.getInstance(FUNCTIONS_REGION),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : OrderRepository {

    override suspend fun placeOrder(
        details: CheckoutDetails,
        requestId: String
    ): PlaceOrderResult {
        return try {
            val result = functions
                .getHttpsCallable(PLACE_ORDER_FUNCTION)
                .call(
                    mapOf(
                        "requestId" to requestId,
                        "checkout" to mapOf(
                            "recipientName" to details.recipientName,
                            "phone" to details.phone,
                            "address" to details.address,
                            "note" to details.note
                        )
                    )
                )
                .await()

            val response = result.getData() as? Map<*, *>
                ?: return PlaceOrderResult.Failure(CheckoutError.UNKNOWN)
            val orderId = response["orderId"] as? String
                ?: return PlaceOrderResult.Failure(CheckoutError.UNKNOWN)
            val total = (response["total"] as? Number)?.toLong()
                ?: return PlaceOrderResult.Failure(CheckoutError.UNKNOWN)
            if (orderId.isBlank() || total < 0L) {
                PlaceOrderResult.Failure(CheckoutError.UNKNOWN)
            } else {
                PlaceOrderResult.Success(PlacedOrder(orderId, total))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseFunctionsException) {
            PlaceOrderResult.Failure(mapFunctionsError(exception))
        } catch (exception: FirebaseNetworkException) {
            PlaceOrderResult.Failure(CheckoutError.NETWORK)
        } catch (exception: FirebaseException) {
            PlaceOrderResult.Failure(CheckoutError.UNKNOWN)
        }
    }

    override fun observeCustomerOrders(userId: String): Flow<OrderFeedState> =
        observeOrders(
            firestore.collection(ORDERS_COLLECTION).whereEqualTo("userId", userId)
        )

    override fun observeAdminOrders(): Flow<OrderFeedState> =
        observeOrders(firestore.collection(ORDERS_COLLECTION))

    override fun observeOrder(orderId: String): Flow<OrderDetailsState> = callbackFlow {
        trySend(OrderDetailsState.Loading)
        val registration = firestore.collection(ORDERS_COLLECTION)
            .document(orderId)
            .addSnapshotListener { snapshot, exception ->
                when {
                    exception != null ->
                        trySend(OrderDetailsState.Failure(mapReadError(exception)))
                    snapshot == null ->
                        trySend(OrderDetailsState.Failure(OrderReadError.UNKNOWN))
                    !snapshot.exists() ->
                        trySend(OrderDetailsState.Failure(OrderReadError.NOT_FOUND))
                    else -> {
                        val order = try {
                            snapshot.toPurchaseOrder()
                        } catch (exception: InvalidOrderDocumentException) {
                            trySend(
                                OrderDetailsState.Failure(OrderReadError.INVALID_ORDER_DATA)
                            )
                            return@addSnapshotListener
                        }
                        trySend(OrderDetailsState.Success(order))
                    }
                }
            }
        awaitClose { registration.remove() }
    }

    override fun observeOrderStatusHistory(
        orderId: String
    ): Flow<OrderStatusHistoryFeedState> = callbackFlow {
        trySend(OrderStatusHistoryFeedState.Loading)
        val registration = firestore.collection(ORDERS_COLLECTION)
            .document(orderId)
            .collection(STATUS_HISTORY_COLLECTION)
            .addSnapshotListener { snapshot, exception ->
                when {
                    exception != null ->
                        trySend(
                            OrderStatusHistoryFeedState.Failure(mapReadError(exception))
                        )
                    snapshot == null ->
                        trySend(
                            OrderStatusHistoryFeedState.Failure(OrderReadError.UNKNOWN)
                        )
                    else -> {
                        val entries = try {
                            snapshot.documents
                                .map { document -> document.toOrderStatusHistoryEntry() }
                                .sortedBy(OrderStatusHistoryEntry::changedAtMillis)
                        } catch (exception: InvalidOrderDocumentException) {
                            trySend(
                                OrderStatusHistoryFeedState.Failure(
                                    OrderReadError.INVALID_ORDER_DATA
                                )
                            )
                            return@addSnapshotListener
                        }
                        trySend(OrderStatusHistoryFeedState.Success(entries))
                    }
                }
            }
        awaitClose { registration.remove() }
    }

    override suspend fun updateStatus(
        orderId: String,
        status: OrderStatus
    ): OrderUpdateResult =
        try {
            val result = functions
                .getHttpsCallable(UPDATE_ORDER_STATUS_FUNCTION)
                .call(mapOf("orderId" to orderId, "status" to status.value))
                .await()
            val response = result.getData() as? Map<*, *>
            if (response?.get("orderId") == orderId && response["status"] == status.value) {
                OrderUpdateResult.Success
            } else {
                OrderUpdateResult.Failure(OrderUpdateError.UNKNOWN)
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseFunctionsException) {
            OrderUpdateResult.Failure(mapUpdateError(exception))
        } catch (exception: FirebaseNetworkException) {
            OrderUpdateResult.Failure(OrderUpdateError.NETWORK)
        } catch (exception: FirebaseException) {
            OrderUpdateResult.Failure(OrderUpdateError.UNKNOWN)
        }

    private fun observeOrders(
        query: com.google.firebase.firestore.Query
    ): Flow<OrderFeedState> = callbackFlow {
        trySend(OrderFeedState.Loading)
        val registration = query.addSnapshotListener { snapshot, exception ->
            when {
                exception != null ->
                    trySend(OrderFeedState.Failure(mapReadError(exception)))
                snapshot == null ->
                    trySend(OrderFeedState.Failure(OrderReadError.UNKNOWN))
                else -> {
                    val orders = try {
                        snapshot.documents
                            .map { document -> document.toPurchaseOrder() }
                            .sortedByDescending(PurchaseOrder::createdAtMillis)
                    } catch (exception: InvalidOrderDocumentException) {
                        trySend(
                            OrderFeedState.Failure(OrderReadError.INVALID_ORDER_DATA)
                        )
                        return@addSnapshotListener
                    }
                    trySend(OrderFeedState.Success(orders))
                }
            }
        }
        awaitClose { registration.remove() }
    }

    private fun DocumentSnapshot.toPurchaseOrder(): PurchaseOrder {
        val userId = getString("userId") ?: throw InvalidOrderDocumentException()
        val recipientName = getString("recipientName")
            ?: throw InvalidOrderDocumentException()
        val phone = getString("phone") ?: throw InvalidOrderDocumentException()
        val address = getString("address") ?: throw InvalidOrderDocumentException()
        val status = OrderStatus.fromValue(
            getString("status") ?: throw InvalidOrderDocumentException()
        ) ?: throw InvalidOrderDocumentException()
        val total = getLong("total")?.takeIf { it >= 0L }
            ?: throw InvalidOrderDocumentException()
        val subtotal = getLong("subtotal")?.takeIf { it >= 0L } ?: total
        val shippingFee = getLong("shippingFee")?.takeIf { it >= 0L } ?: 0L
        val discount = getLong("discount")?.takeIf { it >= 0L } ?: 0L
        val rawItems = get("items") as? List<*>
            ?: throw InvalidOrderDocumentException()
        if (rawItems.isEmpty() || rawItems.size > MAX_ORDER_ITEMS) {
            throw InvalidOrderDocumentException()
        }

        val items = rawItems.map { rawItem ->
            val item = rawItem as? Map<*, *> ?: throw InvalidOrderDocumentException()
            val productId = item["productId"] as? String
                ?: throw InvalidOrderDocumentException()
            val name = item["name"] as? String
                ?: throw InvalidOrderDocumentException()
            val imageUrl = item["imageUrl"] as? String
                ?: throw InvalidOrderDocumentException()
            val price = (item["price"] as? Number)?.toLong()
                ?.takeIf { it >= 0L }
                ?: throw InvalidOrderDocumentException()
            val quantity = (item["quantity"] as? Number)?.toLong()
                ?.takeIf { it in 1..MAX_QUANTITY }
                ?: throw InvalidOrderDocumentException()
            val lineTotal = (item["lineTotal"] as? Number)?.toLong()
                ?.takeIf { it >= 0L }
                ?: throw InvalidOrderDocumentException()
            val expectedLineTotal = try {
                Math.multiplyExact(price, quantity)
            } catch (exception: ArithmeticException) {
                throw InvalidOrderDocumentException()
            }
            if (lineTotal != expectedLineTotal) {
                throw InvalidOrderDocumentException()
            }
            OrderItemSnapshot(productId, name, imageUrl, price, quantity, lineTotal)
        }
        val calculatedTotal = try {
            items.fold(0L) { subtotal, item ->
                Math.addExact(subtotal, item.lineTotal)
            }
        } catch (exception: ArithmeticException) {
            throw InvalidOrderDocumentException()
        }
        val subtotalWithShipping = try {
            Math.addExact(subtotal, shippingFee)
        } catch (exception: ArithmeticException) {
            throw InvalidOrderDocumentException()
        }
        val calculatedGrandTotal = try {
            Math.subtractExact(subtotalWithShipping, discount)
        } catch (exception: ArithmeticException) {
            throw InvalidOrderDocumentException()
        }
        if (calculatedTotal != subtotal || discount > subtotalWithShipping || calculatedGrandTotal != total) {
            throw InvalidOrderDocumentException()
        }

        return PurchaseOrder(
            id = id,
            userId = userId,
            customerName = getString("customerName").orEmpty(),
            recipientName = recipientName,
            phone = phone,
            address = address,
            note = getString("note").orEmpty(),
            items = items,
            total = total,
            status = status,
            createdAtMillis = (get("createdAt") as? Timestamp)?.toDate()?.time ?: 0L,
            subtotal = subtotal,
            shippingFee = shippingFee,
            discount = discount
        )
    }

    private fun DocumentSnapshot.toOrderStatusHistoryEntry(): OrderStatusHistoryEntry {
        val from = OrderStatus.fromValue(
            getString("from") ?: throw InvalidOrderDocumentException()
        ) ?: throw InvalidOrderDocumentException()
        val to = OrderStatus.fromValue(
            getString("to") ?: throw InvalidOrderDocumentException()
        ) ?: throw InvalidOrderDocumentException()
        val changedBy = getString("changedBy")
            ?.takeIf(String::isNotBlank)
            ?: throw InvalidOrderDocumentException()

        return OrderStatusHistoryEntry(
            id = id,
            from = from,
            to = to,
            changedBy = changedBy,
            changedAtMillis = (get("changedAt") as? Timestamp)?.toDate()?.time ?: 0L
        )
    }

    private fun mapReadError(exception: FirebaseException): OrderReadError =
        when (exception) {
            is FirebaseFirestoreException -> when (exception.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    OrderReadError.PERMISSION_DENIED
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                    OrderReadError.NETWORK
                else -> OrderReadError.UNKNOWN
            }
            is FirebaseNetworkException -> OrderReadError.NETWORK
            else -> OrderReadError.UNKNOWN
        }

    private fun mapUpdateError(exception: FirebaseFunctionsException): OrderUpdateError =
        when (exception.code) {
            FirebaseFunctionsException.Code.UNAUTHENTICATED -> OrderUpdateError.AUTH_REQUIRED
            FirebaseFunctionsException.Code.PERMISSION_DENIED ->
                OrderUpdateError.PERMISSION_DENIED
            FirebaseFunctionsException.Code.NOT_FOUND -> OrderUpdateError.NOT_FOUND
            FirebaseFunctionsException.Code.FAILED_PRECONDITION ->
                OrderUpdateError.INVALID_TRANSITION
            FirebaseFunctionsException.Code.UNAVAILABLE,
            FirebaseFunctionsException.Code.DEADLINE_EXCEEDED ->
                OrderUpdateError.NETWORK
            FirebaseFunctionsException.Code.INTERNAL -> OrderUpdateError.SERVER
            else -> OrderUpdateError.UNKNOWN
        }

    private fun mapFunctionsError(exception: FirebaseFunctionsException): CheckoutError =
        mapCheckoutFunctionError(
            code = exception.code.name,
            reason = (exception.details as? Map<*, *>)?.get("reason") as? String
        )

    private companion object {
        const val ORDERS_COLLECTION = "orders"
        const val STATUS_HISTORY_COLLECTION = "statusHistory"
        const val FUNCTIONS_REGION = "asia-southeast1"
        const val PLACE_ORDER_FUNCTION = "placeOrder"
        const val UPDATE_ORDER_STATUS_FUNCTION = "updateOrderStatus"
        const val MAX_ORDER_ITEMS = 100
        const val MAX_QUANTITY = 99L
    }

    private class InvalidOrderDocumentException : Exception()
}

internal fun mapCheckoutFunctionError(
    code: String,
    reason: String?
): CheckoutError =
    when (code) {
            "UNAUTHENTICATED" -> CheckoutError.AUTH_REQUIRED
            "INVALID_ARGUMENT" -> CheckoutError.INVALID_DETAILS
            "FAILED_PRECONDITION" ->
                when (reason) {
                    "empty-cart" -> CheckoutError.EMPTY_CART
                    "product-unavailable" -> CheckoutError.PRODUCT_UNAVAILABLE
                    else -> CheckoutError.INVALID_CART
                }
            "RESOURCE_EXHAUSTED" -> CheckoutError.OUT_OF_STOCK
            "NOT_FOUND" -> CheckoutError.PRODUCT_UNAVAILABLE
            "PERMISSION_DENIED" -> CheckoutError.PERMISSION_DENIED
            "UNAVAILABLE",
            "DEADLINE_EXCEEDED" -> CheckoutError.NETWORK
            "INTERNAL" -> CheckoutError.SERVER
            else -> CheckoutError.UNKNOWN
    }
