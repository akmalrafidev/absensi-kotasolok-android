package com.arafinsandbox.e_presensikotasolok.data.api

import com.arafinsandbox.e_presensikotasolok.data.model.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response

data class LoginRequest(val user_nip: String, val user_password: String)
//data class LoginResponse(val success: Boolean, val message: String, val token: String?)

interface ApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}
