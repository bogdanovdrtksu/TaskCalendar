package ru.university.taskcalendar.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch
import ru.university.taskcalendar.R
import ru.university.taskcalendar.viewmodel.TaskViewModel

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private var taskId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)

        viewModel = androidx.lifecycle.ViewModelProvider(this)[TaskViewModel::class.java]
        taskId = intent.getIntExtra("task_id", -1)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDetail)
        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvDesc = findViewById<TextView>(R.id.tvDetailDescription)
        val tvDate = findViewById<TextView>(R.id.tvDetailDate)
        val tvStatus = findViewById<TextView>(R.id.tvDetailStatus)

        toolbar.setNavigationOnClickListener { finish() }

        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_edit) {
                val intent = Intent(this, AddEditTaskActivity::class.java)
                intent.putExtra("task_id", taskId)
                startActivity(intent)
                true
            } else false
        }

        lifecycleScope.launch {
            val task = viewModel.getTaskById(taskId)
            if (task != null) {
                tvTitle.text = task.title
                tvDesc.text = task.description.ifBlank { "Без описания" }
                tvDate.text = "Дата: ${task.date} ${task.time}"
                tvStatus.text = if (task.isDone) "Статус: Выполнено" else "Статус: Не выполнено"
                tvStatus.setTextColor(
                    if (task.isDone) 0xFF2E7D32.toInt() else 0xFFC62828.toInt()
                )
            }
        }
    }
}