package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class OfficeDataResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<Office>
)

data class Office(
    @SerializedName("office_id")
    val id: Int,

    @SerializedName("office_name")
    val name: String,

    @SerializedName("office_address")
    val address: String,

    @SerializedName("office_lat")
    val latitude: String, // Changed from officeLat

    @SerializedName("office_long")
    val longitude: String, // Changed from officeLong

    @SerializedName("office_geofence_radius")
    val geofenceRadius: String // Changed from officeGeofenceRadius
)

