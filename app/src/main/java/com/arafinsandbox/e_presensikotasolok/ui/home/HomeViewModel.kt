package com.arafinsandbox.e_presensikotasolok.ui.home

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.HomeResponse
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val context: Context) : ViewModel() {

    private val _homeState = MutableStateFlow<HomeState>(HomeState.Loading)
    val homeState: StateFlow<HomeState> = _homeState

    fun fetchHomeData() {
        Log.d("HomeViewModel", "Entering the viewmodel...")
        viewModelScope.launch {
            try {
                Log.d("HomeViewModel", "Setting state to Loading")
                _homeState.value = HomeState.Loading

                // Retrieve token
                val token = SharedPreferencesHelper.getAccessToken(context)
                if (token.isNullOrEmpty()) {
                    Log.e("HomeViewModel", "No token found.")
                    _homeState.value = HomeState.Error("Unauthorized: No token found.")
                    return@launch
                }

                Log.d("HomeViewModel", "Token retrieved: $token")

                // Make API call
                val response = RetrofitInstance.apiService.getHomeData("Bearer $token")
                Log.d("HomeViewModel", "API call made: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val homeData = response.body()
                    Log.d("HomeViewModel", "Data fetched successfully: $homeData")
                    _homeState.value = HomeState.Success(homeData)
                } else {
                    Log.e("HomeViewModel", "API call failed: ${response.code()}, ${response.errorBody()?.string()}")
                    _homeState.value = HomeState.Error("Failed to fetch home data.")
                }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error: ${e.message}")
                _homeState.value = HomeState.Error(e.message ?: "Unknown error.")
            }
        }
    }
}


sealed class HomeState {
    object Loading : HomeState()
    data class Success(val data: HomeResponse?) : HomeState()
    data class Error(val message: String) : HomeState()
}

class HomeViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
