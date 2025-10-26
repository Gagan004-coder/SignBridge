package com.accessicomm.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.accessicomm.app.data.local.dao.UserDao
import com.accessicomm.app.data.local.entity.UserEntity

/**
 * AccessiComm Room Database
 */
@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AccessiCommDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
