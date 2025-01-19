package com.arafinsandbox.e_presensikotasolok.utils

import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.util.Log

fun Location.isMockLocation(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // Mock location detection is restricted in Android 12+
        false
    } else {
        this.isFromMockProvider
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

