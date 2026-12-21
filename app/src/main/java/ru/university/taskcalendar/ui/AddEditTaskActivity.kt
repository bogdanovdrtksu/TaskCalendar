package ru.university.taskcalendar.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import ru.university.taskcalendar.NotificationScheduler
import ru.university.taskcalendar.R
import ru.university.taskcalendar.model.Task
import ru.university.taskcalendar.viewmodel.TaskViewModel
import java.util.Calendar

class AddEditTaskActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private lateinit var tilTitle: TextInputLayout
    private lateinit var etTitle: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etDate: TextInputEditText
    private lateinit var etTime: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var toolbar: MaterialToolbar

    private var taskId: Int = -1
    private var existingTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_task)

        viewModel = androidx.lifecycle.ViewModelProvider(this)[TaskViewModel::class.java]

        tilTitle = findViewById(R.id.tilTitle)
        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        btnSave = findViewById(R.id.btnSave)
        toolbar = findViewById(R.id.toolbar)

        taskId = intent.getIntExtra("task_id", -1)
        val presetDate = intent.getStringExtra("preset_date")

        toolbar.setNavigationOnClickListener { finish() }

        if (taskId != -1) {
            toolbar.title = "Редактирование задачи"
            lifecycleScope.launch {
                val task = viewModel.getTaskById(taskId)
                if (task != null) {
                    existingTask = task
                    etTitle.setText(task.title)
                    etDescription.setText(task.description)
                    etDate.setText(task.date)
                    etTime.setText(task.time)
                }
            }
        } else {
            toolbar.title = "Новая задача"
            if (!presetDate.isNullOrBlank()) {
                etDate.setText(presetDate)
            }
        }

        etDate.setOnClickListener { showDatePicker() }
        etTime.setOnClickListener { showTimePicker() }
        btnSave.setOnClickListener { saveTask() }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        val current = etDate.text?.toString()
        if (!current.isNullOrBlank()) {
            val parts = current.split("-")
            if (parts.size == 3) {
                cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
            }
        }
        DatePickerDialog(this, { _, year, month, day ->
            etDate.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showTimePicker() {
        val cal = Calendar.getInstance()
        val current = etTime.text?.toString()
        if (!current.isNullOrBlank()) {
            val parts = current.split(":")
            if (parts.size == 2) {
                cal.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                cal.set(Calendar.MINUTE, parts[1].toInt())
            }
        }
        TimePickerDialog(this, { _, hour, minute ->
            etTime.setText(String.format("%02d:%02d", hour, minute))
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
    }

    private fun saveTask() {
        val title = etTitle.text?.toString()?.trim().orEmpty()
        val description = etDescription.text?.toString()?.trim().orEmpty()
        val date = etDate.text?.toString()?.trim().orEmpty()
        val time = etTime.text?.toString()?.trim().orEmpty()

        if (title.isEmpty()) {
            tilTitle.error = "Введите название задачи"
            return
        }
        tilTitle.error = null

        if (date.isEmpty()) {
            Toast.makeText(this, "Выберите дату", Toast.LENGTH_SHORT).show()
            return
        }

        if (existingTask != null) {
            NotificationScheduler.cancel(this, existingTask!!.id)
            val updated = existingTask!!.copy(
                title = title,
                description = description,
                date = date,
                time = time
            )
            viewModel.updateTask(updated)
            NotificationScheduler.schedule(this, updated)
        } else {
            val newTask = Task(
                title = title,
                description = description,
                date = date,
                time = time,
                isDone = false
            )
            viewModel.addTask(newTask)
            val tempId = (title + date + time).hashCode()
            NotificationScheduler.schedule(this, newTask.copy(id = tempId))
        }
        Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show()
        finish()
    }
}