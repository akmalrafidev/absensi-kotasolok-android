package com.arafinsandbox.e_presensikotasolok.data.model

data class LeaveRequest(
    val leave_history_from: String,
    val leave_history_to: String,
    val leave_history_type: String,
    val leave_history_address: String,
    val leave_history_phone: String,
    val leave_history_description: String
)

data class GenericResponse(
    val message: String?,
    val error: String?
)
