package com.example.todo.data.dao

import androidx.room.*
import com.example.todo.data.entity.SystemType
import com.example.todo.data.entity.Task
import com.example.todo.data.entity.TaskStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    // 获取指定系统的所有活动任务（非删除状态）
    @Query("""
        SELECT * FROM tasks
        WHERE systemType = :systemType AND status != 'DELETED'
        ORDER BY isPinned DESC, sortOrder ASC, createdAt DESC
    """)
    fun getTasksBySystem(systemType: SystemType): Flow<List<Task>>

    // 获取指定系统的待办任务
    @Query("""
        SELECT * FROM tasks
        WHERE systemType = :systemType AND status = 'PENDING'
        ORDER BY isPinned DESC, sortOrder ASC, createdAt DESC
    """)
    fun getPendingTasksBySystem(systemType: SystemType): Flow<List<Task>>

    // 获取指定系统的已完成任务
    @Query("""
        SELECT * FROM tasks
        WHERE systemType = :systemType AND status = 'COMPLETED'
        ORDER BY completedAt DESC
    """)
    fun getCompletedTasksBySystem(systemType: SystemType): Flow<List<Task>>

    // 获取指定系统的回收站任务
    @Query("""
        SELECT * FROM tasks
        WHERE systemType = :systemType AND status = 'DELETED'
        ORDER BY deletedAt DESC
    """)
    fun getDeletedTasksBySystem(systemType: SystemType): Flow<List<Task>>

    // 搜索指定系统的任务
    @Query("""
        SELECT * FROM tasks
        WHERE systemType = :systemType AND status != 'DELETED'
        AND (title LIKE '%' || :query || '%' OR note LIKE '%' || :query || '%')
        ORDER BY isPinned DESC, createdAt DESC
    """)
    fun searchTasksInSystem(systemType: SystemType, query: String): Flow<List<Task>>

    // 获取单个任务
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Long): Task?

    // 获取单个任务（Flow）
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun getTaskByIdFlow(taskId: Long): Flow<Task?>

    // 插入任务
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    // 更新任务
    @Update
    suspend fun update(task: Task)

    // 删除任务（物理删除）
    @Delete
    suspend fun delete(task: Task)

    // 批量更新任务状态
    @Query("UPDATE tasks SET status = :status, updatedAt = :timestamp WHERE id IN (:taskIds)")
    suspend fun updateTasksStatus(taskIds: List<Long>, status: TaskStatus, timestamp: Long = System.currentTimeMillis())

    // 完成任务
    @Query("""
        UPDATE tasks
        SET status = 'COMPLETED', completedAt = :timestamp, updatedAt = :timestamp
        WHERE id = :taskId
    """)
    suspend fun completeTask(taskId: Long, timestamp: Long = System.currentTimeMillis())

    // 取消完成任务
    @Query("""
        UPDATE tasks
        SET status = 'PENDING', completedAt = NULL, updatedAt = :timestamp
        WHERE id = :taskId
    """)
    suspend fun uncompleteTask(taskId: Long, timestamp: Long = System.currentTimeMillis())

    // 软删除任务（移到回收站）
    @Query("""
        UPDATE tasks
        SET status = 'DELETED', deletedAt = :timestamp, updatedAt = :timestamp
        WHERE id = :taskId
    """)
    suspend fun softDeleteTask(taskId: Long, timestamp: Long = System.currentTimeMillis())

    // 恢复任务（从回收站）
    @Query("""
        UPDATE tasks
        SET status = 'PENDING', deletedAt = NULL, updatedAt = :timestamp
        WHERE id = :taskId
    """)
    suspend fun restoreTask(taskId: Long, timestamp: Long = System.currentTimeMillis())

    // 清空指定系统的回收站
    @Query("DELETE FROM tasks WHERE systemType = :systemType AND status = 'DELETED'")
    suspend fun emptyTrash(systemType: SystemType)

    // 统计指定系统的任务数量
    @Query("SELECT COUNT(*) FROM tasks WHERE systemType = :systemType AND status = 'PENDING'")
    fun getPendingTaskCount(systemType: SystemType): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE systemType = :systemType AND status = 'COMPLETED'")
    fun getCompletedTaskCount(systemType: SystemType): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE systemType = :systemType AND status = 'DELETED'")
    fun getDeletedTaskCount(systemType: SystemType): Flow<Int>
}
