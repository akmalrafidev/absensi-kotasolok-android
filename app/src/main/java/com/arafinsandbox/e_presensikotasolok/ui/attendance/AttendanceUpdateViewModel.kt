package com.arafinsandbox.e_presensikotasolok.ui.attendance

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.CheckoutAttendanceRequest
import com.arafinsandbox.e_presensikotasolok.data.model.UpdateAttendanceStatusRequest
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.google.android.gms.maps.model.LatLng
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttendanceUpdateViewModel(private val context: Context) : ViewModel() {

    private val _attendanceUpdateViewModelState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val attendanceUpdateViewModelState: StateFlow<CheckoutState> = _attendanceUpdateViewModelState

    fun submitCheckout(
        userLatLng: LatLng,
        exitDescription: String?,
        logbookRating: Int,
        logbookDescription: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _attendanceUpdateViewModelState.value = CheckoutState.Loading

                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    onError("Token is missing. Please log in again.")
                    return@launch
                }

                val currentTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(
                    Date()
                )
                val request = CheckoutAttendanceRequest(
                    exitTime = currentTime,
                    exitLat = userLatLng.latitude.toString(),
                    exitLong = userLatLng.longitude.toString(),
                    exitDescription = exitDescription,
                    logbookRating = logbookRating,
                    logbookDescription = logbookDescription
                )

                val response = RetrofitInstance.apiService.submitCheckoutAttendance(request, "Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    val message = response.body()?.message ?: "Check-out successful!"
                    onSuccess(message)
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error occurred."
                    onError(errorBody)
                }
            } catch (e: Exception) {
                Log.e("CheckoutViewModel", "Error: ${e.message}")
                onError(e.message ?: "An unknown error occurred.")
            }
        }
    }

    /**
     * Updates the status and description of an existing attendance record.
     * This function is designed to be reusable for partial updates.
     *
     * @param attendanceId The ID of the attendance record to update.
     * @param status The new status (e.g., "On Time", "On Hold").
     * @param description A descriptive message (e.g., "Pegawai ke luar area lokasi kantor"). Can be null.
     */
    fun updateAttendanceStatus(attendanceId: String, status: String, description: String? = null) {
        viewModelScope.launch {
            try {
                Log.d("AttendanceUpdateViewModel", "Attempting to update attendance ID: $attendanceId")
                Log.d("AttendanceUpdateViewModel", "New Status: $status, Description: $description")

                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("AttendanceUpdateViewModel", "No token found for attendance update.")
                    _attendanceUpdateViewModelState.value = CheckoutState.Error("Token is missing for update.")
                    return@launch
                }

                // Create the request body, including attendance_id and status as required by Laravel backend
                val request = UpdateAttendanceStatusRequest(
                    attendanceId = attendanceId,
                    status = status,
                    description = if (description != null) description else "Tidak ada deskripsi tertera"
                )

                // TODO: Ensure your Retrofit ApiService has a method like this:
                // @POST("attendance/update-status") // Or @PUT, @PATCH, depending on your API design
                // suspend fun updateAttendanceStatus(@Header("Authorization") token: String, @Body request: UpdateAttendanceStatusRequest): Response<ApiResponse>
                //
                // The Laravel backend provided expects a POST request to a route like /api/attendance/update-status
                val response = RetrofitInstance.apiService.updateAttendanceStatus("Bearer $token", request)

                if (response.isSuccessful && response.body() != null) {
                    val message = response.body()?.message ?: "Attendance status updated successfully."
                    Log.d("AttendanceUpdateViewModel", "Attendance ID $attendanceId updated successfully: $message")
                    _attendanceUpdateViewModelState.value = CheckoutState.Success(message)
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Failed to update attendance."
                    Log.e("AttendanceUpdateViewModel", "Failed to update attendance ID $attendanceId: ${response.code()} - $errorBody")
                    _attendanceUpdateViewModelState.value = CheckoutState.Error(errorBody)
                }

            } catch (e: Exception) {
                Log.e("AttendanceUpdateViewModel", "Error updating attendance status: ${e.localizedMessage}")
                _attendanceUpdateViewModelState.value = CheckoutState.Error(e.localizedMessage ?: "An unknown error occurred during update.")
            }
        }
    }
}

sealed class CheckoutState {
    object Idle : CheckoutState()
    object Loading : CheckoutState()
    data class Success(val message: String) : CheckoutState()
    data class Error(val error: String) : CheckoutState()
}

class AttendanceUpdateViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AttendanceUpdateViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AttendanceUpdateViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

