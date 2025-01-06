package com.arafinsandbox.e_presensikotasolok.utils

import android.app.Activity
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat

fun requestPermissions(
    activity: Activity,
    permissions: Array<String>,
    requestCode: Int
) {
    val notGrantedPermissions = permissions.filter { permission ->
        ActivityCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED
    }

    if (notGrantedPermissions.isNotEmpty()) {
        ActivityCompat.requestPermissions(activity, notGrantedPermissions.toTypedArray(), requestCode)
    }
}
