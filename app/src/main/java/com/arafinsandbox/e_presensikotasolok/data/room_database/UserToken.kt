package com.arafinsandbox.e_presensikotasolok.data.room_database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_token")
data class UserToken(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "user_token") val userToken: String?
)
