package com.skybridge.gcs.security

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InputSanitizer @Inject constructor() {

    private val SQL_INJECTION_PATTERN = Regex("""['";\\--\/\*\+]""")
    private val XSS_PATTERN = Regex("""<[^>]*>|javascript:|on\w+\s*=""", RegexOption.IGNORE_CASE)

    fun sanitizeText(input: String): String = input
        .replace(SQL_INJECTION_PATTERN, "")
        .replace(XSS_PATTERN, "")
        .trim()
        .take(255)

    fun sanitizeEmail(email: String): String {
        val trimmed = email.trim().lowercase()
        val emailRegex = Regex("""^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$""")
        if (!emailRegex.matches(trimmed)) throw IllegalArgumentException("Email invalide")
        return trimmed
    }

    fun sanitizeCoordinate(value: Double, min: Double, max: Double): Double {
        if (value !in min..max) throw IllegalArgumentException("Coordonnée hors limites")
        return value
    }
}