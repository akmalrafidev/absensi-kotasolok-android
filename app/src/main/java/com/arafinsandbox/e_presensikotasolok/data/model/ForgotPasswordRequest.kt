package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class ForgotPasswordRequest(
    @SerializedName("user_nip") val userNip: String,
    @SerializedName("email") val email: String
)

data class ForgotPasswordResponse(
//    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String
)

