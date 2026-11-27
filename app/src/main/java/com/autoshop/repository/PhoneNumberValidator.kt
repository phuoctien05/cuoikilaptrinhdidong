package com.autoshop.repository

private val phoneFormatCharacters = Regex("[\\s().-]")
private val phoneNumberPattern = Regex("^(?:\\+?84|0)?[0-9]{9,12}$")

fun isValidPhoneNumber(phone: String): Boolean =
    phoneNumberPattern.matches(phone.trim().replace(phoneFormatCharacters, ""))
