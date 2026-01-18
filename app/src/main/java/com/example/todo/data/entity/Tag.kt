package com.example.todo.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.todo.data.database.Converters

@Entity(tableName = "tags")
@TypeConverters(Converters::class)
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 所属系统（标签按系统隔离）
    val systemType: SystemType,

    // 标签名称
    val name: String,

    // 标签颜色（十六进制）
    val color: String = "#6200EE",

    // 创建时间
    val createdAt: Long = System.currentTimeMillis()
)
