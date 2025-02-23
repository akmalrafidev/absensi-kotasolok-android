package com.arafinsandbox.e_presensikotasolok.utils

import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.provider.Settings
import android.util.Log

fun Location.isMockLocation(): Boolean {
    return try {
        this.extras?.getBoolean("mockLocation", false) ?: false
    } catch (e: Exception) {
        false
    }
}


fun isGpsEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
}

fun isDeveloperModeEnabled(context: Context): Boolean {
    return try {
        Settings.Global.getInt(context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED) == 1
    } catch (e: Exception) {
        false // Assume disabled if access is restricted
    }
}



fun getMockLocationApps(context: Context): List<String> {
    val packageManager = context.packageManager
    val apps = mutableListOf<String>()

    val installedApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
    for (app in installedApps) {
        try {
            val packageInfo = packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
            val requestedPermissions = packageInfo.requestedPermissions
            if (requestedPermissions != null && requestedPermissions.contains("android.permission.ACCESS_MOCK_LOCATION")) {
                apps.add(app.packageName)
            }
        } catch (e: Exception) {
            Log.e("MockLocationDetection", "Error checking app: ${app.packageName}", e)
        }
    }
    return apps
}

