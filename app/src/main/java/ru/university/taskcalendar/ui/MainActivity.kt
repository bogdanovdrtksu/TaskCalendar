package ru.university.taskcalendar.ui

import android.content.Intent
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import ru.university.taskcalendar.R
import ru.university.taskcalendar.model.Task
import ru.university.taskcalendar.viewmodel.TaskViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TaskAdapter
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewTasks)
        val fab = findViewById<FloatingActionButton>(R.id.fabAddTask)

        adapter = TaskAdapter { task ->
            val intent = Intent(this, TaskDetailActivity::class.java)
            intent.putExtra("task_id", task.id)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        viewModel.allTasks.observe(this) { tasks ->
            adapter.submitList(tasks)
        }

        viewModel.seedDatabaseIfEmpty()

        fab.setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java))
        }

        // Свайпы
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                val task = adapter.getItemAt(position) ?: return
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
                            adapter.notifyItemChanged(position)
                        }
                        .show()
                }
            }

            override fun onChildDraw(c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
                                     dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView)
    }
}