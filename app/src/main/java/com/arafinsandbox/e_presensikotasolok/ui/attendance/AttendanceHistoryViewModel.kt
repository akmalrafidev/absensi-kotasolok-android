package com.arafinsandbox.e_presensikotasolok.ui.attendance

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceHistoryItem
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AttendanceViewModel(private val context: Context) : ViewModel() {

    private val _attendanceState = MutableStateFlow<AttendanceState>(AttendanceState.Loading)
    val attendanceState: StateFlow<AttendanceState> = _attendanceState

    init {
        fetchAttendanceHistory()
    }

    fun fetchAttendanceHistory() {
        viewModelScope.launch {
            try {
                _attendanceState.value = AttendanceState.Loading

                // Retrieve token from SharedPreferences
                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("AttendanceViewModel", "No token found. Redirecting to login.")
                    _attendanceState.value = AttendanceState.Error("Unauthorized: No token found.")
                    return@launch
                }

                // Validate the token before making the API call
                val isTokenValid = TokenValidator.validateToken(context)
                if (!isTokenValid) {
                    Log.e("AttendanceViewModel", "Token is invalid. Redirecting to login.")
                    _attendanceState.value = AttendanceState.Error("Unauthorized: Token is invalid.")
                    return@launch
                }

                // Make the API call
                val response = RetrofitInstance.apiService.getAttendanceHistory("Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    _attendanceState.value = AttendanceState.Success((response.body()!!.userAttendanceHistoryData?.attendanceHistory ?: emptyList()) as List<AttendanceHistoryItem>)
                } else {
                    Log.e("AttendanceViewModel", "Failed to fetch attendance history: ${response.code()}")
                    _attendanceState.value = AttendanceState.Error("Failed to load data.")
                }

            } catch (e: Exception) {
                Log.e("AttendanceViewModel", "Error fetching attendance history. Please try again")
//                _attendanceState.value = AttendanceState.Error(e.message ?: "Unknown error")
                _attendanceState.value = AttendanceState.Error("Error fetching attendance history. Please try again")
            }
        }
    }
}

sealed class AttendanceState {
    object Loading : AttendanceState()
    data class Success(val data: List<AttendanceHistoryItem>) : AttendanceState()
    data class Error(val message: String) : AttendanceState()
}

class AttendanceViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AttendanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AttendanceViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
