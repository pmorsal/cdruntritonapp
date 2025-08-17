package com.example.cdruntriton.utils

object PhoneUtils {
    /**
     * Normalizes Spanish phone numbers to international format.
     * Removes any non-digit characters and ensures the number
     * starts with the country code +34.
     */
    fun normalize(input: String): String {
        val digits = input.filter { it.isDigit() }
        return if (digits.startsWith("34")) {
            "+$digits"
        } else {
            "+34$digits"
        }
    }
}