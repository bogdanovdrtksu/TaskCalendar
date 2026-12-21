package ru.university.taskcalendar.ui

import android.content.Intent
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.widget.TextView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import ru.university.taskcalendar.R
import ru.university.taskcalendar.model.Task
import ru.university.taskcalendar.viewmodel.TaskViewModel
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : AppCompatActivity() {

    private lateinit var taskAdapter: TaskAdapter
    private lateinit var calendarAdapter: CalendarDayAdapter
    private val viewModel: TaskViewModel by viewModels()

    private var currentMonth: YearMonth = YearMonth.now()
    private var selectedDate: LocalDate = LocalDate.now()

    private lateinit var tvMonthTitle: TextView
    private lateinit var tvSelectedDateTitle: TextView
    private lateinit var tvEmptyTasks: TextView
    private lateinit var recyclerViewTasks: RecyclerView
    private lateinit var recyclerViewCalendar: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvMonthTitle = findViewById(R.id.tvMonthTitle)
        tvSelectedDateTitle = findViewById(R.id.tvSelectedDateTitle)
        tvEmptyTasks = findViewById(R.id.tvEmptyTasks)
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks)
        recyclerViewCalendar = findViewById(R.id.recyclerViewCalendar)
        val fab = findViewById<FloatingActionButton>(R.id.fabAddTask)
        val btnPrev = findViewById<TextView>(R.id.btnPrevMonth)
        val btnNext = findViewById<TextView>(R.id.btnNextMonth)

        // Календарь
        calendarAdapter = CalendarDayAdapter { date ->
            selectedDate = date
            calendarAdapter.setSelected(date)
            updateSelectedDateHeader()
            loadTasksForSelectedDate()
        }
        recyclerViewCalendar.layoutManager = GridLayoutManager(this, 7)
        recyclerViewCalendar.adapter = calendarAdapter

        // Список задач выбранного дня
        taskAdapter = TaskAdapter { task ->
            val intent = Intent(this, TaskDetailActivity::class.java)
            intent.putExtra("task_id", task.id)
            startActivity(intent)
        }
        recyclerViewTasks.layoutManager = LinearLayoutManager(this)
        recyclerViewTasks.adapter = taskAdapter

        // Свайпы
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                val task = taskAdapter.getItemAt(position) ?: return
                if (direction == ItemTouchHelper.RIGHT) {
                    viewModel.toggleTaskDone(task)
                } else {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Удалить задачу?")
                        .setMessage("Вы уверены, что хотите удалить «${task.title}»?")
                        .setPositiveButton("Удалить") { _, _ ->
                            viewModel.deleteTask(task)
                        }
                        .setNegativeButton("Отмена") { _, _ ->
                            taskAdapter.notifyItemChanged(position)
                        }
                        .show()
                }
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerViewTasks)

        // Переключение месяцев
        btnPrev.setOnClickListener {
            currentMonth = currentMonth.minusMonths(1)
            refreshCalendar()
        }
        btnNext.setOnClickListener {
            currentMonth = currentMonth.plusMonths(1)
            refreshCalendar()
        }

        // FAB — создаём задачу на выбранную дату
        fab.setOnClickListener {
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra("preset_date", formatDate(selectedDate))
            startActivity(intent)
        }

        viewModel.seedDatabaseIfEmpty()
        refreshCalendar()
    }

    override fun onResume() {
        super.onResume()
        refreshCalendar()
        loadTasksForSelectedDate()
    }

    private fun refreshCalendar() {
        calendarAdapter.setMonth(currentMonth)
        calendarAdapter.setSelected(selectedDate)
        tvMonthTitle.text = formatMonthTitle(currentMonth)
        lifecycleScope.launch {
            val dates = viewModel.getDatesWithTasksInMonth(formatMonthPrefix(currentMonth))
            calendarAdapter.setDatesWithTasks(dates.toSet())
        }
    }

    private fun loadTasksForSelectedDate() {
        updateSelectedDateHeader()
        val dateStr = formatDate(selectedDate)
        viewModel.getTasksByDate(dateStr).observe(this) { tasks ->
            taskAdapter.submitList(tasks)
            tvEmptyTasks.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun updateSelectedDateHeader() {
        tvSelectedDateTitle.text = "Задачи на ${formatDate(selectedDate)}"
    }

    private fun formatDate(date: LocalDate): String =
        String.format("%04d-%02d-%02d", date.year, date.monthValue, date.dayOfMonth)

    private fun formatMonthPrefix(ym: YearMonth): String =
        String.format("%04d-%02d", ym.year, ym.monthValue)

    private fun formatMonthTitle(ym: YearMonth): String {
        val months = arrayOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )
        return "${months[ym.monthValue - 1]} ${ym.year}"
    }
}