package com.example.todo.ui.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.todo.R
import com.example.todo.TodoApplication
import com.example.todo.data.entity.Priority
import com.example.todo.data.entity.Task
import com.example.todo.databinding.FragmentTaskDetailBinding
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TaskDetailFragment : Fragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val args: TaskDetailFragmentArgs by navArgs()

    private val viewModel: TaskViewModel by activityViewModels {
        TaskViewModelFactory(
            (requireActivity().application as TodoApplication).taskRepository,
            (requireActivity().application as TodoApplication).statsRepository
        )
    }

    private var currentTask: Task? = null
    private var selectedDueDate: Long? = null
    private val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
    private val dateOnlyFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupViews()
        observeTask()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupViews() {
        binding.dueDateInput.setOnClickListener {
            showDatePicker()
        }

        binding.fabSave.setOnClickListener {
            saveTask()
        }

        binding.deleteButton.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun observeTask() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getTaskById(args.taskId)
                    .filterNotNull()
                    .collect { task ->
                        currentTask = task
                        bindTask(task)
                    }
            }
        }
    }

    private fun bindTask(task: Task) {
        binding.apply {
            // 将标题和备注合并为内容
            val content = if (task.note.isNotBlank()) {
                "${task.title}\n${task.note}"
            } else {
                task.title
            }
            contentInput.setText(content)

            // 优先级
            when (task.priority) {
                Priority.HIGH -> priorityHigh.isChecked = true
                Priority.MEDIUM -> priorityMedium.isChecked = true
                Priority.LOW -> priorityLow.isChecked = true
                else -> priorityNone.isChecked = true
            }

            // 到期日期
            selectedDueDate = task.dueDate
            task.dueDate?.let {
                dueDateInput.setText(dateOnlyFormat.format(Date(it)))
            }

            // 时间信息
            createdAt.text = getString(R.string.created_at_format, dateFormat.format(Date(task.createdAt)))
            updatedAt.text = getString(R.string.updated_at_format, dateFormat.format(Date(task.updatedAt)))
        }
    }

    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.due_date)
            .setSelection(selectedDueDate ?: MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            selectedDueDate = selection
            binding.dueDateInput.setText(dateOnlyFormat.format(Date(selection)))
        }

        datePicker.show(parentFragmentManager, "date_picker")
    }

    private fun saveTask() {
        val task = currentTask ?: return

        val content = binding.contentInput.text?.toString()?.trim() ?: ""
        if (content.isEmpty()) return

        // 将内容按换行分割，第一行作为标题，其余作为备注
        val lines = content.lines()
        val title = lines.firstOrNull()?.trim() ?: ""
        if (title.isEmpty()) return
        val note = lines.drop(1).joinToString("\n").trim()

        val priority = when (binding.priorityGroup.checkedChipId) {
            R.id.priority_high -> Priority.HIGH
            R.id.priority_medium -> Priority.MEDIUM
            R.id.priority_low -> Priority.LOW
            else -> Priority.NONE
        }

        viewModel.updateTask(
            task.copy(
                title = title,
                note = note,
                priority = priority,
                dueDate = selectedDueDate
            )
        )

        findNavController().navigateUp()
    }

    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete)
            .setMessage(R.string.delete_task_confirm)
            .setPositiveButton(R.string.delete) { _, _ ->
                currentTask?.let {
                    viewModel.deleteTask(it.id)
                    findNavController().navigateUp()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
