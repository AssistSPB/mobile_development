package com.example.a9_tasks.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val SELECTED_DATE_KEY = stringPreferencesKey("selected_date")
private val SORT_ORDER_KEY = stringPreferencesKey("sort_order")

class TasksRepository(
    private val taskDao: TaskDao,
    private val dataStore: DataStore<Preferences>
) {
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    val selectedDate: Flow<String> = dataStore.data.map { preferences ->
        preferences[SELECTED_DATE_KEY] ?: LocalDate.now().toString()
    }

    val sortOrder: Flow<SortOrder> = dataStore.data.map { preferences ->
        preferences[SORT_ORDER_KEY]
            ?.let { runCatching { SortOrder.valueOf(it) }.getOrNull() }
            ?: SortOrder.DATE_ASC
    }

    suspend fun saveSelectedDate(date: String) {
        dataStore.edit { it[SELECTED_DATE_KEY] = date }
    }

    suspend fun saveSortOrder(order: SortOrder) {
        dataStore.edit { it[SORT_ORDER_KEY] = order.name }
    }

    suspend fun getTask(id: Int): Task? = taskDao.getTask(id)

    suspend fun addTask(title: String, date: String, time: String, description: String) {
        taskDao.insert(
            Task(title = title, date = date, time = time, description = description)
        )
    }

    suspend fun updateTask(task: Task) = taskDao.update(task)

    suspend fun deleteTask(task: Task) = taskDao.delete(task)
}
