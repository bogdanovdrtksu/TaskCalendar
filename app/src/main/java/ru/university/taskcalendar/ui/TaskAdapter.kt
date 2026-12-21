package ru.university.taskcalendar.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.university.taskcalendar.R
import ru.university.taskcalendar.model.Task

class TaskAdapter(
    private val onItemClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private var tasks: List<Task> = emptyList()

    fun submitList(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }

    fun getItemAt(position: Int): Task? = tasks.getOrNull(position)

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTaskTitle)
        val tvDescription: TextView = view.findViewById(R.id.tvTaskDescription)
        val tvDate: TextView = view.findViewById(R.id.tvTaskDate)
        val tvStatus: TextView = view.findViewById(R.id.tvTaskStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.tvTitle.text = task.title
        holder.tvDescription.text = task.description
        holder.tvDate.text = if (task.time.isNotBlank()) "${task.date} ${task.time}" else task.date
        holder.tvStatus.text = if (task.isDone) "Выполнено" else "Не выполнено"
        holder.tvStatus.setTextColor(if (task.isDone) 0xFF2E7D32.toInt() else 0xFFC62828.toInt())
        holder.itemView.setOnClickListener { onItemClick(task) }
    }

    override fun getItemCount(): Int = tasks.size
}