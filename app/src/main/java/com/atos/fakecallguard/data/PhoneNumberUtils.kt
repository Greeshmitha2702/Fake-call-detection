package com.atos.fakecallguard.data

object PhoneNumberUtils {
    fun normalize(input: String?): String {
        if (input.isNullOrBlank()) return ""
        return input.filter { it.isDigit() }
    }

    fun suffixMatch(a: String, b: String, minDigits: Int = 7): Boolean {
        if (a.length < minDigits || b.length < minDigits) return false
        val size = minOf(a.length, b.length)
        return a.takeLast(size) == b.takeLast(size)
    }
}
