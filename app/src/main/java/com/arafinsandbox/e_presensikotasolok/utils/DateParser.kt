package com.arafinsandbox.e_presensikotasolok.utils

import java.text.SimpleDateFormat
import java.util.*

fun parseDate(dateString: String): Date {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return try {
        format.parse(dateString) ?: Date(0) // Default to epoch time for invalid dates
    } catch (e: Exception) {
        Date(0)
    }
}
