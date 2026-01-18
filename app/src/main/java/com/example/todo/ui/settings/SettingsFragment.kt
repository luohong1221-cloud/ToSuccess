package com.example.todo.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.todo.BuildConfig
import com.example.todo.R
import com.example.todo.data.preferences.SettingsPrefs
import com.example.todo.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        bindCurrentSettings()
        setupListeners()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun bindCurrentSettings() {
        when (SettingsPrefs.getTheme(requireContext())) {
            SettingsPrefs.THEME_LIGHT -> binding.themeLight.isChecked = true
            SettingsPrefs.THEME_DARK -> binding.themeDark.isChecked = true
            else -> binding.themeSystem.isChecked = true
        }

        when (SettingsPrefs.getListDensity(requireContext())) {
            SettingsPrefs.DENSITY_COMPACT -> binding.densityCompact.isChecked = true
            else -> binding.densityComfortable.isChecked = true
        }

        binding.versionValue.text = getString(R.string.version_format, BuildConfig.VERSION_NAME)
    }

    private fun setupListeners() {
        binding.themeGroup.setOnCheckedChangeListener { _, checkedId ->
            val theme = when (checkedId) {
                R.id.theme_light -> SettingsPrefs.THEME_LIGHT
                R.id.theme_dark -> SettingsPrefs.THEME_DARK
                else -> SettingsPrefs.THEME_SYSTEM
            }
            SettingsPrefs.setTheme(requireContext(), theme)
            AppCompatDelegate.setDefaultNightMode(SettingsPrefs.getNightMode(requireContext()))
        }

        binding.densityGroup.setOnCheckedChangeListener { _, checkedId ->
            val density = when (checkedId) {
                R.id.density_compact -> SettingsPrefs.DENSITY_COMPACT
                else -> SettingsPrefs.DENSITY_COMFORTABLE
            }
            SettingsPrefs.setListDensity(requireContext(), density)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
