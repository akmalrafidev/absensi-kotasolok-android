package com.arafinsandbox.e_presensikotasolok.utils

import android.content.Context

object AuthHelper {
    fun isUserAuthenticated(context: Context): Boolean {
        val token = SharedPreferencesHelper.getAccessToken(context)
        return !token.isNullOrEmpty()
    }
}
