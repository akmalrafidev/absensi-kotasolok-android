package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class UserDataResponse(

	@field:SerializedName("data")
	val userDataFromResponse: UserDataFromResponse? = null,

	@field:SerializedName("user_work_period_parsed")
	val userWorkPeriodParsed: String? = null,

	@field:SerializedName("status")
	val status: String? = null
)

data class UserDataFromResponse(

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("user_nip")
	val userNip: String? = null,

	@field:SerializedName("user_first_name")
	val userFirstName: String? = null,

	@field:SerializedName("user_last_name")
	val userLastName: String? = null,

	@field:SerializedName("user_phone_number")
	val userPhoneNumber: String? = null,

	@field:SerializedName("user_photo_url")
	val userPhotoUrl: String? = null,

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("user_is_on_leave")
	val userIsOnLeave: Int? = null,

	@field:SerializedName("user_work_period")
	val userWorkPeriod: String? = null,

	@field:SerializedName("user_work_unit") // Updated field
	val userWorkUnit: String? = null, // Now reflects the `org_unit_name`

	@field:SerializedName("created_at")
	val createdAt: Any? = null,

	@field:SerializedName("updated_at")
	val updatedAt: Any? = null
)
