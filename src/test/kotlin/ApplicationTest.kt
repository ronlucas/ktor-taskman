import com.lron.configureRouting
import com.lron.configureSerialization
import com.lron.model.MockTaskRepository
import com.lron.model.Priority
import com.lron.model.Status
import com.lron.model.Task
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlin.test.*

class ApplicationTest {

    private val mockRepo = MockTaskRepository()

    // A sample task to be used across tests
    private val sampleTask = Task(
        title = "Test Task",
        description = "A task for testing",
        priority = Priority.Medium,
        status = Status.NotStarted,
        dueDate = LocalDate(2024, 1, 1)
    )

    @Test
    fun `test task routes`() = testApplication {
        // Configure the application with the mock repository for this test run
        application {
            configureSerialization()
            configureRouting(mockRepo)
        }

        // Clean the repository before each full test run
        mockRepo.clear()

        // 1. Initially, there should be no tasks
        client.get("/tasks").apply {
            assertEquals(HttpStatusCode.OK, status)
            assertEquals("[]", bodyAsText())
        }

        // 2. Test creating a new task
        var createdTask: Task? = null
        client.post("/tasks") {
            contentType(ContentType.Application.Json)
            setBody(Json.encodeToString(sampleTask))
        }.apply {
            assertEquals(HttpStatusCode.Created, status)
            val responseBody = bodyAsText()
            createdTask = Json.decodeFromString<Task>(responseBody)
            assertNotNull(createdTask)
            assertNotNull(createdTask.id, "Created task must have an ID")
            assertEquals(sampleTask.title, createdTask.title)
        }

        // 3. Test creating a task with a duplicate title
        client.post("/tasks") {
            contentType(ContentType.Application.Json)
            setBody(Json.encodeToString(sampleTask.copy(description = "A different description")))
        }.apply {
            assertEquals(HttpStatusCode.Conflict, status)
        }

        // 4. Test retrieving all tasks (should be one now)
        client.get("/tasks").apply {
            assertEquals(HttpStatusCode.OK, status)
            val tasks = Json.decodeFromString<List<Task>>(bodyAsText())
            assertEquals(1, tasks.size)
            assertEquals(createdTask?.id, tasks[0].id)
        }

        // 5. Test retrieving the created task by its ID
        val taskId = checkNotNull(createdTask?.id)
        client.get("/tasks/$taskId").apply {
            assertEquals(HttpStatusCode.OK, status)
            val fetchedTask = Json.decodeFromString<Task>(bodyAsText())
            assertEquals(taskId, fetchedTask.id)
            assertEquals(sampleTask.title, fetchedTask.title)
        }

        // 6. Test retrieving a non-existent task
        client.get("/tasks/non-existent-id").apply {
            assertEquals(HttpStatusCode.NotFound, status)
        }

        // 7. Test retrieving tasks by priority
        client.get("/tasks/by-priority/Medium").apply {
            assertEquals(HttpStatusCode.OK, status)
            val tasks = Json.decodeFromString<List<Task>>(bodyAsText())
            assertEquals(1, tasks.size)
            assertEquals(Priority.Medium, tasks[0].priority)
        }

        // 8. Test deleting the task
        client.delete("/tasks/$taskId").apply {
            assertEquals(HttpStatusCode.NoContent, status)
        }

        // 9. Verify the task is gone
        client.get("/tasks/$taskId").apply {
            assertEquals(HttpStatusCode.NotFound, status)
        }

        // 10. Test deleting a non-existent task
        client.delete("/tasks/$taskId").apply {
            assertEquals(HttpStatusCode.NotFound, status)
        }
    }
}
