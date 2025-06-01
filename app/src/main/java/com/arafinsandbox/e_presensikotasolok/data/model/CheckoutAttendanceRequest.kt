package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class CheckoutAttendanceRequest(
    @SerializedName("attendance_exit_time") val exitTime: String?,
    @SerializedName("attendance_exit_lat_record") val exitLat: String?,
    @SerializedName("attendance_exit_long_record") val exitLong: String?,
    @SerializedName("attendance_exit_description") val exitDescription: String?,
    @SerializedName("attendance_logbook_rating") val logbookRating: Int?,
    @SerializedName("attendance_logbook_description") val logbookDescription: String?
)

data class CheckoutAttendanceResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("message") val message: String?
)
