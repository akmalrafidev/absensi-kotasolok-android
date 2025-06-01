package com.arafinsandbox.e_presensikotasolok.ui.attendance.qrscan_functionality

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceRequest
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceResponse
import com.arafinsandbox.e_presensikotasolok.data.model.Office
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.google.android.gms.maps.model.LatLng
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// NEW/UPDATED: Data class for the nested 'data' object in the API response
data class AttendanceData(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("qr_code_id") val qrCodeId: Int,
    @SerializedName("leave_history_id") val leaveHistoryId: Int?,
    @SerializedName("attendance_entry_status") val attendanceEntryStatus: String,
    @SerializedName("attendance_exit_status") val attendanceExitStatus: String?,
    @SerializedName("attendance_entry_description") val attendanceEntryDescription: String?,
    @SerializedName("attendance_exit_description") val attendanceExitDescription: String?,
    @SerializedName("attendance_is_work_outside") val attendanceIsWorkOutside: Boolean,
    @SerializedName("attendance_entry_time") val attendanceEntryTime: String,
    @SerializedName("attendance_exit_time") val attendanceExitTime: String?,
    @SerializedName("attendance_entry_lat_record") val attendanceEntryLatRecord: String,
    @SerializedName("attendance_exit_lat_record") val attendanceExitLatRecord: String?,
    @SerializedName("attendance_entry_long_record") val attendanceEntryLongRecord: String,
    @SerializedName("attendance_exit_long_record") val attendanceExitLongRecord: String?,
    @SerializedName("attendance_file_evidence") val attendanceFileEvidence: String?,
    @SerializedName("attendance_approved_by") val attendanceApprovedBy: String,
    @SerializedName("attendance_encrypted_device_id") val attendanceEncryptedDeviceId: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("attendance_id") val attendanceId: Int // This is the ID we need!
)

// UPDATED: Main response data class to include the nested 'data' object
data class AttendanceResponse(
    val status: Int, // Status code from JSON
    val message: String,
    val data: AttendanceData? // Now includes the nested data object
)

class QRCodeViewModel(private val context: Context) : ViewModel() {

    private val _qrCodeState = MutableStateFlow<QRCodeState>(QRCodeState.Idle)
    val qrCodeState: StateFlow<QRCodeState> = _qrCodeState

    fun fetchUserData(onUserFetched: (Int) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("AttendanceViewModel", "No token found. Redirecting to login.")
                    _qrCodeState.value = QRCodeState.Error("Unauthorized: No token found.")
                    return@launch
                }

                val response = RetrofitInstance.apiService.getUserData("Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    val userId = response.body()?.userDataFromResponse?.userId
                    if (userId != null) {
                        Log.d("QRCodeViewModel", "User ID fetched: $userId")
                        onUserFetched(userId)
                    } else {
                        onError("User ID not found.")
                    }
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "Unknown error"
                    onError(errorMessage)
                }
            } catch (e: Exception) {
                Log.e("QRCodeViewModel", "Error fetching user data: ${e.message}")
                onError(e.message ?: "An unknown error occurred")
            }
        }
    }

    suspend fun getOfficeData(token: String): Office? {
        return try {
            val response = RetrofitInstance.apiService.getUserOfficeData("Bearer $token")
            if (response.isSuccessful && response.body()?.success == true) {
                response.body()?.data?.firstOrNull()
            } else {
                Log.e("QRScanViewModel", "Failed to get office data: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("QRScanViewModel", "Error getting office data: ${e.message}", e)
            null
        }
    }

    fun submitAttendance(
        qrCode: String,
        userLatLng: LatLng,
        deviceId: String,
        // Now it's (String, String) -> Unit again, as attendanceId is available
        onSuccess: (String, String) -> Unit, // attendanceId is now available from response
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _qrCodeState.value = QRCodeState.Loading

                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("QRCodeViewModel", "No token found. Redirecting to login.")
                    _qrCodeState.value = QRCodeState.Error("Unauthorized: No token found.")
                    return@launch
                }

                Log.e("TOKENQR", token)

                val currentTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val request = AttendanceRequest(
                    qr_code_unique_id = qrCode,
                    attendance_entry_time = currentTime,
                    attendance_entry_lat_record = userLatLng.latitude.toString(),
                    attendance_entry_long_record = userLatLng.longitude.toString(),
                    attendance_encrypted_device_id = deviceId
                )

                Log.d("QRCode Request Data", request.toString())

                // Retrofit service should now return Response<AttendanceResponse> with nested data
                val response = RetrofitInstance.apiService.submitAttendance(attendanceData = request, token = "Bearer $token")

                if (response.isSuccessful && response.body() != null) {
                    val responseBody = response.body() as AttendanceResponse // Correctly cast to our new AttendanceResponse

                    val message = responseBody.message ?: "Presensi berhasil!"
                    // CORRECTED: Extract attendanceId from the nested data object
                    val attendanceId = responseBody.data?.attendanceId?.toString() // Convert Int to String
                        ?: throw IllegalStateException("Attendance ID not found in response data.")

                    Log.d("QRCodeViewModel", "Attendance submission successful: $message, ID: $attendanceId")
                    onSuccess(message, attendanceId) // Pass both message and attendanceId
                } else {
                    val errorJson = response.errorBody()?.string()
                    val errorMessage = try {
                        JSONObject(errorJson).optString("message", "QR Code sudah tidak berlaku.")
                    } catch (e: Exception) {
                        "An error occurred: ${errorJson ?: "Unknown error"}"
                    }
                    onError(errorMessage)
                }
            } catch (e: Exception) {
                Log.e("QRCodeViewModel", "Error submitting attendance: ${e.message}")
                _qrCodeState.value = QRCodeState.Error(e.message ?: "An unknown error occurred")
                onError(e.message ?: "An unknown error occurred")
            }
        }
    }
}

sealed class QRCodeState {
    object Idle : QRCodeState()
    object Loading : QRCodeState()
    data class Success(val message: String) : QRCodeState()
    data class Error(val error: String) : QRCodeState()
}


class QRCodeViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QRCodeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QRCodeViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
