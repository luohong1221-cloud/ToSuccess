package com.example.todo.data.repository

import com.example.todo.data.dao.StatsDao
import com.example.todo.data.entity.Stats
import com.example.todo.data.entity.SystemType
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class StatsRepository(private val statsDao: StatsDao) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getAllStatsBySystem(systemType: SystemType): Flow<List<Stats>> =
        statsDao.getAllStatsBySystem(systemType)

    fun getRecentStats(systemType: SystemType, days: Int): Flow<List<Stats>> =
        statsDao.getRecentStats(systemType, days)

    suspend fun getOrCreateTodayStats(systemType: SystemType): Stats {
        val today = dateFormat.format(Date())
        return statsDao.getStatsByDate(systemType, today) ?: run {
            val newStats = Stats(systemType = systemType, date = today)
            val id = statsDao.insert(newStats)
            newStats.copy(id = id)
        }
    }

    suspend fun recordTaskCreated(systemType: SystemType) {
        val today = dateFormat.format(Date())
        val stats = statsDao.getStatsByDate(systemType, today)
        if (stats != null) {
            statsDao.incrementTasksCreated(systemType, today)
        } else {
            statsDao.insert(Stats(systemType = systemType, date = today, tasksCreated = 1))
        }
    }

    suspend fun recordTaskCompleted(systemType: SystemType) {
        val today = dateFormat.format(Date())
        val stats = statsDao.getStatsByDate(systemType, today)
        if (stats != null) {
            statsDao.incrementTasksCompleted(systemType, today)
        } else {
            statsDao.insert(Stats(systemType = systemType, date = today, tasksCompleted = 1))
        }
    }

    suspend fun recordTaskDeleted(systemType: SystemType) {
        val today = dateFormat.format(Date())
        val stats = statsDao.getStatsByDate(systemType, today)
        if (stats != null) {
            statsDao.incrementTasksDeleted(systemType, today)
        } else {
            statsDao.insert(Stats(systemType = systemType, date = today, tasksDeleted = 1))
        }
    }
}
