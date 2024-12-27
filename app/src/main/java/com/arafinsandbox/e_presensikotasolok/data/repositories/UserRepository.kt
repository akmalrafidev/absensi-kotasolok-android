package com.arafinsandbox.e_presensikotasolok.data.repositories

import com.arafinsandbox.e_presensikotasolok.data.room_database.UserToken
import com.arafinsandbox.e_presensikotasolok.data.room_database.UserTokenDao

class UserRepository(private val userTokenDao: UserTokenDao) {
    suspend fun saveToken(token: String) {
        userTokenDao.insertOrUpdateToken(UserToken(1, token)) // Use a fixed ID since there’s only one token.
    }
}
