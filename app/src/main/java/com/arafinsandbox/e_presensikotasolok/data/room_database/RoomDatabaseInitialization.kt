package com.arafinsandbox.e_presensikotasolok.data.room_database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [UserToken::class], version = 1)
abstract class AppUserTokenDatabase : RoomDatabase() {
    abstract fun userTokenDao(): UserTokenDao
}