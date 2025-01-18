package com.arafinsandbox.e_presensikotasolok.utils

import android.location.Location
import android.os.Build

fun Location.isMockLocation(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // Mock location detection is restricted in Android 12+
        false
    } else {
        this.isFromMockProvider
    }
}
