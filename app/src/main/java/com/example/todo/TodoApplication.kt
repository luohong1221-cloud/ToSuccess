package com.example.todo

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.example.todo.data.database.TodoDatabase
import com.example.todo.data.preferences.SettingsPrefs
import com.example.todo.data.repository.StatsRepository
import com.example.todo.data.repository.TagRepository
import com.example.todo.data.repository.TaskRepository

class TodoApplication : Application() {
    val database by lazy { TodoDatabase.getDatabase(this) }
    val taskRepository by lazy { TaskRepository(database.taskDao()) }
    val tagRepository by lazy { TagRepository(database.tagDao()) }
    val statsRepository by lazy { StatsRepository(database.statsDao()) }

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(SettingsPrefs.getNightMode(this))
    }
}
