package com.example.todo.data.repository

import com.example.todo.data.dao.TagDao
import com.example.todo.data.entity.SystemType
import com.example.todo.data.entity.Tag
import kotlinx.coroutines.flow.Flow

class TagRepository(private val tagDao: TagDao) {

    fun getTagsBySystem(systemType: SystemType): Flow<List<Tag>> =
        tagDao.getTagsBySystem(systemType)

    suspend fun getTagById(tagId: Long): Tag? =
        tagDao.getTagById(tagId)

    suspend fun insert(tag: Tag): Long =
        tagDao.insert(tag)

    suspend fun update(tag: Tag) =
        tagDao.update(tag)

    suspend fun delete(tag: Tag) =
        tagDao.delete(tag)
}
