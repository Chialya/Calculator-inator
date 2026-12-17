package com.inator.calculator

import android.app.Application
import com.inator.calculator.util.applyAppTheme

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLogHandler.install(this)
        applyAppTheme(this)
    }
}
