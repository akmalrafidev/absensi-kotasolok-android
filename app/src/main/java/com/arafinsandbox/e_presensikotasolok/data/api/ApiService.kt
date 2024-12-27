package com.arafinsandbox.e_presensikotasolok.data.api

import com.arafinsandbox.e_presensikotasolok.data.model.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

data class LoginRequest(val user_nip: String, val user_password: String)
//data class LoginResponse(val success: Boolean, val message: String, val token: String?)

interface ApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("validate-token")
    suspend fun validateToken(
        @Header("Authorization") token: String
    ): Response<Unit> // Expecting no JSON response if valid
}
