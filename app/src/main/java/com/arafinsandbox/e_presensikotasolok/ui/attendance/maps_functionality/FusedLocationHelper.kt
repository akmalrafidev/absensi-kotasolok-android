package com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality

import android.content.Context
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng

class FusedLocationHelper(context: Context) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    fun startLocationUpdates(
        onLocationUpdated: (LatLng) -> Unit,
        onError: (String) -> Unit
    ) {
        val locationRequest = LocationRequest.create().apply {
            interval = 3000 // 3 seconds
            fastestInterval = 1500
            priority = Priority.PRIORITY_HIGH_ACCURACY
        }

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let {
                    val userLatLng = LatLng(it.latitude, it.longitude)
                    Log.d("FusedLocationHelper", "Location updated: $userLatLng")
                    onLocationUpdated(userLatLng)
                } ?: onError("Location is null")
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        } catch (e: SecurityException) {
            onError("Location permission not granted")
        }
    }
}
