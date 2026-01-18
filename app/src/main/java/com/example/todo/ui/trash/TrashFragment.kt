package com.example.todo.ui.trash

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
import com.example.todo.R
import com.example.todo.TodoApplication
import com.example.todo.data.entity.Task
import com.example.todo.databinding.FragmentTrashBinding
import com.example.todo.ui.common.TaskAdapter
import com.example.todo.ui.common.TaskViewModel
import com.example.todo.ui.common.TaskViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class TrashFragment : Fragment() {

    private var _binding: FragmentTrashBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels {
        TaskViewModelFactory(
            (requireActivity().application as TodoApplication).taskRepository,
            (requireActivity().application as TodoApplication).statsRepository
        )
    }

    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        observeTrash()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_empty_trash -> {
                    showEmptyTrashConfirmation()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task -> showTaskActions(task) },
            onTaskCheckedChange = { _, _ -> },
            showCheckbox = false
        )

        binding.recyclerView.adapter = taskAdapter
    }

    private fun observeTrash() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.deletedTasks.collect { tasks ->
                    taskAdapter.submitList(tasks)
                    updateEmptyState(tasks.isEmpty())
                }
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun showTaskActions(task: Task) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(task.title)
            .setMessage(R.string.trash_task_actions)
            .setPositiveButton(R.string.restore) { _, _ ->
                viewModel.restoreTask(task.id)
                showSnackbar(R.string.task_restored)
            }
            .setNegativeButton(R.string.delete_forever) { _, _ ->
                viewModel.permanentlyDeleteTask(task)
                showSnackbar(R.string.task_deleted)
            }
            .setNeutralButton(R.string.cancel, null)
            .show()
    }

    private fun showEmptyTrashConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.empty_trash)
            .setMessage(R.string.empty_trash_confirm)
            .setPositiveButton(R.string.delete_forever) { _, _ ->
                viewModel.emptyTrash()
                showSnackbar(R.string.trash_emptied)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showSnackbar(messageResId: Int) {
        Snackbar.make(binding.root, messageResId, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
