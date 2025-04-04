package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class UserAttendanceHistoryResponse(

	@field:SerializedName("data")
	val userAttendanceHistoryData: UserAttendanceHistoryData? = null,

	@field:SerializedName("status")
	val status: String? = null
)

data class UserAttendanceHistoryData(

	@field:SerializedName("attendance_history")
	val attendanceHistory: List<AttendanceHistoryItem?>? = null,

	@field:SerializedName("org_unit")
	val orgUnit: String? = null, // Updated from workUnit

	@field:SerializedName("nip")
	val nip: String? = null,

	@field:SerializedName("name")
	val name: String? = null
)

data class AttendanceHistoryItem(

	@field:SerializedName("attendance_id")
	val attendanceId: Int? = null,

	@field:SerializedName("date")
	val date: String? = null,

	@field:SerializedName("entry_time")
	val entryTime: String? = null,

	@field:SerializedName("exit_time")
	val exitTime: String? = null,

	@field:SerializedName("status")
	val status: String? = null,

	@field:SerializedName("exit_status")
	val exitStatus: String? = null,

	@field:SerializedName("approved_by")
	val approvedBy: String? = null
)
