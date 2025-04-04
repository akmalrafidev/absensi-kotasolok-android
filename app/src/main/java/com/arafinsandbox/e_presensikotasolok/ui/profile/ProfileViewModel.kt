package com.arafinsandbox.e_presensikotasolok.ui.profile

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.UserDataFromResponse
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val context: Context) : ViewModel() {

    // StateFlow to manage profile state
    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val profileState: StateFlow<ProfileState> = _profileState

    private var retryAction: (() -> Unit)? = null

    /**
     * Fetches the user profile data from the API.
     */
    fun fetchUserProfile() {
        retryAction = { fetchUserProfile() } // Set the retry action
        viewModelScope.launch {
            try {
                _profileState.value = ProfileState.Loading

                // Retrieve token from SharedPreferences
                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("ProfileViewModel", "No token found.")
                    _profileState.value = ProfileState.Error("Unauthorized: No token found.")
                    return@launch
                }

                // Validate the token
                val isTokenValid = TokenValidator.validateToken(context)
                if (!isTokenValid) {
                    Log.e("ProfileViewModel", "Invalid token.")
                    _profileState.value = ProfileState.Error("Unauthorized: Invalid token.")
                    return@launch
                }

                // Make the API call
                val response = RetrofitInstance.apiService.getUserData("Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    val userData = response.body()!!.userDataFromResponse
                    _profileState.value = ProfileState.Success(userData)
                } else {
                    Log.e("ProfileViewModel", "API call failed: ${response.code()}")
                    _profileState.value = ProfileState.Error("Failed to load profile data.")
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error: ${e.message}")
                _profileState.value = ProfileState.Error(e.message ?: "Unknown error.")
            }
        }
    }

    fun logout(onLogoutSuccess: () -> Unit, onLogoutError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                // Retrieve token
                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("ProfileViewModel", "No token found.")
                    onLogoutError("No token found. Please log in again.")
                    return@launch
                }

                // Call the logout API
                val response = RetrofitInstance.apiService.userLogout("Bearer $token")
                if (response.isSuccessful && response.body()?.status == "Success") {
                    // Clear SharedPreferences
                    SharedPreferencesHelper.clearAccessToken(context)

                    // Notify success
                    onLogoutSuccess()
                } else {
                    val errorMessage = response.body()?.message ?: "Logout failed."
                    Log.e("ProfileViewModel", "Logout failed: $errorMessage")
                    onLogoutError(errorMessage)
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error: ${e.message}")
                onLogoutError(e.message ?: "An unknown error occurred.")
            }
        }
    }


    /**
     * Retries the last failed action.
     */
    fun retry() {
        retryAction?.invoke()
    }
}

// ProfileState to manage screen states
sealed class ProfileState {
    object Loading : ProfileState()
    data class Success(val data: UserDataFromResponse?) : ProfileState()
    data class Error(val message: String) : ProfileState()
}

class ProfileViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

