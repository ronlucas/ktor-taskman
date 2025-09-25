package com.lron.model

import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.eq
import org.litote.kmongo.reactivestreams.KMongo
import java.util.UUID

class MongoTaskRepository : TaskRepository {
    private val client = KMongo.createClient("mongodb://root:example@localhost:27017").coroutine
    private val database = client.getDatabase("taskman")
    private val collection = database.getCollection<Task>("tasks")

    override suspend fun allTasks(): List<Task> = collection.find().toList()

    override suspend fun taskById(id: String): Task? = collection.findOneById(id)

    override suspend fun tasksByPriority(priority: Priority): List<Task> =
        collection.find(Task::priority eq priority).toList()

    override suspend fun addTask(task: Task): Task {
        if (taskByTitle(task.title) != null) {
            throw IllegalStateException("Task with title '${task.title}' already exists.")
        }
        val taskToInsert = if (task.id == null) {
            task.copy(id = UUID.randomUUID().toString())
        } else {
            task
        }
        collection.insertOne(taskToInsert)
        return taskToInsert
    }

    override suspend fun removeTask(id: String): Boolean {
        val result = collection.deleteOneById(id)
        return result.deletedCount == 1L
    }

    private suspend fun taskByTitle(title: String): Task? = collection.findOne(Task::title eq title)
}
