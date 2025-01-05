package com.arafinsandbox.e_presensikotasolok.ui.leave_history

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.LeaveHistoriesItem
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LeaveViewModel(private val context: Context) : ViewModel() {

    private val _leaveState = MutableStateFlow<LeaveState>(LeaveState.Loading)
    val leaveState: StateFlow<LeaveState> = _leaveState


    fun fetchLeaveData() {
        viewModelScope.launch {
            try {
                Log.d("LeaveViewModel", "Setting state to Loading")
                _leaveState.value = LeaveState.Loading

                // Retrieve token
                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("LeaveViewModel", "No token found.")
                    _leaveState.value = LeaveState.Error("Unauthorized: No token found.")
                    return@launch
                }

                Log.d("LeaveViewModel", "Token retrieved: $token")

                // Make API call
                val response = RetrofitInstance.apiService.getUserLeaveData("Bearer $token")
                Log.d("LeaveViewModel", "API call made: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()?.leaveData?.leaveHistories ?: emptyList()
                    Log.d("LeaveViewModel", "Data fetched successfully: $data")
                    _leaveState.value = LeaveState.Success(data.filterNotNull())
                } else {
                    Log.e("LeaveViewModel", "API call failed: ${response.code()}, ${response.errorBody()?.string()}")
                    _leaveState.value = LeaveState.Error("Failed to fetch leave data.")
                }
            } catch (e: Exception) {
                Log.e("LeaveViewModel", "Exception: ${e.message}")
                _leaveState.value = LeaveState.Error(e.message ?: "Unknown error.")
            }
        }
    }




}

sealed class LeaveState {
    object Loading : LeaveState()
    data class Success(val data: List<LeaveHistoriesItem>) : LeaveState()
    data class Error(val message: String) : LeaveState()
}

class LeaveViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LeaveViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LeaveViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
