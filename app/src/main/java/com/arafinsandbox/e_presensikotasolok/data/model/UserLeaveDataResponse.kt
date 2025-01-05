package com.arafinsandbox.e_presensikotasolok.data.model

import com.google.gson.annotations.SerializedName

data class UserLeaveDataResponse(

	@field:SerializedName("leave_data")
	val leaveData: LeaveData? = null,

	@field:SerializedName("status")
	val status: String? = null
)

data class LeaveHistoriesItem(

	@field:SerializedName("leave_history_from")
	val leaveHistoryFrom: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("leave_history_phone")
	val leaveHistoryPhone: String? = null,

	@field:SerializedName("leave_history_description")
	val leaveHistoryDescription: String? = null,

	@field:SerializedName("leave_history_address")
	val leaveHistoryAddress: String? = null,

	@field:SerializedName("leave_history_type")
	val leaveHistoryType: String? = null,

	@field:SerializedName("leave_history_id")
	val leaveHistoryId: Int? = null,

	@field:SerializedName("leave_history_to")
	val leaveHistoryTo: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("leave_history_status")
	val leaveHistoryStatus: String? = null,

	@field:SerializedName("leave_history_approved_by")
	val leaveHistoryApprovedBy: String? = null
)

data class LeaveData(

	@field:SerializedName("leave_histories")
	val leaveHistories: List<LeaveHistoriesItem?>? = null
)
