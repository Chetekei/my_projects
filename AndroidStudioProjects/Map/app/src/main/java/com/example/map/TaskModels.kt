package com.example.map

import java.time.LocalDate
import java.util.UUID

enum class TaskPriority {
    LOW, MEDIUM, HIGH
}

data class Category(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val iconName: String
)

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val categoryId: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: LocalDate? = null,
    val isCompleted: Boolean = false,
    val isDeleted: Boolean = false
)
