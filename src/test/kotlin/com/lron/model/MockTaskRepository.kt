package com.lron.model

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * A mock implementation of the TaskRepository for testing purposes.
 * It uses an in-memory map to simulate database storage, allowing for fast
 * and isolated testing of API routes without a real database connection.
 */
class MockTaskRepository : TaskRepository {
    private val tasks = ConcurrentHashMap<String, Task>()

    fun clear() = tasks.clear()

    override suspend fun allTasks(): List<Task> = tasks.values.toList()

    override suspend fun taskById(id: String): Task? = tasks[id]

    override suspend fun tasksByPriority(priority: Priority): List<Task> =
        tasks.values.filter { it.priority == priority }

    private fun taskByTitle(title: String): Task? =
        tasks.values.find { it.title.equals(title, ignoreCase = true) }

    override suspend fun addTask(task: Task): Task {
        if (taskByTitle(task.title) != null) {
            throw IllegalStateException("Task with title '${task.title}' already exists.")
        }
        // Assign a new ID and add it to the map
        val newId = task.id ?: UUID.randomUUID().toString()
        val savedTask = task.copy(id = newId)
        tasks[newId] = savedTask
        return savedTask
    }

    override suspend fun removeTask(id: String): Boolean {
        return tasks.remove(id) != null
    }
}
