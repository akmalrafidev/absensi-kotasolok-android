package com.arafinsandbox.e_presensikotasolok.services

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.arafinsandbox.e_presensikotasolok.R // Make sure you have an icon in your drawables, e.g., ic_launcher
import com.arafinsandbox.e_presensikotasolok.data.api.ApiService
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.UpdateAttendanceStatusRequest
import com.arafinsandbox.e_presensikotasolok.receivers.GeofenceBroadcastReceiver
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.google.android.gms.common.GoogleApiAvailability
import kotlinx.coroutines.*
import java.util.concurrent.TimeUnit

class LocationService : Service() {

    private lateinit var geofencingClient: GeofencingClient
    private var geofencePendingIntent: PendingIntent? = null

    private var geofenceJob: Job? = null
    private var attendanceId: String? = null
    private var officeLat: Double = 0.0
    private var officeLong: Double = 0.0
    private var officeRadius: Float = 0f
    private var token: String? = null
    private var attendanceEntryTime: Long = 0L

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    companion object {
        const val CHANNEL_ID = "GeofenceServiceChannel"
        const val NOTIFICATION_ID = 123
        const val GEOFENCE_REQUEST_ID = "OFFICE_GEOFENCE"
        const val GEOFENCE_EXPIRATION_IN_MILLISECONDS: Long = Geofence.NEVER_EXPIRE

        const val ACTION_START_GEOFENCE_MONITORING = "START_GEOFENCE_MONITORING"
        const val EXTRA_ATTENDANCE_ID = "EXTRA_ATTENDANCE_ID"
        const val EXTRA_OFFICE_LAT = "EXTRA_OFFICE_LAT"
        const val EXTRA_OFFICE_LONG = "EXTRA_OFFICE_LONG"
        const val EXTRA_OFFICE_RADIUS = "EXTRA_OFFICE_RADIUS"
        const val EXTRA_AUTH_TOKEN = "EXTRA_AUTH_TOKEN"

        const val REQUIRED_STAY_DURATION_SECONDS = 5L
    }

    override fun onCreate() {
        super.onCreate()
        geofencingClient = LocationServices.getGeofencingClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("LocationService", "onStartCommand called with action: ${intent?.action}")

        // --- CRITICAL CHANGE: Handle GEOFENCE_TRANSITION directly on the main thread ---
        if (intent?.action == GeofenceBroadcastReceiver.ACTION_GEOFENCE_TRANSITION) {
            Log.d("LocationService", "Handling GEOFENCE_TRANSITION action directly in onStartCommand.")
            // It's crucial to ensure the service stays alive to process this.
            // If the service is started by the broadcast receiver while the app is in the background,
            // it needs to call startForeground() within a few seconds.
            // A simple notification is enough to keep it alive.
            val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Presensi Geofencing")
                .setContentText("Memproses transisi geofence...")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setOngoing(true) // Keep it ongoing while processing
                .build()
            startForeground(NOTIFICATION_ID, notification)

            handleGeofenceTransition(intent)
            // After handling, if no further long-running tasks are needed,
            // the service can stop itself or remain foreground if ongoing monitoring is desired.
            // For now, we'll let handleGeofenceTransition decide to stopSelf() or not.
            return START_STICKY // Return START_STICKY to indicate the service should be restarted if killed
        }
        // --- END CRITICAL CHANGE ---


        // For other actions (like START_GEOFENCE_MONITORING), proceed with coroutine launch
        serviceScope.launch {
            val currentContext: Context = this@LocationService

            var currentToken = intent?.getStringExtra(EXTRA_AUTH_TOKEN)
            if (currentToken.isNullOrEmpty()) {
                currentToken = SharedPreferencesHelper.getAccessToken(currentContext)
                Log.d("LocationService", "Token retrieved from SharedPreferences: ${currentToken != null}")
            }

            if (currentToken.isNullOrEmpty() || !TokenValidator.validateToken(currentContext)) {
                Log.e("LocationService", "Auth token is missing or invalid. Stopping service.")
                showNotification("Autentikasi Diperlukan", "Sesi Anda telah berakhir atau token tidak valid. Silakan masuk kembali.")
                stopSelf()
                return@launch
            }
            this@LocationService.token = currentToken

            // Check Google Play Services availability
            val googleApiAvailability = GoogleApiAvailability.getInstance()
            val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(currentContext)
            if (resultCode != com.google.android.gms.common.ConnectionResult.SUCCESS) {
                val errorMessage = googleApiAvailability.getErrorString(resultCode)
                Log.e("LocationService", "Google Play Services not available: $errorMessage")
                showNotification("Error Google Play Services", "Google Play Services tidak tersedia atau perlu diperbarui: $errorMessage")
                stopSelf()
                return@launch
            }

            if (intent?.action == ACTION_START_GEOFENCE_MONITORING) {
                attendanceId = intent.getStringExtra(EXTRA_ATTENDANCE_ID)
                officeLat = intent.getDoubleExtra(EXTRA_OFFICE_LAT, 0.0)
                officeLong = intent.getDoubleExtra(EXTRA_OFFICE_LONG, 0.0)
                officeRadius = intent.getFloatExtra(EXTRA_OFFICE_RADIUS, 100f)

                Log.d("LocationService", "Received extras for START_GEOFENCE_MONITORING: attendanceId=$attendanceId, officeLat=$officeLat, officeLong=$officeLong, officeRadius=$officeRadius")

                if (attendanceId.isNullOrEmpty() || officeLat == 0.0 || officeLong == 0.0 || officeRadius == 0f) {
                    Log.e("LocationService", "Missing or invalid geofence data. Stopping service. Final parsed values: Lat=$officeLat, Long=$officeLong, Radius=$officeRadius")
                    showNotification("Error Geofence", "Data lokasi kantor tidak lengkap atau tidak valid. Presensi dibatalkan.")
                    stopSelf()
                    return@launch
                }

                if (officeRadius < 100f) {
                    Log.w("LocationService", "Geofence radius is very small ($officeRadius m). Recommended minimum is 100m for reliability.")
                    showNotification("Peringatan Geofence", "Radius kantor terlalu kecil. Akurasi mungkin terpengaruh.")
                }

                val notification = NotificationCompat.Builder(currentContext, CHANNEL_ID)
                    .setContentTitle("Presensi Geofencing")
                    .setContentText("Memantau lokasi Anda untuk presensi...")
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setOngoing(true)
                    .build()

                startForeground(NOTIFICATION_ID, notification)

                startGeofenceMonitoring()
            } else {
                Log.d("LocationService", "Unknown action received in onStartCommand (within coroutine): ${intent?.action}")
            }
        }

        // Default return for cases not handled immediately (e.g., START_GEOFENCE_MONITORING)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        Log.d("LocationService", "onTaskRemoved: App was swiped away from recents.")
        stopGeofenceMonitoring()
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        Log.d("LocationService", "onDestroy: Service is being destroyed.")
        stopGeofenceMonitoring()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Geofence Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun startGeofenceMonitoring() {
        Log.d("LocationService", "Starting geofence monitoring.")

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e("LocationService", "ACCESS_FINE_LOCATION permission not granted. Cannot add geofences.")
            showNotification("Error Geofence", "Izin lokasi (Fine) tidak diberikan. Geofence tidak dapat dimulai.")
            stopSelf()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e("LocationService", "ACCESS_BACKGROUND_LOCATION permission not granted. Cannot add geofences.")
            showNotification("Error Geofence", "Izin lokasi (Background) tidak diberikan. Geofence tidak dapat dimulai. Harap berikan izin 'Izinkan setiap saat' di pengaturan aplikasi.")
            stopSelf()
            return
        }

        val geofence = Geofence.Builder()
            .setRequestId(GEOFENCE_REQUEST_ID)
            .setCircularRegion(officeLat, officeLong, officeRadius)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()

        val geofencingRequest = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        geofencePendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            Intent(this, GeofenceBroadcastReceiver::class.java).apply {
                action = GeofenceBroadcastReceiver.ACTION_GEOFENCE_TRANSITION
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent!!)
            .addOnSuccessListener {
                Log.d("LocationService", "Geofences added successfully.")
            }
            .addOnFailureListener { e ->
                Log.e("LocationService", "Failed to add geofences: ${e.message}", e)
                showNotification("Error Geofence", "Gagal menambahkan geofence: ${e.message}")
                stopSelf()
            }
    }

    private fun stopGeofenceMonitoring() {
        Log.d("LocationService", "Stopping geofence monitoring.")
        geofencePendingIntent?.let { pendingIntent ->
            geofencingClient.removeGeofences(pendingIntent)
                .addOnSuccessListener {
                    Log.d("LocationService", "Geofences removed successfully.")
                }
                .addOnFailureListener { e ->
                    Log.e("LocationService", "Failed to remove geofences: ${e.message}", e)
                }
        } ?: run {
            Log.w("LocationService", "geofencePendingIntent was not initialized, skipping removeGeofences.")
        }
        geofenceJob?.cancel()
        attendanceEntryTime = 0L
    }

    private fun handleGeofenceTransition(intent: Intent) {
        Log.d("LocationService", "handleGeofenceTransition started.")

        val geofencingEvent = com.google.android.gms.location.GeofencingEvent.fromIntent(intent)

        if (geofencingEvent == null) {
            Log.e("LocationService", "GeofencingEvent is null. Cannot process transition.")
            return
        }
        Log.d("LocationService", "GeofencingEvent object created.")

        if (geofencingEvent.hasError()) {
            val errorCode = geofencingEvent.errorCode
            Log.e("LocationService", "Geofence error: $errorCode. Event details: ${geofencingEvent.toString()}")
            return
        }
        Log.d("LocationService", "GeofencingEvent has no error.")

        val geofenceTransition = geofencingEvent.geofenceTransition
        val triggeringGeofences = geofencingEvent.triggeringGeofences

        Log.d("LocationService", "Geofence transition type: $geofenceTransition")
        Log.d("LocationService", "Triggering geofences count: ${triggeringGeofences?.size ?: 0}")
        triggeringGeofences?.forEach {
            Log.d("LocationService", "  Triggering geofence ID: ${it.requestId}")
        }

        if (triggeringGeofences != null && triggeringGeofences.any { it.requestId == GEOFENCE_REQUEST_ID }) {
            when (geofenceTransition) {
                Geofence.GEOFENCE_TRANSITION_ENTER -> {
                    Log.d("LocationService", "Entered geofence! Processing ENTER transition.")
                    attendanceEntryTime = System.currentTimeMillis()
                    serviceScope.launch { // Launch timer in coroutine
                        startAttendanceTimer()
                    }
                }
                Geofence.GEOFENCE_TRANSITION_EXIT -> {
                    Log.d("LocationService", "Exited geofence! Processing EXIT transition.")
                    geofenceJob?.cancel()
                    attendanceEntryTime = 0L
                    showNotification("Presensi Dibatalkan", "Anda meninggalkan area kantor. Status presensi tetap 'On Hold'.")
                    stopSelf()
                }
                else -> Log.d("LocationService", "Unknown or invalid geofence transition type: $geofenceTransition")
            }
        } else {
            Log.d("LocationService", "No triggering geofence with ID '$GEOFENCE_REQUEST_ID' found in event.")
        }
    }

    private suspend fun startAttendanceTimer() {
        geofenceJob?.cancel()
        geofenceJob = serviceScope.launch {
            Log.d("LocationService", "Starting attendance timer for ${REQUIRED_STAY_DURATION_SECONDS} seconds.")
            try {
                delay(TimeUnit.SECONDS.toMillis(REQUIRED_STAY_DURATION_SECONDS))

                Log.d("LocationService", "User stayed in geofence for ${REQUIRED_STAY_DURATION_SECONDS} seconds. Updating status.")
                updateAttendanceStatus("Hadir")
                showNotification("Presensi Berhasil!", "Status presensi Anda telah diubah menjadi 'Hadir'.")
                stopSelf()
            } catch (e: CancellationException) {
                Log.d("LocationService", "Attendance timer cancelled: ${e.message}")
            } catch (e: Exception) {
                Log.e("LocationService", "Error in attendance timer: ${e.message}", e)
                showNotification("Error Presensi", "Terjadi kesalahan saat memproses presensi.")
                stopSelf()
            }
        }
    }

    private suspend fun updateAttendanceStatus(status: String) {
        val attendanceIdToUpdate = attendanceId ?: run {
            Log.e("LocationService", "Attendance ID is null, cannot update status.")
            return
        }
        val authToken = token ?: run {
            Log.e("LocationService", "Auth token is null, cannot update status.")
            return
        }

        val apiService: ApiService = RetrofitInstance.apiService

        try {
            val request = UpdateAttendanceStatusRequest(attendanceIdToUpdate, status)
            val response = apiService.updateAttendanceStatus("Bearer $authToken", request)

            if (response.isSuccessful && response.body()?.success == true) {
                Log.d("LocationService", "Attendance status updated to '$status' successfully.")
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e("LocationService", "Failed to update attendance status: ${response.code()} - $errorBody")
            }
        } catch (e: Exception) {
            Log.e("LocationService", "API call failed: ${e.message}", e)
        }
    }

    private fun showNotification(title: String, message: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
