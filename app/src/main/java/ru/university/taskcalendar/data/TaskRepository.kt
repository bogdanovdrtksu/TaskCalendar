package ru.university.taskcalendar.data

import androidx.lifecycle.LiveData
import ru.university.taskcalendar.model.Task

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: LiveData<List<Task>> = taskDao.getAllTasks()

    fun getTasksByDate(date: String): LiveData<List<Task>> = taskDao.getTasksByDate(date)

    suspend fun getTaskById(id: Int): Task? = taskDao.getTaskById(id)

    suspend fun insert(task: Task) = taskDao.insert(task)

    suspend fun update(task: Task) = taskDao.update(task)

    suspend fun delete(task: Task) = taskDao.delete(task)

    suspend fun getTasksCount(): Int = taskDao.getTasksCount()

    suspend fun getDatesWithTasksInMonth(monthPrefix: String): List<String> =
        taskDao.getDatesWithTasksInMonth(monthPrefix)

    suspend fun getTaskCountByDate(date: String): Int =
        taskDao.getTaskCountByDate(date)
}