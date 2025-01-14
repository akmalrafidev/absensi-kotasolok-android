package com.arafinsandbox.e_presensikotasolok.ui.forgotpassword

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.ForgotPasswordRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONException
import org.json.JSONObject

class ForgotPasswordViewModel(private val context: Context) : ViewModel() {

    private val _forgotPasswordState = MutableStateFlow<ForgotPasswordState>(ForgotPasswordState.Idle)
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState

    fun submitForgotPasswordRequest(
        userNip: String,
        email: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _forgotPasswordState.value = ForgotPasswordState.Loading

                val request = ForgotPasswordRequest(userNip, email)
                val response = RetrofitInstance.apiService.forgotPassword(request)

                if (response.isSuccessful && response.body() != null) {
                    val message = response.body()?.message ?: "Reset email sent successfully."
                    _forgotPasswordState.value = ForgotPasswordState.Success(message)
                    onSuccess(message)
                } else {
                    val errorMessage = parseErrorResponse(response.errorBody()?.string())
                    _forgotPasswordState.value = ForgotPasswordState.Error(errorMessage)
                    onError(errorMessage)
                }
            } catch (e: Exception) {
                Log.e("ForgotPasswordViewModel", "Error: ${e.message}")
                _forgotPasswordState.value = ForgotPasswordState.Error(e.message ?: "An unknown error occurred.")
                onError(e.message ?: "An unknown error occurred.")
            }
        }
    }

}

sealed class ForgotPasswordState {
    object Idle : ForgotPasswordState()
    object Loading : ForgotPasswordState()
    data class Success(val message: String) : ForgotPasswordState()
    data class Error(val error: String) : ForgotPasswordState()
}

private fun parseErrorResponse(errorBody: String?): String {
    return try {
        val jsonObject = JSONObject(errorBody ?: "{}")
        // Check for the "message" field directly
        jsonObject.optString("message", "Unknown error occurred.")
    } catch (e: JSONException) {
        "Failed to parse error response."
    }
}


class ForgotPasswordViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ForgotPasswordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ForgotPasswordViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
