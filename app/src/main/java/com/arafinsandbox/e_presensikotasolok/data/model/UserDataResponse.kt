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

data class JobTitle(

	@field:SerializedName("job_title_id")
	val jobTitleId: Int? = null,

	@field:SerializedName("updated_at")
	val updatedAt: Any? = null,

	@field:SerializedName("job_title_level")
	val jobTitleLevel: Int? = null,

	@field:SerializedName("created_at")
	val createdAt: Any? = null,

	@field:SerializedName("job_title_name")
	val jobTitleName: String? = null,

	@field:SerializedName("work_unit_id")
	val workUnitId: String? = null,

	@field:SerializedName("job_title_role")
	val jobTitleRole: String? = null
)

data class UserDataFromResponse(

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

	@field:SerializedName("work_units")
	val workUnits: WorkUnits? = null,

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

	@field:SerializedName("job_title")
	val jobTitle: JobTitle? = null,

	@field:SerializedName("email")
	val email: String? = null
)

data class WorkUnits(

	@field:SerializedName("office_id")
	val officeId: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: Any? = null,

	@field:SerializedName("created_at")
	val createdAt: Any? = null,

	@field:SerializedName("work_unit_name")
	val workUnitName: String? = null,

	@field:SerializedName("work_unit_id")
	val workUnitId: Int? = null
)
