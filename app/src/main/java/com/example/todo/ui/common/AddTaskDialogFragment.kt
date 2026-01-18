package com.example.todo.ui.common

import android.app.Dialog
import android.os.Bundle
import android.view.View
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.todo.MainActivity
import com.example.todo.R
import com.example.todo.TodoApplication
import com.example.todo.data.entity.Priority
import com.example.todo.databinding.DialogAddTaskBinding
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.*

class AddTaskDialogFragment : DialogFragment() {

    private var _binding: DialogAddTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels {
        TaskViewModelFactory(
            (requireActivity().application as TodoApplication).taskRepository,
            (requireActivity().application as TodoApplication).statsRepository
        )
    }

    private var selectedDueDate: Long? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddTaskBinding.inflate(layoutInflater)

        setupViews()

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_task)
            .setView(binding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                saveTask()
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    private fun setupViews() {
        // 日期选择
        binding.dueDateInput.setOnClickListener {
            showDatePicker()
        }
    }

    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.due_date)
            .setSelection(selectedDueDate ?: MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            selectedDueDate = selection
            val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
            binding.dueDateInput.setText(dateFormat.format(Date(selection)))
        }

        datePicker.show(parentFragmentManager, "date_picker")
    }

    private fun saveTask() {
        val content = binding.contentInput.text?.toString()?.trim() ?: ""
        if (content.isEmpty()) return

        // 将内容按换行分割，第一行作为标题，其余作为备注
        val lines = content.lines()
        val title = lines.firstOrNull()?.trim() ?: ""
        val note = lines.drop(1).joinToString("\n").trim()

        val priority = when (binding.priorityGroup.checkedChipId) {
            R.id.priority_high -> Priority.HIGH
            R.id.priority_medium -> Priority.MEDIUM
            R.id.priority_low -> Priority.LOW
            else -> Priority.NONE
        }

        viewModel.createTask(
            title = title,
            note = note,
            priority = priority,
            dueDate = selectedDueDate
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
