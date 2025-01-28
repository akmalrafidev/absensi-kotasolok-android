package com.arafinsandbox.e_presensikotasolok.ui.login

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arafinsandbox.e_presensikotasolok.data.api.LoginRequest
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.LoginResponse
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {


        private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
        val loginState: StateFlow<LoginState> get() = _loginState

        fun login(context: Context, nip: String, password: String) {
            viewModelScope.launch {
                _loginState.value = LoginState.Loading
                try {
                    val response = RetrofitInstance.apiService.login(LoginRequest(nip, password))
                    if (response.isSuccessful && response.body()?.loginResponseData != null) {
                        val token = response.body()?.loginResponseData?.accessToken ?: ""
                        SharedPreferencesHelper.saveAccessToken(context, token)
                        _loginState.value = LoginState.Success(response.body()!!)
                    } else {
                        _loginState.value = LoginState.Error("NIP atau Password tidak sesuai. Silahkan coba lagi.")
                    }
                } catch (e: Exception) {
                    _loginState.value = LoginState.Error(e.message ?: "Network error")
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
