package com.lron.routes

import com.lron.model.Priority
import com.lron.model.Task
import com.lron.model.TaskRepository
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.SerializationException

fun Route.taskRouting(repository: TaskRepository) {
    route("/tasks") {
        // GET /tasks - Retrieve all tasks (bulk)
        get {
            call.respond(repository.allTasks())
        }

        // GET /tasks/{id} - Retrieve a task by its ID
        get("/{id}") {
            val id = call.parameters["id"]
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, "ID parameter is missing")
                return@get
            }

            val task = repository.taskById(id)
            if (task == null) {
                call.respond(HttpStatusCode.NotFound, "Task with ID $id not found")
                return@get
            }
            call.respond(task)
        }

        // GET /tasks/by-priority/{priority} - Retrieve tasks by priority
        get("/by-priority/{priority}") {
            val priorityAsText = call.parameters["priority"]
            if (priorityAsText == null) {
                call.respond(HttpStatusCode.BadRequest, "Priority parameter is missing")
                return@get
            }
            try {
                val priority = Priority.valueOf(priorityAsText)
                val tasks = repository.tasksByPriority(priority)
                call.respond(tasks) // Responding with an empty list is better than 404
            } catch (ex: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, "Invalid priority value: '$priorityAsText'")
            }
        }

        // POST /tasks - Create a new task
        post {
            try {
                val task = call.receive<Task>()
                val savedTask = repository.addTask(task)
                call.respond(HttpStatusCode.Created, savedTask) // Respond with the created task
            } catch (ex: IllegalStateException) {
                call.respond(HttpStatusCode.Conflict, ex.message ?: "Task could not be created")
            } catch (ex: SerializationException) {
                call.respond(HttpStatusCode.BadRequest, "Invalid task format")
            }
        }

        // DELETE /tasks/{id} - Remove a task by its ID
        delete("/{id}") {
            val id = call.parameters["id"]
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, "ID parameter is missing")
                return@delete
            }

            if (repository.removeTask(id)) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respond(HttpStatusCode.NotFound, "Task with ID $id not found")
            }
        }
    }
}