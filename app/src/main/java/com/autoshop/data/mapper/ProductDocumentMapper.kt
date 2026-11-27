package com.autoshop.data.mapper

import com.autoshop.model.Product
import com.autoshop.model.ProductCategory
import com.autoshop.model.VehicleFitment
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

internal class InvalidProductDocumentException : Exception()

fun DocumentSnapshot.toProduct(): Product {
    val price = getLong("price") ?: throw InvalidProductDocumentException()
    val stock = getLong("stock") ?: throw InvalidProductDocumentException()
    val imageUrl = getString("imageUrl") ?: throw InvalidProductDocumentException()
    val imageUrls = (get("imageUrls") as? List<*>)
        ?.map { it as? String ?: throw InvalidProductDocumentException() }
        ?.takeIf(List<String>::isNotEmpty)
        ?: listOf(imageUrl)
    val specifications = (get("specifications") as? Map<*, *>)
        ?.map { (key, value) ->
            (key as? String ?: throw InvalidProductDocumentException()) to
                (value as? String ?: throw InvalidProductDocumentException())
        }
        ?.toMap()
        ?: emptyMap()
    val vehicleFitments = when (val rawFitments = get("vehicleFitments")) {
        null -> emptyList()
        is List<*> -> rawFitments.map { rawFitment ->
            val fitment = rawFitment as? Map<*, *> ?: throw InvalidProductDocumentException()
            val make = fitment["make"] as? String ?: throw InvalidProductDocumentException()
            val model = fitment["model"] as? String ?: throw InvalidProductDocumentException()
            val fromYear = (fitment["fromYear"] as? Number)?.toInt()
                ?: throw InvalidProductDocumentException()
            val toYear = (fitment["toYear"] as? Number)?.toInt()
                ?: throw InvalidProductDocumentException()
            if (
                make.isBlank() ||
                model.isBlank() ||
                fromYear !in 1950..2100 ||
                toYear !in fromYear..2100
            ) {
                throw InvalidProductDocumentException()
            }
            VehicleFitment(make, model, fromYear, toYear)
        }
        else -> throw InvalidProductDocumentException()
    }

    return Product(
        id = id,
        name = getString("name") ?: throw InvalidProductDocumentException(),
        description = getString("description") ?: throw InvalidProductDocumentException(),
        price = price,
        imageUrl = imageUrl,
        categoryId = getString("categoryId") ?: throw InvalidProductDocumentException(),
        stock = stock,
        brand = getString("brand") ?: throw InvalidProductDocumentException(),
        isActive = getBoolean("isActive") ?: throw InvalidProductDocumentException(),
        isFeatured = getBoolean("isFeatured") ?: false,
        createdAtMillis = (get("createdAt") as? Timestamp)
            ?.toDate()
            ?.time ?: 0L,
        imageUrls = imageUrls,
        originalPrice = getLong("originalPrice"),
        specifications = specifications,
        soldCount = getLong("soldCount") ?: 0L,
        vehicleFitments = vehicleFitments
    )
}

fun DocumentSnapshot.toProductCategory(): ProductCategory =
    ProductCategory(
        id = id,
        name = getString("name") ?: throw InvalidProductDocumentException(),
        imageUrl = getString("imageUrl") ?: throw InvalidProductDocumentException(),
        description = getString("description") ?: throw InvalidProductDocumentException(),
        isActive = getBoolean("isActive") ?: throw InvalidProductDocumentException()
    )
