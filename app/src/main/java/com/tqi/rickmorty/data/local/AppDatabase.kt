package com.tqi.rickmorty.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tqi.rickmorty.core.config.DatabaseConstants

@Database(
    entities = [FavoriteEntity::class],
    version = DatabaseConstants.VERSION,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}
