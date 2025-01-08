package com.arafinsandbox.e_presensikotasolok.data.api

import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceRequest
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceResponse
import com.arafinsandbox.e_presensikotasolok.data.model.CheckoutAttendanceRequest
import com.arafinsandbox.e_presensikotasolok.data.model.DetailUserAttendanceHistoryResponse
import com.arafinsandbox.e_presensikotasolok.data.model.GenericResponse
import com.arafinsandbox.e_presensikotasolok.data.model.HomeResponse
import com.arafinsandbox.e_presensikotasolok.data.model.LeaveRequest
import com.arafinsandbox.e_presensikotasolok.data.model.LoginResponse
import com.arafinsandbox.e_presensikotasolok.data.model.LogoutResponse
import com.arafinsandbox.e_presensikotasolok.data.model.UserAttendanceHistoryResponse
import com.arafinsandbox.e_presensikotasolok.data.model.UserDataResponse
import com.arafinsandbox.e_presensikotasolok.data.model.UserLeaveDataResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

data class LoginRequest(val user_nip: String, val user_password: String)
//data class LoginResponse(val success: Boolean, val message: String, val token: String?)

interface ApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("attendance/get-attendance-today")
    suspend fun getHomeData(
        @Header("Authorization") token: String
    ): Response<HomeResponse>

    @POST("attendance")
    suspend fun submitAttendance(
        @Body attendanceData: AttendanceRequest,
        @Header("Authorization") token: String
    ): Response<AttendanceResponse>

    @POST("attendance/check-out")
    suspend fun submitCheckoutAttendance(
        @Body checkoutData: CheckoutAttendanceRequest,
        @Header("Authorization") token: String
    ): Response<AttendanceResponse>



    @GET("user-attendance-history")
    suspend fun getAttendanceHistory(
        @Header("Authorization") token: String // Pass token in Authorization header
    ): Response<UserAttendanceHistoryResponse>

    @GET("attendance-history-by-id/{attendanceId}")
    suspend fun getAttendanceDetail(
        @Path("attendanceId") attendanceId: Int,
        @Header("Authorization") token: String // Add Authorization header
    ): Response<DetailUserAttendanceHistoryResponse>

    @GET("leave/user-history-mobile")
    suspend fun getUserLeaveData(
        @Header("Authorization") token: String // Add Authorization header
    ): Response<UserLeaveDataResponse>

    @POST("leave/request")
    suspend fun submitLeaveRequest(
        @Header("Authorization") token: String,
        @Body leaveRequest: LeaveRequest
    ): Response<GenericResponse>


    @GET("user/by-token")
    suspend fun getUserData(
        @Header("Authorization") token: String // Add Authorization header
    ): Response<UserDataResponse>

    @GET("logout")
    suspend fun userLogout(
        @Header("Authorization") token: String // Add Authorization header
    ): Response<LogoutResponse>

    @GET("validate-token")
    suspend fun validateToken(
        @Header("Authorization") token: String
    ): Response<Unit> // Expecting no JSON response if valid
}
