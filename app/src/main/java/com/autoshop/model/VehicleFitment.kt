package com.autoshop.model

data class VehicleFitment(
    val make: String,
    val model: String,
    val fromYear: Int,
    val toYear: Int
)

fun parseVehicleFitments(value: String): List<VehicleFitment>? {
    val lines = value.lines().map(String::trim).filter(String::isNotBlank)
    if (lines.isEmpty()) return emptyList()

    val fitments = lines.map { line ->
        val parts = line.split('|').map(String::trim)
        if (parts.size != 3 || parts.any(String::isBlank)) return null
        val yearParts = parts[2].split('-').map(String::trim)
        if (yearParts.size !in 1..2) return null
        val fromYear = yearParts[0].toIntOrNull() ?: return null
        val toYear = yearParts.getOrNull(1)?.toIntOrNull() ?: fromYear
        if (fromYear !in MIN_SUPPORTED_YEAR..MAX_SUPPORTED_YEAR ||
            toYear !in fromYear..MAX_SUPPORTED_YEAR
        ) {
            return null
        }
        VehicleFitment(parts[0], parts[1], fromYear, toYear)
    }

    return fitments.distinct()
}

fun Product.matchesVehicle(make: String, model: String, year: Int): Boolean =
    vehicleFitments.any { fitment ->
        fitment.make.equals(make, ignoreCase = true) &&
            fitment.model.equals(model, ignoreCase = true) &&
            year in fitment.fromYear..fitment.toYear
    }

private const val MIN_SUPPORTED_YEAR = 1950
private const val MAX_SUPPORTED_YEAR = 2100
