package com.example.todo.data.dao

import androidx.room.*
import com.example.todo.data.entity.Stats
import com.example.todo.data.entity.SystemType
import kotlinx.coroutines.flow.Flow

@Dao
interface StatsDao {
    // 获取指定系统指定日期的统计
    @Query("SELECT * FROM stats WHERE systemType = :systemType AND date = :date")
    suspend fun getStatsByDate(systemType: SystemType, date: String): Stats?

    // 获取指定系统的所有统计
    @Query("SELECT * FROM stats WHERE systemType = :systemType ORDER BY date DESC")
    fun getAllStatsBySystem(systemType: SystemType): Flow<List<Stats>>

    // 获取指定系统最近N天的统计
    @Query("""
        SELECT * FROM stats
        WHERE systemType = :systemType
        ORDER BY date DESC
        LIMIT :days
    """)
    fun getRecentStats(systemType: SystemType, days: Int): Flow<List<Stats>>

    // 插入或更新统计
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stats: Stats): Long

    // 更新统计
    @Update
    suspend fun update(stats: Stats)

    // 增加创建任务计数
    @Query("""
        UPDATE stats
        SET tasksCreated = tasksCreated + 1, updatedAt = :timestamp
        WHERE systemType = :systemType AND date = :date
    """)
    suspend fun incrementTasksCreated(systemType: SystemType, date: String, timestamp: Long = System.currentTimeMillis())

    // 增加完成任务计数
    @Query("""
        UPDATE stats
        SET tasksCompleted = tasksCompleted + 1, updatedAt = :timestamp
        WHERE systemType = :systemType AND date = :date
    """)
    suspend fun incrementTasksCompleted(systemType: SystemType, date: String, timestamp: Long = System.currentTimeMillis())

    // 增加删除任务计数
    @Query("""
        UPDATE stats
        SET tasksDeleted = tasksDeleted + 1, updatedAt = :timestamp
        WHERE systemType = :systemType AND date = :date
    """)
    suspend fun incrementTasksDeleted(systemType: SystemType, date: String, timestamp: Long = System.currentTimeMillis())
}
