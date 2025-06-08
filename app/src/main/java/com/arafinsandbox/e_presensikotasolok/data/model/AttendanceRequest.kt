package com.arafinsandbox.e_presensikotasolok.data.model

import com.arafinsandbox.e_presensikotasolok.ui.attendance.qrscan_functionality.AttendanceData
import com.google.gson.annotations.SerializedName

data class AttendanceRequest(
    val qr_code_unique_id: String,
    val attendance_entry_time: String,
    val attendance_entry_lat_record: String,
    val attendance_entry_long_record: String,
    val attendance_encrypted_device_id: String
)

data class AttendanceResponse(
    val status: String, // Status code from JSON - awal Int
    val message: String,
    val data: AttendanceData? // Now includes the nested data object
)
