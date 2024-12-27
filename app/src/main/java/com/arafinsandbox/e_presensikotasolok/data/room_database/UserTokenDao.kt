package com.arafinsandbox.e_presensikotasolok.data.room_database

import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

interface UserTokenDao {
    @Query("SELECT * FROM user_token LIMIT 1")
    fun getUserToken() : UserToken

    @Query("DELETE FROM user_token")
    fun clearUserToken()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateToken(userToken: UserToken)
}