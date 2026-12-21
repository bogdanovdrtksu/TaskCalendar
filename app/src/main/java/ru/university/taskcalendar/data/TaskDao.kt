package ru.university.taskcalendar.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import ru.university.taskcalendar.model.Task

@Dao
interface TaskDao {

    @Insert
    suspend fun insert(task: Task)

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("SELECT * FROM tasks ORDER BY date ASC, time ASC")
    fun getAllTasks(): LiveData<List<Task>>

    @Query("SELECT * FROM tasks WHERE date = :selectedDate ORDER BY time ASC")
    fun getTasksByDate(selectedDate: String): LiveData<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Int): Task?

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getTasksCount(): Int

    @Query("SELECT DISTINCT date FROM tasks WHERE date LIKE :monthPrefix || '%'")
    suspend fun getDatesWithTasksInMonth(monthPrefix: String): List<String>

    @Query("SELECT COUNT(*) FROM tasks WHERE date = :selectedDate")
    suspend fun getTaskCountByDate(selectedDate: String): Int
}