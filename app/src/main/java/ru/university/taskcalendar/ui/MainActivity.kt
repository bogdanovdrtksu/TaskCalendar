package ru.university.taskcalendar.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SearchView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import ru.university.taskcalendar.NotificationScheduler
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

    private var currentTasks: List<Task> = emptyList()
    private var currentQuery: String = ""
    private var currentSort: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val isDark = prefs.getBoolean("dark_theme", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        setContentView(R.layout.activity_main)

        NotificationScheduler.createNotificationChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        tvMonthTitle = findViewById(R.id.tvMonthTitle)
        tvSelectedDateTitle = findViewById(R.id.tvSelectedDateTitle)
        tvEmptyTasks = findViewById(R.id.tvEmptyTasks)
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks)
        recyclerViewCalendar = findViewById(R.id.recyclerViewCalendar)
        val fab = findViewById<FloatingActionButton>(R.id.fabAddTask)
        val btnPrev = findViewById<TextView>(R.id.btnPrevMonth)
        val btnNext = findViewById<TextView>(R.id.btnNextMonth)
        val btnSettings = findViewById<TextView>(R.id.btnSettings)
        val searchView = findViewById<SearchView>(R.id.searchView)
        val spinnerSort = findViewById<Spinner>(R.id.spinnerSort)

        // Календарь
        calendarAdapter = CalendarDayAdapter { date ->
            selectedDate = date
            calendarAdapter.setSelected(date)
            updateSelectedDateHeader()
            loadTasksForSelectedDate()
        }
        recyclerViewCalendar.layoutManager = GridLayoutManager(this, 7)
        recyclerViewCalendar.adapter = calendarAdapter

        // Список задач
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
                            NotificationScheduler.cancel(this@MainActivity, task.id)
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

        // FAB
        fab.setOnClickListener {
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra("preset_date", formatDate(selectedDate))
            startActivity(intent)
        }

        // Настройки
        btnSettings.setOnClickListener {
            val checked = prefs.getBoolean("dark_theme", false)
            AlertDialog.Builder(this)
                .setTitle("Настройки")
                .setMultiChoiceItems(arrayOf("Тёмная тема"), booleanArrayOf(checked)) { _, _, isChecked ->
                    prefs.edit().putBoolean("dark_theme", isChecked).apply()
                    AppCompatDelegate.setDefaultNightMode(
                        if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                    )
                }
                .setPositiveButton("ОК", null)
                .show()
        }

        // Поиск
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty()
                applyFilterAndSort()
                return true
            }
        })

        // Сортировка
        val options = arrayOf("По дате", "По алфавиту", "Сначала невыполненные")
        spinnerSort.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
        spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentSort = position
                applyFilterAndSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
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
            currentTasks = tasks
            applyFilterAndSort()
        }
    }

    private fun applyFilterAndSort() {
        var list = currentTasks
        if (currentQuery.isNotBlank()) {
            list = list.filter { it.title.contains(currentQuery, ignoreCase = true) }
        }
        list = when (currentSort) {
            1 -> list.sortedBy { it.title.lowercase() }
            2 -> list.sortedWith(compareBy<Task> { it.isDone }.thenBy { it.date }.thenBy { it.time })
            else -> list.sortedWith(compareBy<Task> { it.date }.thenBy { it.time })
        }
        taskAdapter.submitList(list)
        tvEmptyTasks.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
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