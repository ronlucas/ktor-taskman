package com.lron.model

interface TaskRepository {
    suspend fun allTasks(): List<Task>
    suspend fun taskById(id: String): Task?
    suspend fun tasksByPriority(priority: Priority): List<Task>
    suspend fun addTask(task: Task): Task
    suspend fun removeTask(id: String): Boolean
}
