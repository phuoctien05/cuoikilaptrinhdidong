package com.autoshop.repository

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumberValidatorTest {
    @Test
    fun acceptsCommonVietnamesePhoneFormats() {
        assertTrue(isValidPhoneNumber("0912345678"))
        assertTrue(isValidPhoneNumber("0912 345 678"))
        assertTrue(isValidPhoneNumber("+84 912-345-678"))
    }

    @Test
    fun rejectsMissingOrMalformedPhoneNumbers() {
        assertFalse(isValidPhoneNumber(""))
        assertFalse(isValidPhoneNumber("12345"))
        assertFalse(isValidPhoneNumber("09AB345678"))
    }
}
