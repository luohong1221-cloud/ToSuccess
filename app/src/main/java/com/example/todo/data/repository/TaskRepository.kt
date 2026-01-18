package com.example.todo.data.repository

import com.example.todo.data.dao.TaskDao
import com.example.todo.data.entity.SystemType
import com.example.todo.data.entity.Task
import com.example.todo.data.entity.TaskStatus
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    fun getTasksBySystem(systemType: SystemType): Flow<List<Task>> =
        taskDao.getTasksBySystem(systemType)

    fun getPendingTasksBySystem(systemType: SystemType): Flow<List<Task>> =
        taskDao.getPendingTasksBySystem(systemType)

    fun getCompletedTasksBySystem(systemType: SystemType): Flow<List<Task>> =
        taskDao.getCompletedTasksBySystem(systemType)

    fun getDeletedTasksBySystem(systemType: SystemType): Flow<List<Task>> =
        taskDao.getDeletedTasksBySystem(systemType)

    fun searchTasksInSystem(systemType: SystemType, query: String): Flow<List<Task>> =
        taskDao.searchTasksInSystem(systemType, query)

    suspend fun getTaskById(taskId: Long): Task? =
        taskDao.getTaskById(taskId)

    fun getTaskByIdFlow(taskId: Long): Flow<Task?> =
        taskDao.getTaskByIdFlow(taskId)

    suspend fun insert(task: Task): Long =
        taskDao.insert(task)

    suspend fun update(task: Task) =
        taskDao.update(task)

    suspend fun delete(task: Task) =
        taskDao.delete(task)

    suspend fun completeTask(taskId: Long) =
        taskDao.completeTask(taskId)

    suspend fun uncompleteTask(taskId: Long) =
        taskDao.uncompleteTask(taskId)

    suspend fun softDeleteTask(taskId: Long) =
        taskDao.softDeleteTask(taskId)

    suspend fun restoreTask(taskId: Long) =
        taskDao.restoreTask(taskId)

    suspend fun emptyTrash(systemType: SystemType) =
        taskDao.emptyTrash(systemType)

    fun getPendingTaskCount(systemType: SystemType): Flow<Int> =
        taskDao.getPendingTaskCount(systemType)

    fun getCompletedTaskCount(systemType: SystemType): Flow<Int> =
        taskDao.getCompletedTaskCount(systemType)

    fun getDeletedTaskCount(systemType: SystemType): Flow<Int> =
        taskDao.getDeletedTaskCount(systemType)
}
