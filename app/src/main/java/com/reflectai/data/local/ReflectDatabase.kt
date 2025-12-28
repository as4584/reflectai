package com.reflectai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.reflectai.data.local.dao.JournalDao
import com.reflectai.data.local.dao.PatternDao
import com.reflectai.data.local.dao.ReflectionDao
import com.reflectai.data.local.entity.Converters
import com.reflectai.data.local.entity.JournalEntryEntity
import com.reflectai.data.local.entity.PatternEntity
import com.reflectai.data.local.entity.ReflectionEntity

/**
 * ReflectAI Room Database
 * SQLite database for all local data
 */
@Database(
    entities = [
        JournalEntryEntity::class,
        ReflectionEntity::class,
        PatternEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ReflectDatabase : RoomDatabase() {
    
    abstract fun journalDao(): JournalDao
    abstract fun reflectionDao(): ReflectionDao
    abstract fun patternDao(): PatternDao
    
    companion object {
        @Volatile
        private var INSTANCE: ReflectDatabase? = null
        
        fun getDatabase(context: Context): ReflectDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ReflectDatabase::class.java,
                    "reflect_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    
                INSTANCE = instance
                instance
            }
        }
    }
}
