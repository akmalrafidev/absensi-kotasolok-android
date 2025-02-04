package com.arafinsandbox.e_presensikotasolok.ui.attendance.qrscan_functionality

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceRequest
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QRCodeViewModel(private val context: Context) : ViewModel() {

    private val _qrCodeState = MutableStateFlow<QRCodeState>(QRCodeState.Idle)
    val qrCodeState: StateFlow<QRCodeState> = _qrCodeState

    fun fetchUserData(onUserFetched: (Int) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {

                // Retrieve token from SharedPreferences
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

    fun submitAttendance(
        qrCode: String,
        userLatLng: LatLng,
        deviceId: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _qrCodeState.value = QRCodeState.Loading

                // Retrieve token from SharedPreferences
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

                val response = RetrofitInstance.apiService.submitAttendance(attendanceData = request, token = "Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    val message = response.body()?.message ?: "Attendance submitted successfully."
                    Log.d("QRCodeViewModel", "Attendance submission successful: $message")
                    onSuccess(message)
                } else {
//                    val errorMessage = response.errorBody()?.string() ?: "Submission failed."
                    val errorMessage = "QR Code tidak valid! Silahkan scan ulang."
                    Log.e("QRCodeViewModel", "Attendance submission failed: ${errorMessage}")
                    onError(errorMessage)
                }
            } catch (e: Exception) {
                Log.e("QRCodeViewModel", "Error submitting attendance: ${e.message}")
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
