package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class LoginResponse(

	@field:SerializedName("data")
	val loginResponseData: LoginResponseData? = null,

	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("status")
	val status: String? = null
)

data class LoginResponseData(

	@field:SerializedName("access_token")
	val accessToken: String? = null,

	@field:SerializedName("token_type")
	val tokenType: String? = null,

	@field:SerializedName("user")
	val loginResponseUser: LoginResponseUser? = null
)

data class LoginResponseUser(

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

//Error Custom:

data class ErrorResponse(
	val errors: ErrorDetails
)

data class ErrorDetails(
	val status: String,
	val message: String? = "Pastikan kolom sudah terisi dengan benar!"
)