package com.lron

import com.lron.model.TaskRepository
import com.lron.routes.taskRouting
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.routing.*

fun Application.configureRouting(repository: TaskRepository) {
    routing {
        staticResources("/static", "static")
        //updated implementation
        taskRouting(repository)
    }
}
