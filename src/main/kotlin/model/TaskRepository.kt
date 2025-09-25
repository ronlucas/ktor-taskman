import com.lron.model.Priority
import com.lron.model.Task
import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.eq
import org.litote.kmongo.reactivestreams.KMongo

/**
 * A repository for managing [Task] objects in a MongoDB database.
 *
 * This singleton object handles all data access logic, including creating, retrieving,
 * and deleting tasks. It connects to a MongoDB instance specified by the
 * hardcoded connection string.
 *
 * Note: For production environments, it is recommended to externalize the
 * connection string into a configuration file rather than hardcoding it.
 */
object TaskRepository {
    private val client = KMongo.createClient("mongodb://root:example@localhost:27017").coroutine
    private val database = client.getDatabase("taskman")
    private val collection = database.getCollection<Task>("tasks")

    /**
     * Retrieves all tasks from the database.
     * @return A list of all [Task] objects.
     */
    suspend fun allTasks(): List<Task> = collection.find().toList()

    /**
     * Finds a single task by its unique ID.
     * @param id The unique identifier (_id) of the task.
     * @return The found [Task], or `null` if no task with the given ID exists.
     */
    suspend fun taskById(id: String): Task? = collection.findOneById(id)

    /**
     * Retrieves all tasks that match a specific priority level.
     * @param priority The [Priority] to filter by.
     * @return A list of [Task] objects matching the priority.
     */
    suspend fun tasksByPriority(priority: Priority): List<Task> = collection.find(Task::priority eq priority).toList()

    /**
     * Adds a new task to the database.
     *
     * Before adding, it checks to ensure no other task with the same title already exists.
     * @param task The [Task] object to add. The `id` should be `null` as MongoDB will generate it.
     * @throws IllegalStateException if a task with the same title already exists.
     */
    suspend fun addTask(task: Task) {
        // Ensure we don't have a task with the same title before inserting
        if (taskByTitle(task.title) != null) {
            throw IllegalStateException("Task with title '${task.title}' already exists.")
        }
        collection.insertOne(task)
    }

    /**
     * Removes a task from the database by its unique ID.
     * @param id The unique identifier (_id) of the task to remove.
     * @return `true` if a task was successfully deleted, `false` otherwise.
     */
    suspend fun removeTask(id: String): Boolean {
        val result = collection.deleteOneById(id)
        return result.deletedCount == 1L
    }

    /**
     * Finds a single task by its title.
     * This is a private helper function to prevent creating tasks with duplicate titles.
     * @param title The title of the task to find.
     * @return The found [Task], or `null` if no task with the given title exists.
     */
    private suspend fun taskByTitle(title: String): Task? = collection.findOne(Task::title eq title)
}