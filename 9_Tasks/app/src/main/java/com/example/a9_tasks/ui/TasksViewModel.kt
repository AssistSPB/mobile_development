package com.example.a9_tasks.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.example.a9_tasks.TasksApplication
import com.example.a9_tasks.data.SortOrder
import com.example.a9_tasks.data.Task
import com.example.a9_tasks.data.TasksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TasksUiState {
    data object Loading : TasksUiState
    data class Success(
        val tasks: List<Task>,
        val selectedDate: String,
        val sortOrder: SortOrder,
        val showAllDates: Boolean
    ) : TasksUiState
}

class TasksViewModel(
    private val repository: TasksRepository
) : ViewModel() {

    private val showAllDates = MutableStateFlow(true)

    val tasksUiState = combine(
        repository.allTasks,
        repository.selectedDate,
        repository.sortOrder,
        showAllDates
    ) { tasks, selectedDate, sortOrder, allDates ->
        val sorted = when (sortOrder) {
            SortOrder.DATE_ASC -> tasks.sortedWith(
                compareBy<Task> { it.date }.thenBy { it.time }
            )
            SortOrder.DATE_DESC -> tasks.sortedWith(
                compareByDescending<Task> { it.date }.thenByDescending { it.time }
            )
            SortOrder.TITLE_ASC -> tasks.sortedWith(
                compareBy<Task> { it.title.lowercase() }.thenBy { it.date }.thenBy { it.time }
            )
            SortOrder.TITLE_DESC -> tasks.sortedWith(
                compareByDescending<Task> { it.title.lowercase() }
                    .thenBy { it.date }.thenBy { it.time }
            )
        }
        val visible = if (allDates) sorted else sorted.filter { it.date == selectedDate }
        TasksUiState.Success(visible, selectedDate, sortOrder, allDates)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TasksUiState.Loading
    )

    var editTitle by mutableStateOf("")
        private set
    var editDate by mutableStateOf("")
        private set
    var editTime by mutableStateOf("12:00")
        private set
    var editDescription by mutableStateOf("")
        private set

    private var editingId: Int? = null

    fun selectDate(date: String) {
        viewModelScope.launch { repository.saveSelectedDate(date) }
    }

    fun setSortOrder(order: SortOrder) {
        viewModelScope.launch { repository.saveSortOrder(order) }
    }

    fun toggleShowAllDates() {
        showAllDates.value = !showAllDates.value
    }

    suspend fun getTask(id: Int): Task? = repository.getTask(id)

    suspend fun prepareEdit(taskId: Int, defaultDate: String) {
        val task = if (taskId == 0) null else repository.getTask(taskId)
        editingId = task?.id
        editTitle = task?.title ?: ""
        editDate = task?.date ?: defaultDate
        editTime = task?.time ?: "12:00"
        editDescription = task?.description ?: ""
    }

    fun updateEditTitle(value: String) { editTitle = value }
    fun updateEditDate(value: String) { editDate = value }
    fun updateEditTime(value: String) { editTime = value }
    fun updateEditDescription(value: String) { editDescription = value }

    fun saveEdit() {
        if (editTitle.isBlank()) return
        val title = editTitle.trim()
        val description = editDescription.trim()
        val id = editingId
        val date = editDate
        val time = editTime
        viewModelScope.launch {
            if (id == null) {
                repository.addTask(title, date, time, description)
            } else {
                repository.updateTask(
                    Task(id = id, title = title, date = date, time = time, description = description)
                )
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    companion object {
        fun provideFactory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(
                    extras[ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY]
                ) as TasksApplication
                return TasksViewModel(application.container.tasksRepository) as T
            }
        }
    }
}
