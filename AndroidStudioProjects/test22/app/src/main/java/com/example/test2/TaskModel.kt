package com.example.test2

import androidx.compose.runtime.Immutable
import java.util.UUID

@Immutable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val category: String = "General",
    val dueDate: Long? = null
)

enum class Priority {
    LOW, MEDIUM, HIGH
}
