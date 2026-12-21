package ru.university.taskcalendar.ui

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import ru.university.taskcalendar.R

class TaskDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)

        val taskId = intent.getIntExtra("task_id", -1)
        findViewById<TextView>(R.id.tvTaskId).text = "ID задачи: $taskId"
    }
}