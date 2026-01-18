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
import androidx.core.os.bundleOf
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todo.MainActivity
import com.example.todo.R
import com.example.todo.data.entity.SystemType
import com.example.todo.data.entity.Task
import com.example.todo.databinding.FragmentTaskListBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

abstract class BaseTaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    protected val binding get() = _binding!!

    protected val viewModel: TaskViewModel by activityViewModels {
        TaskViewModelFactory(
            (requireActivity() as MainActivity).viewModel.let {
                (requireActivity().application as com.example.todo.TodoApplication).taskRepository
            },
            (requireActivity().application as com.example.todo.TodoApplication).statsRepository
        )
    }

    protected abstract val systemType: SystemType

    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.setCurrentSystem(systemType)

        setupRecyclerView()
        setupSwipeRefresh()
        observeData()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task -> onTaskClicked(task) },
            onTaskCheckedChange = { task, isChecked ->
                if (isChecked) {
                    viewModel.completeTask(task.id)
                    showUndoSnackbar(task, R.string.task_completed) {
                        viewModel.uncompleteTask(task.id)
                    }
                } else {
                    viewModel.uncompleteTask(task.id)
                }
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = taskAdapter
        }

        // 滑动删除
        val swipeHandler = object : SwipeToDeleteCallback(requireContext()) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val task = taskAdapter.currentList[position]
                viewModel.deleteTask(task.id)
                showUndoSnackbar(task, R.string.task_deleted) {
                    viewModel.restoreTask(task.id)
                }
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.recyclerView)
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    viewModel.pendingTasks,
                    viewModel.completedTasks
                ) { pending, completed ->
                    // 始终显示已完成任务，并将它们放在列表末尾
                    pending + completed
                }.collect { tasks ->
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

    private fun onTaskClicked(task: Task) {
        findNavController().navigate(
            R.id.taskDetailFragment,
            bundleOf("taskId" to task.id)
        )
    }

    private fun showUndoSnackbar(task: Task, messageResId: Int, onUndo: () -> Unit) {
        Snackbar.make(binding.root, messageResId, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) { onUndo() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
