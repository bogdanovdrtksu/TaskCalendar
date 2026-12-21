package ru.university.taskcalendar.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import ru.university.taskcalendar.R
import ru.university.taskcalendar.model.Task

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TaskAdapter
    private val tasks = mutableListOf(
        Task(1, "Покормить кота", "Купить влажный корм и наполнитель", "2026-12-22", false),
        Task(2, "Лабораторная по Android", "Доделать RecyclerView до пятницы", "2026-12-23", false),
        Task(3, "Позвонить маме", "Обсудить выходные", "2026-12-24", true),
        Task(4, "Тренировка", "Бег 3 км вечером", "2026-12-25", false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewTasks)
        val fab = findViewById<FloatingActionButton>(R.id.fabAddTask)

        adapter = TaskAdapter(tasks) { task ->
            val intent = Intent(this, TaskDetailActivity::class.java)
            intent.putExtra("task_id", task.id)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fab.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
    }
}