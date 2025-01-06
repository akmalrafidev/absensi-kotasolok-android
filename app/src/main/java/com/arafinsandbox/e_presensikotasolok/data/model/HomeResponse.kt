package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class HomeResponse(

	@field:SerializedName("today_attendance_data")
	val todayAttendanceData: TodayAttendanceData? = null,

	@field:SerializedName("status")
	val status: String? = null
)

data class TodayAttendanceData(

	@field:SerializedName("attendance_entry_time")
	val attendanceEntryTime: String? = null,

	@field:SerializedName("attendance_logbook_rating")
	val attendanceLogbookRating: Any? = null,

	@field:SerializedName("attendance_id")
	val attendanceId: Int? = null,

	@field:SerializedName("attendance_file_evidence")
	val attendanceFileEvidence: Any? = null,

	@field:SerializedName("attendance_encrypted_device_id")
	val attendanceEncryptedDeviceId: Any? = null,

	@field:SerializedName("attendance_exit_long_record")
	val attendanceExitLongRecord: Any? = null,

	@field:SerializedName("attendance_exit_description")
	val attendanceExitDescription: Any? = null,

	@field:SerializedName("attendance_approved_by")
	val attendanceApprovedBy: Any? = null,

	@field:SerializedName("attendance_exit_lat_record")
	val attendanceExitLatRecord: Any? = null,

	@field:SerializedName("attendance_is_work_outside")
	val attendanceIsWorkOutside: Any? = null,

	@field:SerializedName("leave_history_id")
	val leaveHistoryId: Any? = null,

	@field:SerializedName("attendance_logbook_description")
	val attendanceLogbookDescription: Any? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("attendance_entry_long_record")
	val attendanceEntryLongRecord: Any? = null,

	@field:SerializedName("attendance_entry_description")
	val attendanceEntryDescription: Any? = null,

	@field:SerializedName("attendance_exit_time")
	val attendanceExitTime: Any? = null,

	@field:SerializedName("updated_at")
	val updatedAt: Any? = null,

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("attendance_entry_lat_record")
	val attendanceEntryLatRecord: Any? = null,

	@field:SerializedName("qr_code_id")
	val qrCodeId: Int? = null,

	@field:SerializedName("attendance_exit_status")
	val attendanceExitStatus: Any? = null,

	@field:SerializedName("user")
	val user: User? = null,

	@field:SerializedName("attendance_entry_status")
	val attendanceEntryStatus: String? = null
)

data class User(

	@field:SerializedName("user_nip")
	val userNip: String? = null,

	@field:SerializedName("user_last_name")
	val userLastName: String? = null,

	@field:SerializedName("user_is_on_leave")
	val userIsOnLeave: Int? = null,

	@field:SerializedName("user_work_period")
	val userWorkPeriod: String? = null,

	@field:SerializedName("created_at")
	val createdAt: Any? = null,

	@field:SerializedName("deleted_at")
	val deletedAt: Any? = null,

	@field:SerializedName("user_photo_url")
	val userPhotoUrl: String? = null,

	@field:SerializedName("office_id")
	val officeId: Int? = null,

	@field:SerializedName("user_job_title")
	val userJobTitle: String? = null,

	@field:SerializedName("user_first_name")
	val userFirstName: String? = null,

	@field:SerializedName("user_phone_number")
	val userPhoneNumber: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: Any? = null,

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("user_work_unit")
	val userWorkUnit: String? = null,

	@field:SerializedName("email")
	val email: String? = null
)
