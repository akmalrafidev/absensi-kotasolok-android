package com.arafinsandbox.e_presensikotasolok.ui.leave_history

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.LeaveRequest
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LeaveSubmissionViewModel(private val context: Context) : ViewModel() {

    private val _submissionState = MutableStateFlow<SubmissionState>(SubmissionState.Idle)
    val submissionState: StateFlow<SubmissionState> = _submissionState

    fun submitLeaveRequest(leaveRequest: LeaveRequest) {
        viewModelScope.launch {
            try {
                _submissionState.value = SubmissionState.Loading

                // Retrieve token
                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    _submissionState.value = SubmissionState.Error("Unauthorized: No token found.")
                    return@launch
                }

                // Call API
                val response = RetrofitInstance.apiService.submitLeaveRequest("Bearer $token", leaveRequest)
                if (response.isSuccessful && response.body() != null) {
                    val responseBody = response.body()
                    if (responseBody?.error.isNullOrEmpty()) {
                        _submissionState.value = SubmissionState.Success(responseBody?.message ?: "Leave request submitted successfully.")
                    } else {
                        if (responseBody != null) {
                            _submissionState.value = SubmissionState.Error(responseBody.error!!)
                        }
                    }
                } else {
                    Log.e("ReponseSubmission Unsuccess", response.body().toString())
                    _submissionState.value = SubmissionState.Error("Pengajuan gagal. Pastikan hari cuti Anda valid dan tidak lebih.")
                }
            } catch (e: Exception) {
                _submissionState.value = SubmissionState.Error(e.message ?: "Unknown error.")
            }
        }
    }

    fun resetSubmissionState() {
        _submissionState.value = SubmissionState.Idle
    }
}


sealed class SubmissionState {
    object Idle : SubmissionState()
    object Loading : SubmissionState()
    data class Success(val message: String) : SubmissionState()
    data class Error(val error: String) : SubmissionState()
}

class LeaveSubmissionViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LeaveSubmissionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LeaveSubmissionViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
