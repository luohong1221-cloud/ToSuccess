package com.example.todo.ui.common

import androidx.lifecycle.*
import com.example.todo.data.entity.Priority
import com.example.todo.data.entity.SystemType
import com.example.todo.data.entity.Task
import com.example.todo.data.repository.StatsRepository
import com.example.todo.data.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TaskViewModel(
    private val taskRepository: TaskRepository,
    private val statsRepository: StatsRepository
) : ViewModel() {

    private val _currentSystem = MutableStateFlow(SystemType.DAY)
    val currentSystem: StateFlow<SystemType> = _currentSystem.asStateFlow()

    private val _showCompleted = MutableStateFlow(false)
    val showCompleted: StateFlow<Boolean> = _showCompleted.asStateFlow()

    // 当前系统的待办任务
    val pendingTasks: StateFlow<List<Task>> = _currentSystem.flatMapLatest { system ->
        taskRepository.getPendingTasksBySystem(system)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 当前系统的已完成任务
    val completedTasks: StateFlow<List<Task>> = _currentSystem.flatMapLatest { system ->
        taskRepository.getCompletedTasksBySystem(system)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 当前系统的回收站任务
    val deletedTasks: StateFlow<List<Task>> = _currentSystem.flatMapLatest { system ->
        taskRepository.getDeletedTasksBySystem(system)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 任务计数
    val pendingTaskCount: StateFlow<Int> = _currentSystem.flatMapLatest { system ->
        taskRepository.getPendingTaskCount(system)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedTaskCount: StateFlow<Int> = _currentSystem.flatMapLatest { system ->
        taskRepository.getCompletedTaskCount(system)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val deletedTaskCount: StateFlow<Int> = _currentSystem.flatMapLatest { system ->
        taskRepository.getDeletedTaskCount(system)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // 搜索结果
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Task>> = combine(_currentSystem, _searchQuery) { system, query ->
        system to query
    }.flatMapLatest { (system, query) ->
        if (query.isBlank()) {
            flowOf(emptyList())
        } else {
            taskRepository.searchTasksInSystem(system, query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 切换系统
    fun setCurrentSystem(system: SystemType) {
        _currentSystem.value = system
    }

    // 切换显示已完成任务
    fun toggleShowCompleted() {
        _showCompleted.value = !_showCompleted.value
    }

    // 创建任务
    fun createTask(
        title: String,
        note: String = "",
        priority: Priority = Priority.NONE,
        dueDate: Long? = null,
        reminderTime: Long? = null
    ) {
        viewModelScope.launch {
            val task = Task(
                systemType = _currentSystem.value,
                title = title,
                note = note,
                priority = priority,
                dueDate = dueDate,
                reminderTime = reminderTime
            )
            taskRepository.insert(task)
            statsRepository.recordTaskCreated(_currentSystem.value)
        }
    }

    // 更新任务
    fun updateTask(task: Task) {
        viewModelScope.launch {
            taskRepository.update(task.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    // 完成任务
    fun completeTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.completeTask(taskId)
            statsRepository.recordTaskCompleted(_currentSystem.value)
        }
    }

    // 取消完成任务
    fun uncompleteTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.uncompleteTask(taskId)
        }
    }

    // 软删除任务
    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.softDeleteTask(taskId)
            statsRepository.recordTaskDeleted(_currentSystem.value)
        }
    }

    // 恢复任务
    fun restoreTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.restoreTask(taskId)
        }
    }

    // 永久删除任务
    fun permanentlyDeleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.delete(task)
        }
    }

    // 清空回收站
    fun emptyTrash() {
        viewModelScope.launch {
            taskRepository.emptyTrash(_currentSystem.value)
        }
    }

    // 设置搜索查询
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // 获取单个任务
    fun getTaskById(taskId: Long): Flow<Task?> =
        taskRepository.getTaskByIdFlow(taskId)
}

class TaskViewModelFactory(
    private val taskRepository: TaskRepository,
    private val statsRepository: StatsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(taskRepository, statsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
