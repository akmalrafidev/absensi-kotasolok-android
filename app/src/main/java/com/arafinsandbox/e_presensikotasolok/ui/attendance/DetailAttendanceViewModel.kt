package com.arafinsandbox.e_presensikotasolok.ui.attendance

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.DetailUserAttendanceData
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper

class DetailAttendanceViewModel(private val context: Context) : ViewModel() {

    private val _attendanceDetailState =
        MutableStateFlow<AttendanceDetailState>(AttendanceDetailState.Loading)
    val attendanceDetailState: StateFlow<AttendanceDetailState> = _attendanceDetailState

    private var retryAction: (() -> Unit)? = null

    fun fetchAttendanceDetail(attendanceId: Int) {
        retryAction = { fetchAttendanceDetail(attendanceId) } // Set retry action
        viewModelScope.launch {
            try {
                _attendanceDetailState.value = AttendanceDetailState.Loading

                // Retrieve token
                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    _attendanceDetailState.value = AttendanceDetailState.Error("Unauthorized: No token found.")
                    return@launch
                }

                // Validate the token
                val isTokenValid = TokenValidator.validateToken(context)
                if (!isTokenValid) {
                    _attendanceDetailState.value = AttendanceDetailState.Error("Unauthorized: Invalid token.")
                    return@launch
                }

                // Make API call
                val response = RetrofitInstance.apiService.getAttendanceDetail(attendanceId, "Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    _attendanceDetailState.value =
                        AttendanceDetailState.Success(response.body()!!.detailUserAttendanceData)
                } else {
                    _attendanceDetailState.value = AttendanceDetailState.Error("Failed to fetch attendance details.")
                }
            } catch (e: Exception) {
                _attendanceDetailState.value = AttendanceDetailState.Error(e.message ?: "Unknown error.")
            }
        }
    }

    fun retry() {
        retryAction?.invoke() // Trigger the retry action
    }
}

sealed class AttendanceDetailState {
    object Loading : AttendanceDetailState()
    data class Success(val data: DetailUserAttendanceData?) : AttendanceDetailState()
    data class Error(val message: String) : AttendanceDetailState()
}

class DetailAttendanceViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetailAttendanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DetailAttendanceViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
