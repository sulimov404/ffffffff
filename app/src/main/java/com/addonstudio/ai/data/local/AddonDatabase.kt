package com.addonstudio.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProjectEntity::class, GenerationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AddonDatabase : RoomDatabase() {
    abstract fun addonDao(): AddonDao

    companion object {
        @Volatile
        private var instance: AddonDatabase? = null

        fun get(context: Context): AddonDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AddonDatabase::class.java,
                "addon_studio.db"
            ).build().also { instance = it }
        }
    }
}
