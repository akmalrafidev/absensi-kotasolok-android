package com.arafinsandbox.e_presensikotasolok.utils

import java.text.SimpleDateFormat
import java.util.*

fun formatDateTime(inputDateTime: String?): String {
    if (inputDateTime.isNullOrEmpty()) return "No Data"
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("d MMMM yyyy, h:mm a", Locale.getDefault())
        val date = inputFormat.parse(inputDateTime)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        "Invalid Date"
    }
}
