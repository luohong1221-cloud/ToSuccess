package com.example.todo

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.todo.data.entity.SystemType
import com.example.todo.databinding.ActivityMainBinding
import com.example.todo.ui.common.AddTaskDialogFragment
import com.example.todo.ui.common.TaskViewModel
import com.example.todo.ui.common.TaskViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    val viewModel: TaskViewModel by viewModels {
        TaskViewModelFactory(
            (application as TodoApplication).taskRepository,
            (application as TodoApplication).statsRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 只在API 34+设备上启用边缘到边缘显示
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            enableEdgeToEdge()
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            binding.bottomNavigation.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }

        setupNavigation()
        setupToolbar()
        setupFab()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        // 切换系统时更新 ViewModel
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_day -> {
                    viewModel.setCurrentSystem(SystemType.DAY)
                    navController.navigate(R.id.navigation_day)
                    updateToolbarTitle(R.string.nav_day)
                    true
                }
                R.id.navigation_week -> {
                    viewModel.setCurrentSystem(SystemType.WEEK)
                    navController.navigate(R.id.navigation_week)
                    updateToolbarTitle(R.string.nav_week)
                    true
                }
                R.id.navigation_month -> {
                    viewModel.setCurrentSystem(SystemType.MONTH)
                    navController.navigate(R.id.navigation_month)
                    updateToolbarTitle(R.string.nav_month)
                    true
                }
                R.id.navigation_year -> {
                    viewModel.setCurrentSystem(SystemType.YEAR)
                    navController.navigate(R.id.navigation_year)
                    updateToolbarTitle(R.string.nav_year)
                    true
                }
                else -> false
            }
        }

        // 根据导航目的地控制FAB和底部导航栏的显示
        navController.addOnDestinationChangedListener {
            _, destination, _ ->
            when (destination.id) {
                // 主页面，显示FAB和底部导航栏
                R.id.navigation_day,
                R.id.navigation_week,
                R.id.navigation_month,
                R.id.navigation_year -> {
                    binding.fabAdd.show()
                    binding.bottomNavigation.visibility = View.VISIBLE
                    binding.appBarLayout.visibility = View.VISIBLE
                }
                // 其他页面，隐藏FAB和底部导航栏
                else -> {
                    binding.fabAdd.hide()
                    binding.bottomNavigation.visibility = View.GONE
                    binding.appBarLayout.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)

        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_search -> {
                    navController.navigate(R.id.searchFragment)
                    true
                }
                R.id.action_stats -> {
                    navController.navigate(R.id.statsFragment)
                    true
                }
                R.id.action_trash -> {
                    navController.navigate(R.id.trashFragment)
                    true
                }
                R.id.action_settings -> {
                    navController.navigate(R.id.settingsFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            AddTaskDialogFragment().show(supportFragmentManager, "add_task")
        }
    }

    private fun updateToolbarTitle(titleResId: Int) {
        binding.toolbar.title = getString(titleResId)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
