package ru.university.taskcalendar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.university.taskcalendar.data.AppDatabase
import ru.university.taskcalendar.data.TaskRepository
import ru.university.taskcalendar.model.Task

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    val allTasks: LiveData<List<Task>>

    init {
        val dao = AppDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(dao)
        allTasks = repository.allTasks
    }

    fun getTasksByDate(date: String): LiveData<List<Task>> {
        return repository.getTasksByDate(date)
    }

    fun addTask(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.update(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(task)
        }
    }

    fun seedDatabaseIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = repository.allTasks.value
            if (existing.isNullOrEmpty()) {
                val testTasks = listOf(
                    Task(title = "Покормить кота", description = "Купить влажный корм и наполнитель", date = "2026-12-22", time = "09:00"),
                    Task(title = "Лабораторная по Android", description = "Доделать RecyclerView до пятницы", date = "2026-12-23", time = "14:30"),
                    Task(title = "Позвонить маме", description = "Обсудить выходные", date = "2026-12-24", time = "18:00", isDone = true),
                    Task(title = "Тренировка", description = "Бег 3 км вечером", date = "2026-12-25", time = "20:00")
                )
                testTasks.forEach {
                    repository.insert(it)
                }
                android.util.Log.d("TaskDB", "Seeded ${testTasks.size} tasks into database")
            }
            android.util.Log.d("TaskDB", "Current tasks count: ${repository.allTasks.value?.size ?: 0}")
        }
    }
}