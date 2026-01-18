package com.example.todo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.todo.data.database.Converters

@Entity(tableName = "tasks")
@TypeConverters(Converters::class)
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 所属系统（天/周/月/年）
    val systemType: SystemType,

    // 任务标题
    val title: String,

    // 任务备注
    val note: String = "",

    // 优先级
    val priority: Priority = Priority.NONE,

    // 任务状态
    val status: TaskStatus = TaskStatus.PENDING,

    // 标签ID（可选）
    val tagId: Long? = null,

    // 到期时间（时间戳，仅在当前系统内有意义）
    val dueDate: Long? = null,

    // 提醒时间
    val reminderTime: Long? = null,

    // 是否置顶
    val isPinned: Boolean = false,

    // 创建时间
    val createdAt: Long = System.currentTimeMillis(),

    // 更新时间
    val updatedAt: Long = System.currentTimeMillis(),

    // 完成时间
    val completedAt: Long? = null,

    // 删除时间（用于回收站）
    val deletedAt: Long? = null,

    // 排序顺序
    val sortOrder: Int = 0
)
