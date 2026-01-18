package com.example.todo.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.todo.R
import com.example.todo.TodoApplication
import com.example.todo.databinding.FragmentSearchBinding
import com.example.todo.ui.common.TaskAdapter
import com.example.todo.ui.common.TaskViewModel
import com.example.todo.ui.common.TaskViewModelFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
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
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        setupSearchInput()
        observeResults()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task ->
                findNavController().navigate(
                    R.id.taskDetailFragment,
                    androidx.core.os.bundleOf("taskId" to task.id)
                )
            },
            onTaskCheckedChange = { task, isChecked ->
                if (isChecked) {
                    viewModel.completeTask(task.id)
                    showUndoSnackbar(R.string.task_completed) {
                        viewModel.uncompleteTask(task.id)
                    }
                } else {
                    viewModel.uncompleteTask(task.id)
                }
            }
        )

        binding.recyclerView.adapter = taskAdapter
    }

    private fun setupSearchInput() {
        binding.searchInput.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text?.toString()?.trim().orEmpty())
        }
    }

    private fun observeResults() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(viewModel.searchResults, viewModel.searchQuery) { results, query ->
                    results to query
                }.collect { (results, query) ->
                    taskAdapter.submitList(results)
                    val showEmpty = query.isNotBlank() && results.isEmpty()
                    binding.emptyState.visibility = if (showEmpty) View.VISIBLE else View.GONE
                    binding.recyclerView.visibility = if (showEmpty) View.GONE else View.VISIBLE
                }
            }
        }
    }

    private fun showUndoSnackbar(messageResId: Int, onUndo: () -> Unit) {
        Snackbar.make(binding.root, messageResId, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) { onUndo() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.setSearchQuery("")
        _binding = null
    }
}
