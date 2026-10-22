package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CustomCounter
import com.example.data.model.TaskItem
import com.example.data.model.WaterLog
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, priority DESC, createdAt DESC")
    fun getAllTasks(): Flow<List<TaskItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskItem): Long

    @Update
    suspend fun updateTask(task: TaskItem)

    @Delete
    suspend fun deleteTask(task: TaskItem)

    @Query("UPDATE tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun setCompleted(taskId: Long, isCompleted: Boolean)
}

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey")
    fun getWaterLog(dateKey: String): Flow<WaterLog?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterLog(waterLog: WaterLog)

    @Query("UPDATE water_logs SET amountMl = :amount, cupsCount = :cups WHERE dateKey = :dateKey")
    suspend fun updateWaterProgress(dateKey: String, amount: Int, cups: Int)
}

@Dao
interface CounterDao {
    @Query("SELECT * FROM custom_counters ORDER BY id ASC")
    fun getAllCounters(): Flow<List<CustomCounter>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCounter(counter: CustomCounter): Long

    @Update
    suspend fun updateCounter(counter: CustomCounter)

    @Delete
    suspend fun deleteCounter(counter: CustomCounter)
}

@Dao
interface DhikrDao {
    @Query("SELECT * FROM daily_adhkar ORDER BY id ASC")
    fun getAllAdhkar(): Flow<List<com.example.data.model.DhikrEntity>>

    @Query("SELECT * FROM daily_adhkar WHERE category = :category ORDER BY id ASC")
    fun getAdhkarByCategory(category: String): Flow<List<com.example.data.model.DhikrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDhikr(dhikr: com.example.data.model.DhikrEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(adhkar: List<com.example.data.model.DhikrEntity>)

    @Update
    suspend fun updateDhikr(dhikr: com.example.data.model.DhikrEntity)

    @Delete
    suspend fun deleteDhikr(dhikr: com.example.data.model.DhikrEntity)

    @Query("UPDATE daily_adhkar SET currentCount = currentCount + 1, isCompleted = CASE WHEN (currentCount + 1) >= targetCount THEN 1 ELSE 0 END WHERE id = :id")
    suspend fun incrementCount(id: Long)

    @Query("UPDATE daily_adhkar SET currentCount = 0, isCompleted = 0 WHERE id = :id")
    suspend fun resetCount(id: Long)

    @Query("UPDATE daily_adhkar SET currentCount = 0, isCompleted = 0")
    suspend fun resetAllCounts()

    @Query("SELECT COUNT(*) FROM daily_adhkar")
    suspend fun getAdhkarCount(): Int
}
