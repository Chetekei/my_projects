package com.example.test2

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val categories: List<String> = listOf("All", "Work", "Personal", "Health", "Shopping"),
    val selectedCategory: String = "All"
)

class TaskViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        // Initial data
        _uiState.update { 
            it.copy(tasks = listOf(
                Task(title = "Welcome to TaskFlow", description = "Get things done!"),
                Task(title = "Create a task", category = "Work"),
                Task(title = "Go for a run", category = "Health", priority = Priority.HIGH)
            ))
        }
    }

    fun addTask(task: Task) {
        _uiState.update { it.copy(tasks = it.tasks + task) }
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

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }
}
