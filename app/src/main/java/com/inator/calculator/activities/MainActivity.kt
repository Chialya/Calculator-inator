package com.inator.calculator.activities

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayoutMediator
import com.inator.calculator.R
import com.inator.calculator.adapters.ViewPagerAdapter
import com.inator.calculator.databinding.ActivityMainBinding
import com.inator.calculator.extensions.isLandscape
import com.inator.calculator.extensions.smallestScreenWidthDp
import com.inator.calculator.fragments.CalculatorFragment
import com.inator.calculator.fragments.ConverterFragment
import com.inator.calculator.fragments.CurrencyFragment
import com.inator.calculator.viewmodel.HistoryViewModel
import com.inator.calculator.util.applyAppTheme
import com.inator.calculator.util.isLegacyDesign


class MainActivity : AppCompatActivity() {

    private val historyViewModel: HistoryViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding
    private var legacyThemeApplied = false

    val topAppBar get() = binding.topAppBar
    val historyBar get() = binding.historyBar

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) {
            val legacy = isLegacyDesign(this)
            if (legacy != legacyThemeApplied) {
                recreate()
                return
            }
            updateCalculatorTabAppearance(legacy)
        }
    }

    fun updateCalculatorTabAppearance(legacy: Boolean) {
        val legacyWhite = Color.parseColor("#fefefe")
        val tint = if (legacy) {
            ColorStateList(
                arrayOf(intArrayOf(android.R.attr.state_selected), intArrayOf()),
                intArrayOf(Color.parseColor("#acc7ff"), legacyWhite)
            )
        } else {
            null
        }
        if (legacy) {
            binding.tabLayout.setTabIconTint(tint)
            binding.tabLayout.setSelectedTabIndicatorColor(Color.parseColor("#acc7ff"))
            binding.tabLayout.setBackgroundColor(Color.parseColor("#44474f"))
        } else {
            binding.tabLayout.setBackgroundColor(Color.TRANSPARENT)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        applyAppTheme(this)
        legacyThemeApplied = isLegacyDesign(this)
        setTheme(
            if (legacyThemeApplied) R.style.Theme_Calculator_Legacy
            else R.style.Theme_Calculator
        )
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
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
        setSupportActionBar(binding.topAppBar)
        setUpViews()
    }

    private fun setUpViews() {
        val pagerAdapter = ViewPagerAdapter(this)
        pagerAdapter.apply {
            addFragment(CalculatorFragment())
            addFragment(ConverterFragment())
            addFragment(CurrencyFragment())
        }
        binding.pager.apply {
            adapter = pagerAdapter
            offscreenPageLimit = 2
        }

        binding.tabLayout.apply {
            TabLayoutMediator(
                this, binding.pager
            ) { _: TabLayout.Tab, _: Int -> }.attach()

            getTabAt(0)?.setIcon(R.drawable.ic_calculator_filled)
            getTabAt(1)?.setIcon(R.drawable.ic_converter_outline)
            getTabAt(2)?.setIcon(R.drawable.ic_currency_outline)

            addOnTabSelectedListener(object : OnTabSelectedListener {

                override fun onTabSelected(tab: TabLayout.Tab) {
                    when (tab.position) {
                        0 -> {
                            tab.setIcon(R.drawable.ic_calculator_filled)
                            // Hide keyboard
                            getSystemService<InputMethodManager>()?.hideSoftInputFromWindow(
                                this@apply.windowToken,
                                0
                            )
                        }

                        1 -> tab.setIcon(R.drawable.ic_converter_filled)

                        2 -> tab.setIcon(R.drawable.ic_currency_filled)
                    }
                }

                override fun onTabUnselected(tab: TabLayout.Tab) {
                    tab.setIcon(
                        when (tab.position) {
                            0 -> R.drawable.ic_calculator_outline

                            1 -> R.drawable.ic_converter_outline

                            2 -> R.drawable.ic_currency_outline

                            else -> R.drawable.ic_calculator_outline
                        }
                    )
                }

                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
        }
        enableViewPagerSwipe()
    }

    fun enableViewPagerSwipe() {
        binding.pager.isUserInputEnabled = smallestScreenWidthDp > 400 || isLandscape
    }

    fun disableViewPagerSwipe() {
        binding.pager.isUserInputEnabled = false
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.app_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.delete_history -> {
                showDeleteDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteDialog() {
        MaterialAlertDialogBuilder(this)
            .setMessage(resources.getString(R.string.delete_message))
            .setTitle(resources.getString(R.string.delete_title))
            .setIcon(R.drawable.ic_delete_history)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                historyViewModel.deleteAllHistory()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }
}