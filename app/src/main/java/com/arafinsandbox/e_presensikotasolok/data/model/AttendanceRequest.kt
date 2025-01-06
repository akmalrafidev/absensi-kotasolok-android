package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class AttendanceRequest(
    @SerializedName("qr_code_unique_id") val qrCodeUniqueId: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("attendance_entry_time") val entryTime: String,
    @SerializedName("attendance_entry_lat_record") val entryLat: String,
    @SerializedName("attendance_entry_long_record") val entryLong: String,
    @SerializedName("attendance_encrypted_device_id") val deviceId: String
)

data class AttendanceResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String
)
