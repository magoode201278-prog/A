package com.example.data.repository

import com.example.data.dao.DhikrDao
import com.example.data.model.DhikrEntity
import kotlinx.coroutines.flow.Flow

class DhikrRepository(private val dhikrDao: DhikrDao) {

    val allAdhkar: Flow<List<DhikrEntity>> = dhikrDao.getAllAdhkar()

    fun getAdhkarByCategory(category: String): Flow<List<DhikrEntity>> =
        dhikrDao.getAdhkarByCategory(category)

    suspend fun insert(dhikr: DhikrEntity): Long = dhikrDao.insertDhikr(dhikr)

    suspend fun insertAll(adhkar: List<DhikrEntity>) = dhikrDao.insertAll(adhkar)

    suspend fun update(dhikr: DhikrEntity) = dhikrDao.updateDhikr(dhikr)

    suspend fun delete(dhikr: DhikrEntity) = dhikrDao.deleteDhikr(dhikr)

    suspend fun incrementCount(id: Long) = dhikrDao.incrementCount(id)

    suspend fun resetCount(id: Long) = dhikrDao.resetCount(id)

    suspend fun resetAllCounts() = dhikrDao.resetAllCounts()

    suspend fun getCount(): Int = dhikrDao.getAdhkarCount()
}
