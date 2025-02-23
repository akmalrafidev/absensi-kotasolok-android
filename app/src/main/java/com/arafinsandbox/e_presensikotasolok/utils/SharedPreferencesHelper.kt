package com.arafinsandbox.e_presensikotasolok.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import javax.crypto.AEADBadTagException

object SharedPreferencesHelper {

    private const val PREF_NAME = "user_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"

    private fun getPreferences(context: Context): SharedPreferences {
        return try {
            EncryptedSharedPreferences.create(
                PREF_NAME,
                MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
                context,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            Log.e("SharedPreferencesHelper", "Failed to initialize EncryptedSharedPreferences. Resetting.", e)
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply()
            throw e
        }
    }

    fun saveAccessToken(context: Context, token: String) {
        val prefs = getPreferences(context)
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply()
    }

    fun getAccessToken(context: Context): String? {
        return try {
            val prefs = getPreferences(context)
            prefs.getString(KEY_ACCESS_TOKEN, null)
        } catch (e: AEADBadTagException) {
            Log.e("SharedPreferencesHelper", "Corrupted data detected! Clearing SharedPreferences.", e)
            clearAccessToken(context)
            null
        } catch (e: Exception) {
            Log.e("SharedPreferencesHelper", "Unexpected error reading SharedPreferences", e)
            null
        }
    }

    fun clearAccessToken(context: Context) {
        val prefs = getPreferences(context)
        prefs.edit().remove(KEY_ACCESS_TOKEN).apply()
    }

    /**
     * Resets encrypted preferences on the first launch or if data is corrupted.
     */
    fun resetOnFirstLaunch(context: Context) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("first_launch_done", false)) {
            Log.w("SharedPreferencesHelper", "First launch detected! Resetting EncryptedSharedPreferences.")
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply()
            prefs.edit().putBoolean("first_launch_done", true).apply()
        }
    }
}
