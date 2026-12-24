package com.example.a9_tasks.di

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.a9_tasks.data.TaskDatabase
import com.example.a9_tasks.data.TasksRepository

private val Context.tasksDataStore: androidx.datastore.core.DataStore<Preferences>
    by preferencesDataStore(name = "tasks_preferences")

interface AppContainer {
    val tasksRepository: TasksRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database = TaskDatabase.getInstance(context)

    override val tasksRepository: TasksRepository by lazy {
        TasksRepository(database.taskDao(), context.tasksDataStore)
    }
}
