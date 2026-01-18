package com.example.todo.data.database

import androidx.room.TypeConverter
import com.example.todo.data.entity.Priority
import com.example.todo.data.entity.SystemType
import com.example.todo.data.entity.TaskStatus

class Converters {
    @TypeConverter
    fun fromSystemType(value: SystemType): String = value.name

    @TypeConverter
    fun toSystemType(value: String): SystemType = SystemType.valueOf(value)

    @TypeConverter
    fun fromPriority(value: Priority): Int = value.value

    @TypeConverter
    fun toPriority(value: Int): Priority = Priority.entries.first { it.value == value }

    @TypeConverter
    fun fromTaskStatus(value: TaskStatus): String = value.name

    @TypeConverter
    fun toTaskStatus(value: String): TaskStatus = TaskStatus.valueOf(value)
}
