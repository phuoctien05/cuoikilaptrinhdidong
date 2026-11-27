package com.autoshop.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleFitmentTest {
    @Test
    fun parsesSingleYearAndYearRanges() {
        assertEquals(
            listOf(
                VehicleFitment("Toyota", "Vios", 2020, 2020),
                VehicleFitment("Honda", "City", 2018, 2021)
            ),
            parseVehicleFitments(
                "Toyota | Vios | 2020\nHonda | City | 2018-2021"
            )
        )
    }

    @Test
    fun rejectsMalformedFitmentRowsAndInvalidYearRanges() {
        assertNull(parseVehicleFitments("Toyota | Vios"))
        assertNull(parseVehicleFitments("Toyota | Vios | 2022-2020"))
        assertNull(parseVehicleFitments("Toyota | Vios | 1890"))
    }

    @Test
    fun matchesMakeModelAndYearInclusively() {
        val product = Product(
            id = "part",
            name = "Phụ tùng",
            description = "",
            price = 100L,
            imageUrl = "",
            categoryId = "parts",
            stock = 1L,
            brand = "",
            isActive = true,
            vehicleFitments = listOf(VehicleFitment("Toyota", "Vios", 2019, 2022))
        )

        assertTrue(product.matchesVehicle("toyota", "VIOS", 2019))
        assertTrue(product.matchesVehicle("Toyota", "Vios", 2022))
        assertFalse(product.matchesVehicle("Toyota", "Vios", 2023))
        assertFalse(product.matchesVehicle("Honda", "Vios", 2020))
    }
}
