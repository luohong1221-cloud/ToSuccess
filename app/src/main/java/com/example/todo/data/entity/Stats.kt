package com.example.todo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.todo.data.database.Converters

@Entity(tableName = "stats")
@TypeConverters(Converters::class)
data class Stats(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 所属系统（统计按系统隔离）
    val systemType: SystemType,

    // 统计日期（格式：yyyy-MM-dd）
    val date: String,

    // 当日创建任务数
    val tasksCreated: Int = 0,

    // 当日完成任务数
    val tasksCompleted: Int = 0,

    // 当日删除任务数
    val tasksDeleted: Int = 0,

    // 更新时间
    val updatedAt: Long = System.currentTimeMillis()
)
