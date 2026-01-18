package com.example.todo.ui.common

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todo.R
import com.example.todo.data.preferences.SettingsPrefs
import com.example.todo.data.entity.Priority
import com.example.todo.data.entity.Task
import com.example.todo.data.entity.TaskStatus
import com.example.todo.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskCheckedChange: (Task, Boolean) -> Unit,
    private val showCheckbox: Boolean = true
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())

        fun bind(task: Task) {
            binding.apply {
                applyDensity()

                // 标题
                title.text = task.title

                // 已完成状态
                val isCompleted = task.status == TaskStatus.COMPLETED
                checkbox.setOnCheckedChangeListener(null)
                checkbox.isChecked = isCompleted
                checkbox.visibility = if (showCheckbox) View.VISIBLE else View.GONE
                checkbox.isEnabled = showCheckbox

                if (isCompleted) {
                    title.paintFlags = title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    title.alpha = 0.6f
                } else {
                    title.paintFlags = title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    title.alpha = 1.0f
                }

                // 备注
                if (task.note.isNotBlank()) {
                    note.text = task.note
                    note.visibility = View.VISIBLE
                } else {
                    note.visibility = View.GONE
                }

                // 优先级和到期时间
                val showTags = task.priority != Priority.NONE || task.dueDate != null
                tagsContainer.visibility = if (showTags) View.VISIBLE else View.GONE

                // 优先级
                if (task.priority != Priority.NONE) {
                    priorityChip.visibility = View.VISIBLE
                    when (task.priority) {
                        Priority.HIGH -> {
                            priorityChip.text = root.context.getString(R.string.priority_high)
                            priorityChip.setChipBackgroundColorResource(R.color.priority_high)
                        }
                        Priority.MEDIUM -> {
                            priorityChip.text = root.context.getString(R.string.priority_medium)
                            priorityChip.setChipBackgroundColorResource(R.color.priority_medium)
                        }
                        Priority.LOW -> {
                            priorityChip.text = root.context.getString(R.string.priority_low)
                            priorityChip.setChipBackgroundColorResource(R.color.priority_low)
                        }
                        else -> priorityChip.visibility = View.GONE
                    }
                } else {
                    priorityChip.visibility = View.GONE
                }

                // 到期时间
                if (task.dueDate != null) {
                    dueChip.visibility = View.VISIBLE
                    val dueDate = Date(task.dueDate)
                    val today = Calendar.getInstance()
                    val dueCal = Calendar.getInstance().apply { time = dueDate }

                    dueChip.text = when {
                        isSameDay(today, dueCal) -> root.context.getString(R.string.today)
                        isTomorrow(today, dueCal) -> root.context.getString(R.string.tomorrow)
                        dueDate.before(Date()) -> root.context.getString(R.string.overdue)
                        else -> dateFormat.format(dueDate)
                    }

                    if (dueDate.before(Date()) && !isCompleted) {
                        dueChip.setChipBackgroundColorResource(R.color.priority_high)
                    }
                } else {
                    dueChip.visibility = View.GONE
                }

                // 置顶
                pinIcon.visibility = if (task.isPinned) View.VISIBLE else View.GONE

                // 点击事件
                card.setOnClickListener { onTaskClick(task) }
                if (showCheckbox) {
                    checkbox.setOnCheckedChangeListener { _, isChecked ->
                        if (isChecked != (task.status == TaskStatus.COMPLETED)) {
                            onTaskCheckedChange(task, isChecked)
                        }
                    }
                }
            }
        }

        private fun applyDensity() {
            val density = SettingsPrefs.getListDensity(binding.root.context)
            val resources = binding.root.resources
            val horizontalMargin = if (density == SettingsPrefs.DENSITY_COMPACT) {
                resources.getDimensionPixelSize(R.dimen.card_margin_horizontal_compact)
            } else {
                resources.getDimensionPixelSize(R.dimen.card_margin_horizontal)
            }
            val verticalMargin = if (density == SettingsPrefs.DENSITY_COMPACT) {
                resources.getDimensionPixelSize(R.dimen.card_margin_vertical_compact)
            } else {
                resources.getDimensionPixelSize(R.dimen.card_margin_vertical)
            }
            val padding = if (density == SettingsPrefs.DENSITY_COMPACT) {
                resources.getDimensionPixelSize(R.dimen.card_padding_compact)
            } else {
                resources.getDimensionPixelSize(R.dimen.card_padding)
            }

            val params = binding.card.layoutParams as ViewGroup.MarginLayoutParams
            params.setMargins(horizontalMargin, verticalMargin, horizontalMargin, verticalMargin)
            binding.card.layoutParams = params
            binding.content.setPadding(padding, padding, padding, padding)
        }

        private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                    cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        }

        private fun isTomorrow(today: Calendar, target: Calendar): Boolean {
            val tomorrow = today.clone() as Calendar
            tomorrow.add(Calendar.DAY_OF_YEAR, 1)
            return isSameDay(tomorrow, target)
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
