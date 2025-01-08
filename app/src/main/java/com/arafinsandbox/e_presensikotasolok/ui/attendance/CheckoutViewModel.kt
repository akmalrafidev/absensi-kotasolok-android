package com.arafinsandbox.e_presensikotasolok.ui.attendance

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.CheckoutAttendanceRequest
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckoutViewModel(private val context: Context) : ViewModel() {

    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState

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
                _checkoutState.value = CheckoutState.Loading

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
}

sealed class CheckoutState {
    object Idle : CheckoutState()
    object Loading : CheckoutState()
    data class Success(val message: String) : CheckoutState()
    data class Error(val error: String) : CheckoutState()
}

class CheckoutViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CheckoutViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CheckoutViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

