package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class UpdateAttendanceStatusRequest(
    @SerializedName("attendance_id") val attendanceId: String, // Assuming you'll get this from initial QR scan
    @SerializedName("status") val status: String
)

// Response for updating attendance status
// Response for updating attendance status
data class UpdateAttendanceStatusResponse(
    val success: Boolean,
    val message: String
)
