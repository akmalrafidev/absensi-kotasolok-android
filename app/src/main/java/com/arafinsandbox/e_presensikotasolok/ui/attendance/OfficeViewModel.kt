package com.arafinsandbox.e_presensikotasolok.ui.attendance

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.ApiService
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceHistoryItem
import com.arafinsandbox.e_presensikotasolok.data.model.Office
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class OfficeUiState {
    object Loading : OfficeUiState()
    data class Success(val office: List<Office>) : OfficeUiState()
    data class Error(val message: String) : OfficeUiState()
}

class OfficeViewModel(private val context: Context) : ViewModel() {

    private val _officeState = MutableStateFlow<OfficeUiState>(OfficeUiState.Loading)
    val officeState: StateFlow<OfficeUiState> = _officeState

    init {
        fetchOfficeData()
    }

    fun fetchOfficeData() {
        viewModelScope.launch {
            try {
                _officeState.value = OfficeUiState.Loading

                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("OfficeViewModel", "No token found. Redirecting to login.")
                    _officeState.value = OfficeUiState.Error("Unauthorized: No token found.")
                    return@launch
                }

                val isTokenValid = TokenValidator.validateToken(context)
                if (!isTokenValid) {
                    Log.e("OfficeViewModel", "Token is invalid. Redirecting to login.")
                    _officeState.value = OfficeUiState.Error("Unauthorized: Token is invalid.")
                    return@launch
                }

                val response = RetrofitInstance.apiService.getUserOfficeData("Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    val offices = response.body()?.data ?: emptyList()
                    _officeState.value = OfficeUiState.Success(offices)
                } else {
                    Log.e("OfficeViewModel", "Failed to fetch office data: ${response.code()}")
                    _officeState.value = OfficeUiState.Error("Failed to load office data.")
                }
            } catch (e: Exception) {
                Log.e("OfficeViewModel", "Error fetching office data: ${e.localizedMessage}")
                _officeState.value = OfficeUiState.Error("Error fetching office data. Please try again.")
            }
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OfficeViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return OfficeViewModel(context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

typealias OfficeViewModelFactory = OfficeViewModel.Factory