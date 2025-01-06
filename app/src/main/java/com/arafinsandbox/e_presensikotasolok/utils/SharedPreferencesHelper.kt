package com.arafinsandbox.e_presensikotasolok.utils

import android.content.Context
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

object SharedPreferencesHelper {

    private const val PREF_NAME = "user_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"

    private fun getPreferences(context: Context) =
        EncryptedSharedPreferences.create(
            PREF_NAME,
            MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

    fun saveAccessToken(context: Context, token: String) {
        val prefs = getPreferences(context)
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply()
    }

    fun getAccessToken(context: Context): String? {
        val prefs = getPreferences(context)

        Log.d("SharedPreferencesHelper", "Access token retrieved: $prefs")
        return prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    fun clearAccessToken(context: Context) {
        val prefs = getPreferences(context)
        prefs.edit().remove(KEY_ACCESS_TOKEN).apply()
    }
}
