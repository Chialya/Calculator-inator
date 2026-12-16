package com.inator.calculator

import android.annotation.TargetApi
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.exitProcess

/** Writes one compact crash report, then delegates to Android's normal crash handler. */
internal object CrashLogHandler {
    private const val FILE_NAME = "calculator-inator-crash.txt"
    private const val MAX_REPORT_CHARS = 12_000
    private val handlingCrash = AtomicBoolean(false)

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            if (handlingCrash.compareAndSet(false, true)) {
                runCatching { writeReport(appContext, thread, throwable) }
            }
            if (previousHandler != null) {
                previousHandler.uncaughtException(thread, throwable)
            } else {
                android.os.Process.killProcess(android.os.Process.myPid())
                exitProcess(10)
            }
        }
    }

    private fun writeReport(context: Context, thread: Thread, throwable: Throwable) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.GERMANY).format(Date())
        val version = runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= 28) "${info.versionName} (${info.longVersionCode})"
            else "${info.versionName} (${info.versionCode})"
        }.getOrDefault("unbekannt")
        val trace = StringWriter().also { throwable.printStackTrace(PrintWriter(it)) }
            .toString().take(MAX_REPORT_CHARS)
        val report = """
            Calculator-inator – Absturzprotokoll
            Zeitpunkt: $timestamp
            App: $version
            Gerät: ${Build.MANUFACTURER} ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
            Thread: ${thread.name}

            $trace
        """.trimIndent()

        if (Build.VERSION.SDK_INT >= 29) writeToDownloads(context, report)
        else writeToAppDownloads(context, report)
    }

    @TargetApi(29)
    private fun writeToDownloads(context: Context, report: String) {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val relativePath = "${Environment.DIRECTORY_DOWNLOADS}/Calculator-inator/"
        resolver.query(
            collection,
            arrayOf(MediaStore.Downloads._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
            arrayOf(FILE_NAME, relativePath),
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID))
                resolver.delete(Uri.withAppendedPath(collection, id.toString()), null, null)
            }
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, FILE_NAME)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values) ?: error("Crash-Protokoll konnte nicht angelegt werden")
        try {
            resolver.openOutputStream(uri, "w")?.bufferedWriter(Charsets.UTF_8)?.use {
                it.write(report)
            } ?: error("Crash-Protokoll konnte nicht geschrieben werden")
            resolver.update(uri, ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }, null, null)
        } catch (error: Throwable) {
            resolver.delete(uri, null, null)
            throw error
        }
    }

    @Suppress("DEPRECATION")
    private fun writeToAppDownloads(context: Context, report: String) {
        val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        val targetDirectory = File(directory, "Calculator-inator").apply { mkdirs() }
        File(targetDirectory, FILE_NAME).writeText(report, Charsets.UTF_8)
    }
}
