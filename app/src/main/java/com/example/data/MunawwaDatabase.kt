package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.CounterDao
import com.example.data.dao.DhikrDao
import com.example.data.dao.TaskDao
import com.example.data.dao.WaterDao
import com.example.data.model.CustomCounter
import com.example.data.model.DhikrEntity
import com.example.data.model.TaskItem
import com.example.data.model.WaterLog

@Database(
    entities = [TaskItem::class, WaterLog::class, CustomCounter::class, DhikrEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MunawwaDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun waterDao(): WaterDao
    abstract fun counterDao(): CounterDao
    abstract fun dhikrDao(): DhikrDao

    companion object {
        @Volatile
        private var INSTANCE: MunawwaDatabase? = null

        fun getDatabase(context: Context): MunawwaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MunawwaDatabase::class.java,
                    "almunawwa_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
