package com.arafinsandbox.e_presensikotasolok.data.api

import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceRequest
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceResponse
import com.arafinsandbox.e_presensikotasolok.data.model.CheckoutAttendanceRequest
import com.arafinsandbox.e_presensikotasolok.data.model.DetailUserAttendanceHistoryResponse
import com.arafinsandbox.e_presensikotasolok.data.model.ForgotPasswordRequest
import com.arafinsandbox.e_presensikotasolok.data.model.ForgotPasswordResponse
import com.arafinsandbox.e_presensikotasolok.data.model.GenericResponse
import com.arafinsandbox.e_presensikotasolok.data.model.HomeResponse
import com.arafinsandbox.e_presensikotasolok.data.model.LeaveRequest
import com.arafinsandbox.e_presensikotasolok.data.model.LoginResponse
import com.arafinsandbox.e_presensikotasolok.data.model.LogoutResponse
import com.arafinsandbox.e_presensikotasolok.data.model.OfficeDataResponse
import com.arafinsandbox.e_presensikotasolok.data.model.UpdateAttendanceStatusRequest
import com.arafinsandbox.e_presensikotasolok.data.model.UpdateAttendanceStatusResponse
import com.arafinsandbox.e_presensikotasolok.data.model.UserAttendanceHistoryResponse
import com.arafinsandbox.e_presensikotasolok.data.model.UserDataResponse
import com.arafinsandbox.e_presensikotasolok.data.model.UserLeaveDataResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Path

data class LoginRequest(val user_nip: String, val user_password: String)
//data class LoginResponse(val success: Boolean, val message: String, val token: String?)

interface ApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("forgot-password")
    suspend fun forgotPassword(
        @Body forgotPasswordRequest: ForgotPasswordRequest
    ): Response<ForgotPasswordResponse>


    @GET("attendance/get-attendance-today")
    suspend fun getHomeData(
        @Header("Authorization") token: String
    ): Response<HomeResponse>

    @POST("attendance")
    suspend fun submitAttendance(
        @Body attendanceData: AttendanceRequest,
        @Header("Authorization") token: String
    ): Response<AttendanceResponse>

    @GET("attendance/get-office-data")
    suspend fun getUserOfficeData(
        @Header("Authorization") token: String
    ): Response<OfficeDataResponse>

    @POST("attendance/update-status") // Adjust this endpoint as per your Laravel route
    suspend fun updateAttendanceStatus(
        @Header("Authorization") token: String,
        @Body request: UpdateAttendanceStatusRequest
    ): Response<UpdateAttendanceStatusResponse>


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

    @Multipart
    @POST("attendance-with-interference")
    suspend fun submitManualAttendance(
        @Header("Authorization") token: String, // Add Authorization header
        @Part("attendance_entry_status") entryStatus: RequestBody,
        @Part("attendance_entry_description") entryDescription: RequestBody,
        @Part("attendance_entry_time") entryTime: RequestBody,
        @Part("attendance_is_work_outside") isWorkOutside: RequestBody,
        @Part("attendance_entry_lat_record") entryLat: RequestBody,
        @Part("attendance_entry_long_record") entryLong: RequestBody,
        @Part("attendance_approved_by") approvedBy: RequestBody?,
        @Part("attendance_encrypted_device_id") deviceId: RequestBody,
        @Part file: MultipartBody.Part // For file upload
    ): Response<AttendanceResponse>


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
