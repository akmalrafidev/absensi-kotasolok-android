package com.arafinsandbox.e_presensikotasolok.data.repositories

import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.data.model.UserAttendanceHistoryResponse
import retrofit2.Response

object AttendanceRepository {
    suspend fun getAttendanceHistory(token: String): Response<UserAttendanceHistoryResponse> {
        return RetrofitInstance.apiService.getAttendanceHistory("Bearer $token")
    }
}
