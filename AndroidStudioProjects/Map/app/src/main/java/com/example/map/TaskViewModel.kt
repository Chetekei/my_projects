package com.example.map

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val categories: List<Category> = listOf(
        Category(name = "Work", iconName = "Work"),
        Category(name = "Personal", iconName = "Person"),
        Category(name = "Health", iconName = "Favorite"),
        Category(name = "Shopping", iconName = "ShoppingCart")
    ),
    val searchQuery: String = ""
)

class TaskViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    fun addTask(title: String, description: String, categoryId: String?, priority: TaskPriority, dueDate: LocalDate?) {
        val newTask = Task(
            title = title,
            description = description,
            categoryId = categoryId,
            priority = priority,
            dueDate = dueDate
        )
        _uiState.update { it.copy(tasks = it.tasks + newTask) }
    }

    fun toggleTaskCompletion(taskId: String) {
        _uiState.update { state ->
            state.copy(tasks = state.tasks.map {
                if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it
            })
        }
    }

    fun deleteTask(taskId: String) {
        _uiState.update { state ->
            state.copy(tasks = state.tasks.filter { it.id != taskId })
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
