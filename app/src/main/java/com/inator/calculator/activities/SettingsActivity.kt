package com.inator.calculator.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.inator.calculator.BuildConfig
import com.inator.calculator.R
import com.inator.calculator.databinding.ActivitySettingsBinding
import com.inator.calculator.prefs.dialogs.MaterialListPreferenceDialogFragment
import com.inator.calculator.util.applyAppTheme
import com.inator.calculator.util.isLegacyDesign

class SettingsActivity : AppCompatActivity() {

    private var legacyThemeApplied = false

    override fun onCreate(savedInstanceState: Bundle?) {
        applyAppTheme(this)
        legacyThemeApplied = isLegacyDesign(this)
        setTheme(
            if (legacyThemeApplied) R.style.Theme_Calculator_Legacy
            else R.style.Theme_Calculator
        )
        super.onCreate(savedInstanceState)
        val binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val initialPadding = intArrayOf(
            binding.root.paddingLeft,
            binding.root.paddingTop,
            binding.root.paddingRight,
            binding.root.paddingBottom
        )
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                initialPadding[0] + systemBars.left,
                initialPadding[1] + systemBars.top,
                initialPadding[2] + systemBars.right,
                initialPadding[3] + systemBars.bottom
            )
            windowInsets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings, SettingsFragment())
                .commit()
        }
    }

    override fun onResume() {
        super.onResume()
        recreateIfDesignChanged()
    }

    fun recreateIfDesignChanged() {
        if (isLegacyDesign(this) != legacyThemeApplied) recreate()
    }

    class SettingsFragment : PreferenceFragmentCompat() {

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {

            setPreferencesFromResource(R.xml.root_preferences, rootKey)

            findPreference<Preference>("about_version")?.summary = BuildConfig.VERSION_NAME

            val appTheme: ListPreference? = findPreference("app_theme")
            val calculatorDesign: ListPreference? = findPreference("calculator_design")

            fun updateThemePreferenceVisibility(design: Any?) {
                appTheme?.isVisible = design?.toString() != "legacy"
            }

            updateThemePreferenceVisibility(calculatorDesign?.value)
            calculatorDesign?.onPreferenceChangeListener =
                Preference.OnPreferenceChangeListener { _, newValue ->
                    updateThemePreferenceVisibility(newValue)
                    requireActivity().window.decorView.post {
                        applyAppTheme(requireContext())
                        // Night-Mode ändert sich nicht immer (z. B. M3 Dark -> Legacy),
                        // daher das Design-Theme selbst neu anwenden.
                        (activity as? SettingsActivity)?.recreateIfDesignChanged()
                    }
                    true
                }

            appTheme?.onPreferenceChangeListener =
                Preference.OnPreferenceChangeListener { _, _ ->
                    requireActivity().window.decorView.post {
                        applyAppTheme(requireContext())
                    }
                    true
                }
        }

        override fun onDisplayPreferenceDialog(preference: Preference) {
            if (preference is ListPreference) {
                showListPreferenceDialog(preference)
            } else {
                super.onDisplayPreferenceDialog(preference)
            }
        }

        @Suppress("Deprecation")
        private fun showListPreferenceDialog(preference: ListPreference) {
            val dialogFragment = MaterialListPreferenceDialogFragment.newInstance(preference.key)
            dialogFragment.setTargetFragment(this, 0)
            dialogFragment.show(
                parentFragmentManager,
                "androidx.preference.PreferenceFragment.DIALOG"
            )
        }
    }
}

