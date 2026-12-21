package ru.university.taskcalendar.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.university.taskcalendar.R
import java.time.LocalDate
import java.time.YearMonth

class CalendarDayAdapter(
    private val onDayClick: (LocalDate) -> Unit
) : RecyclerView.Adapter<CalendarDayAdapter.DayViewHolder>() {

    private var yearMonth: YearMonth = YearMonth.now()
    private var selectedDate: LocalDate = LocalDate.now()
    private var datesWithTasks: Set<String> = emptySet()

    private var cells: List<LocalDate?> = emptyList()

    init {
        rebuildCells()
    }

    fun setMonth(newMonth: YearMonth) {
        yearMonth = newMonth
        rebuildCells()
        notifyDataSetChanged()
    }

    fun setSelected(date: LocalDate) {
        selectedDate = date
        notifyDataSetChanged()
    }

    fun setDatesWithTasks(dates: Set<String>) {
        datesWithTasks = dates
        notifyDataSetChanged()
    }

    private fun rebuildCells() {
        val firstDay = yearMonth.atDay(1)
        val daysInMonth = yearMonth.lengthOfMonth()
        val dayOfWeek = firstDay.dayOfWeek.value // 1 = Monday, 7 = Sunday
        val leadingEmpty = dayOfWeek - 1

        val list = mutableListOf<LocalDate?>()
        repeat(leadingEmpty) { list.add(null) }
        for (day in 1..daysInMonth) {
            list.add(yearMonth.atDay(day))
        }
        cells = list
    }

    class DayViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDay: TextView = view.findViewById(R.id.tvDayNumber)
        val tvDot: View = view.findViewById(R.id.viewDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return DayViewHolder(view)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val date = cells[position]
        if (date == null) {
            holder.tvDay.text = ""
            holder.tvDot.visibility = View.INVISIBLE
            holder.itemView.setOnClickListener(null)
            holder.tvDay.setBackgroundColor(Color.TRANSPARENT)
            return
        }

        holder.tvDay.text = date.dayOfMonth.toString()

        val isSelected = date == selectedDate
        val today = LocalDate.now()
        val isToday = date == today

        if (isSelected) {
            holder.tvDay.setBackgroundResource(R.drawable.bg_day_selected)
            holder.tvDay.setTextColor(Color.WHITE)
        } else if (isToday) {
            holder.tvDay.setBackgroundResource(R.drawable.bg_day_today)
            holder.tvDay.setTextColor(
                androidx.core.content.ContextCompat.getColor(holder.itemView.context, R.color.mint_primary)
            )
        } else {
            holder.tvDay.setBackgroundColor(Color.TRANSPARENT)
            holder.tvDay.setTextColor(
                androidx.core.content.ContextCompat.getColor(holder.itemView.context, R.color.black)
            )
        }

        val dateStr = String.format("%04d-%02d-%02d", date.year, date.monthValue, date.dayOfMonth)
        holder.tvDot.visibility = if (datesWithTasks.contains(dateStr)) View.VISIBLE else View.INVISIBLE

        holder.itemView.setOnClickListener { onDayClick(date) }
    }

    override fun getItemCount(): Int = cells.size
}