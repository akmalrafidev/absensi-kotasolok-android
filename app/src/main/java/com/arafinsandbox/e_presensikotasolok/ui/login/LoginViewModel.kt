package com.arafinsandbox.e_presensikotasolok.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.arafinsandbox.e_presensikotasolok.data.api.LoginRequest
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.ErrorResponse
import com.arafinsandbox.e_presensikotasolok.data.model.LoginResponse
import com.arafinsandbox.e_presensikotasolok.data.repositories.UserRepository
import com.arafinsandbox.e_presensikotasolok.data.room_database.AppUserTokenDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.google.gson.Gson

class LoginViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> get() = _loginState


    fun login(nip: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val response = RetrofitInstance.apiService.login(LoginRequest(nip, password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        // Store the token in Room
                        userRepository.saveToken(body.data?.accessToken.orEmpty())
                        _loginState.value = LoginState.Success(body)
                    } else {
                        _loginState.value = LoginState.Error("Unknown error")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = Gson().fromJson(errorBody, ErrorResponse::class.java)
                    _loginState.value = LoginState.Error(errorResponse.errors.message)
                }
            } catch (e: Exception) {
                val message = when (e) {
                    is HttpException -> "Server error: ${e.message}"
                    else -> "Network error: ${e.message}"
                }
                _loginState.value = LoginState.Error(message)
            }
        }
    }
}


sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val data: LoginResponse) : LoginState()
    data class Error(val message: String?) : LoginState()
}
