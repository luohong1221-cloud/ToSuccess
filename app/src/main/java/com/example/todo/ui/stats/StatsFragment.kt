package com.example.todo.ui.stats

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
import com.example.todo.data.entity.SystemType
import com.example.todo.databinding.FragmentStatsBinding
import com.example.todo.ui.common.TaskViewModel
import com.example.todo.ui.common.TaskViewModelFactory
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class StatsFragment : Fragment() {

    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels {
        TaskViewModelFactory(
            (requireActivity().application as TodoApplication).taskRepository,
            (requireActivity().application as TodoApplication).statsRepository
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        observeStats()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeStats() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // 观察当前系统
                launch {
                    viewModel.currentSystem.collect { system ->
                        updateSystemChip(system)
                    }
                }

                // 观察任务统计
                launch {
                    combine(
                        viewModel.pendingTaskCount,
                        viewModel.completedTaskCount,
                        viewModel.deletedTaskCount
                    ) { pending, completed, deleted ->
                        Triple(pending, completed, deleted)
                    }.collect { (pending, completed, deleted) ->
                        binding.pendingCount.text = pending.toString()
                        binding.completedCount.text = completed.toString()
                        binding.deletedCount.text = deleted.toString()

                        // 计算完成率
                        val total = pending + completed
                        val rate = if (total > 0) (completed * 100 / total) else 0
                        binding.progressIndicator.progress = rate
                        binding.progressText.text = "$rate%"
                    }
                }
            }
        }
    }

    private fun updateSystemChip(system: SystemType) {
        binding.systemChip.apply {
            text = when (system) {
                SystemType.DAY -> getString(R.string.nav_day)
                SystemType.WEEK -> getString(R.string.nav_week)
                SystemType.MONTH -> getString(R.string.nav_month)
                SystemType.YEAR -> getString(R.string.nav_year)
            }
            setChipBackgroundColorResource(
                when (system) {
                    SystemType.DAY -> R.color.system_day
                    SystemType.WEEK -> R.color.system_week
                    SystemType.MONTH -> R.color.system_month
                    SystemType.YEAR -> R.color.system_year
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
