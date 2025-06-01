package com.arafinsandbox.e_presensikotasolok.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.arafinsandbox.e_presensikotasolok.services.LocationService

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_GEOFENCE_TRANSITION = "com.arafinsandbox.e_presensikotasolok.GEOFENCE_TRANSITION"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        try {
            Log.d("GeofenceReceiver", "onReceive called with action: ${intent?.action}")

            if (intent?.action == ACTION_GEOFENCE_TRANSITION) {
                Log.d("GeofenceReceiver", "Received geofence transition broadcast.")

                context?.let {
                    val serviceIntent = Intent(it, LocationService::class.java).apply {
                        action = ACTION_GEOFENCE_TRANSITION
                        // Ensure all extras are passed from the geofence event
                        putExtras(intent.extras ?: return) // 'return' here exits the 'let' block, not the whole onReceive
                    }

                    try {
                        // IMPORTANT: Use startForegroundService here for Android 8.0+
                        ContextCompat.startForegroundService(it, serviceIntent)
                        // THIS IS THE LOG THAT MUST APPEAR AFTER THE PREVIOUS ONE
                        Log.d("GeofenceReceiver", "Called startForegroundService for LocationService with action: ${serviceIntent.action}")
                    } catch (e: Exception) {
                        // Catch any exception that might occur when trying to start the service
                        Log.e("GeofenceReceiver", "Failed to start LocationService from BroadcastReceiver: ${e.message}", e)
                        // Optionally, show a notification to the user about the failure
                        // You might need to handle this in a way that doesn't require a foreground service to show a notification
                        // For example, by using NotificationManager directly if the app process is still alive.
                    }
                } ?: run {
                    // Added a log if context is unexpectedly null
                    Log.e("GeofenceReceiver", "Context is null in onReceive, cannot start service.")
                }
            } else {
                Log.d("GeofenceReceiver", "Received unknown action: ${intent?.action}")
            }
        } catch (e: Exception) {
            // Catch any unexpected exceptions that might occur within the onReceive method itself
            Log.e("GeofenceReceiver", "Unhandled exception in onReceive: ${e.message}", e)
        }
    }
}
