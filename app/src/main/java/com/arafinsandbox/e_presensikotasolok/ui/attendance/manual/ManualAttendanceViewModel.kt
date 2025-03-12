package com.arafinsandbox.e_presensikotasolok.ui.attendance.manual

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.ui.attendance.CheckoutViewModel
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONException
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ManualAttendanceViewModel(private val context: Context) : ViewModel() {

    private val _submissionState = MutableStateFlow<SubmissionState>(SubmissionState.Idle)
    val submissionState: StateFlow<SubmissionState> = _submissionState

    @RequiresApi(Build.VERSION_CODES.CUPCAKE)
    fun submitManualAttendance(
        userLatLng: LatLng,
        file: MultipartBody.Part,
        description: String,
        isWorkOutside: Int,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _submissionState.value = SubmissionState.Loading

                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    _submissionState.value =
                        SubmissionState.Error("Token is missing. Please log in again.")
                    return@launch
                }

                val currentTime =
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                val request = mapOf(
                    "attendance_entry_status" to RequestBody.create(
                        "text/plain".toMediaTypeOrNull(),
                        "On Hold"
                    ),
                    "attendance_entry_description" to RequestBody.create(
                        "text/plain".toMediaTypeOrNull(),
                        description
                    ),
                    "attendance_is_work_outside" to RequestBody.create(
                        "text/plain".toMediaTypeOrNull(),
                        isWorkOutside.toString()
                    ),
                    "attendance_entry_time" to RequestBody.create(
                        "text/plain".toMediaTypeOrNull(),
                        currentTime
                    ),
                    "attendance_entry_lat_record" to RequestBody.create(
                        "text/plain".toMediaTypeOrNull(),
                        userLatLng.latitude.toString()
                    ),
                    "attendance_entry_long_record" to RequestBody.create(
                        "text/plain".toMediaTypeOrNull(),
                        userLatLng.longitude.toString()
                    ),
                    "attendance_encrypted_device_id" to RequestBody.create(
                        "text/plain".toMediaTypeOrNull(),
                        Settings.Secure.getString(
                            context.contentResolver,
                            Settings.Secure.ANDROID_ID
                        )
                    )
                )

                val response = RetrofitInstance.apiService.submitManualAttendance(
                    token = "Bearer $token",
                    entryStatus = request["attendance_entry_status"]!!,
                    entryDescription = request["attendance_entry_description"]!!,
                    entryTime = request["attendance_entry_time"]!!,
                    isWorkOutside = request["attendance_is_work_outside"]!!,
                    entryLat = request["attendance_entry_lat_record"]!!,
                    entryLong = request["attendance_entry_long_record"]!!,
                    approvedBy = null,
                    deviceId = request["attendance_encrypted_device_id"]!!,
                    file = file
                )

                Log.d("RESPONSE MANUAL", response.toString())

                if (response.isSuccessful && response.body() != null) {
                    val message = response.body()?.message ?: "Submission successful!"
                    _submissionState.value = SubmissionState.Success(message)
                    onSuccess(message)
                } else {
                    val errorMessage = parseErrorResponse(response.errorBody()?.string())
                    _submissionState.value = SubmissionState.Error(errorMessage)
                    onError(errorMessage)
                }
            } catch (e: Exception) {
                Log.e("ManualAttendViewModel", "Error: ${e.message}")
                _submissionState.value =
                    SubmissionState.Error(e.message ?: "An unknown error occurred.")
                onError(e.message ?: "An unknown error occurred.")
            }
        }
    }

    private fun parseErrorResponse(errorBody: String?): String {
        return try {
            val jsonObject = JSONObject(errorBody ?: "{}")
            val errors = jsonObject.optJSONArray("errors")
            if (errors != null && errors.length() > 0) {
                val firstError = errors.getJSONObject(0).optString("message", "Unknown error")
                firstError
            } else {
                "Unknown error occurred."
            }
        } catch (e: JSONException) {
            "Failed to parse error response."
        }
    }
}

sealed class SubmissionState {
    object Idle : SubmissionState()
    object Loading : SubmissionState()
    data class Success(val message: String) : SubmissionState()
    data class Error(val error: String) : SubmissionState()
}

class ManualAttendanceViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ManualAttendanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ManualAttendanceViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

