package com.example.moneymate.utils

import java.security.MessageDigest

object SecurityUtils {
    fun hashPassword(password: String): String {
        return try {
            val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
            bytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            password // Fallback
        }
    }
}
