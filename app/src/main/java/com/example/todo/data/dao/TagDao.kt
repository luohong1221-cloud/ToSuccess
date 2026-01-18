package com.example.todo.data.dao

import androidx.room.*
import com.example.todo.data.entity.SystemType
import com.example.todo.data.entity.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    // 获取指定系统的所有标签
    @Query("SELECT * FROM tags WHERE systemType = :systemType ORDER BY name ASC")
    fun getTagsBySystem(systemType: SystemType): Flow<List<Tag>>

    // 获取单个标签
    @Query("SELECT * FROM tags WHERE id = :tagId")
    suspend fun getTagById(tagId: Long): Tag?

    // 插入标签
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: Tag): Long

    // 更新标签
    @Update
    suspend fun update(tag: Tag)

    // 删除标签
    @Delete
    suspend fun delete(tag: Tag)
}
