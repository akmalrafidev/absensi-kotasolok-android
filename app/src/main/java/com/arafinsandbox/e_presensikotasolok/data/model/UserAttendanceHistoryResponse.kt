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

	@field:SerializedName("work_unit")
	val workUnit: String? = null,

	@field:SerializedName("nip")
	val nip: String? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("job_title")
	val jobTitle: String? = null
)

data class AttendanceHistoryItem(

	@field:SerializedName("attendance_entry_time")
	val attendanceEntryTime: String? = null,

	@field:SerializedName("attendance_logbook_rating")
	val attendanceLogbookRating: Any? = null,

	@field:SerializedName("attendance_id")
	val attendanceId: Int? = null,

	@field:SerializedName("attendance_file_evidence")
	val attendanceFileEvidence: String? = null,

	@field:SerializedName("attendance_encrypted_device_id")
	val attendanceEncryptedDeviceId: String? = null,

	@field:SerializedName("attendance_exit_long_record")
	val attendanceExitLongRecord: String? = null,

	@field:SerializedName("attendance_exit_description")
	val attendanceExitDescription: Any? = null,

	@field:SerializedName("attendance_approved_by")
	val attendanceApprovedBy: String? = null,

	@field:SerializedName("attendance_exit_lat_record")
	val attendanceExitLatRecord: String? = null,

	@field:SerializedName("attendance_is_work_outside")
	val attendanceIsWorkOutside: Int? = null,

	@field:SerializedName("leave_history_id")
	val leaveHistoryId: Any? = null,

	@field:SerializedName("attendance_logbook_description")
	val attendanceLogbookDescription: Any? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("attendance_entry_long_record")
	val attendanceEntryLongRecord: String? = null,

	@field:SerializedName("attendance_entry_description")
	val attendanceEntryDescription: String? = null,

	@field:SerializedName("attendance_exit_time")
	val attendanceExitTime: Any? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("attendance_entry_lat_record")
	val attendanceEntryLatRecord: String? = null,

	@field:SerializedName("qr_code_id")
	val qrCodeId: Int? = null,

	@field:SerializedName("attendance_exit_status")
	val attendanceExitStatus: Any? = null,

	@field:SerializedName("attendance_entry_status")
	val attendanceEntryStatus: String? = null
)
