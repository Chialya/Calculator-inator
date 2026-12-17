package com.inator.calculator.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager

fun isLegacyDesign(context: Context): Boolean =
    PreferenceManager.getDefaultSharedPreferences(context)
        .getString("calculator_design", "material3") == "legacy"

fun applyAppTheme(context: Context) {
    val preferences = PreferenceManager.getDefaultSharedPreferences(context)
    val nightMode = if (isLegacyDesign(context)) {
        AppCompatDelegate.MODE_NIGHT_YES
    } else {
        when (preferences.getString("app_theme", "0")) {
            "0" -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            "1" -> AppCompatDelegate.MODE_NIGHT_NO
            else -> AppCompatDelegate.MODE_NIGHT_YES
        }
    }
    AppCompatDelegate.setDefaultNightMode(nightMode)
}
