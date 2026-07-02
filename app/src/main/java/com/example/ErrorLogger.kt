package com.example

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ErrorLogger {
    private const val FILE_NAME = "error_logs.txt"

    /**
     * Logs an error with message and optional throwable to a persistent txt file.
     */
    fun logError(context: Context, tag: String, message: String, throwable: Throwable? = null) {
        try {
            val file = File(context.filesDir, FILE_NAME)
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            
            val writer = FileWriter(file, true)
            writer.append("[$timestamp] [$tag] $message\n")
            if (throwable != null) {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                writer.append(sw.toString())
                writer.append("\n")
            }
            writer.append("--------------------------------------------------\n")
            writer.close()
            Log.d("ErrorLogger", "Logged error to file: $message")
        } catch (e: Exception) {
            Log.e("ErrorLogger", "Failed to write error to file", e)
        }
    }

    /**
     * Retrieves the file handle of the persistent log.
     */
    fun getLogFile(context: Context): File {
        return File(context.filesDir, FILE_NAME)
    }

    /**
     * Reads the entire log file. Returns a descriptive placeholder if empty.
     */
    fun readLogs(context: Context): String {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists() || file.length() == 0L) return "سجل الأخطاء فارغ ومستقر بالكامل. لا توجد أخطاء مرصودة حتى الآن."
        return try {
            file.readText()
        } catch (e: Exception) {
            "فشل في قراءة ملف السجلات: ${e.message}"
        }
    }

    /**
     * Wipes the persistent log files.
     */
    fun clearLogs(context: Context) {
        try {
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            Log.e("ErrorLogger", "Failed to clear logs", e)
        }
    }

    /**
     * Registers a global crash handler to log uncaught application exceptions.
     */
    fun initCrashHandler(context: Context) {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            logError(context, "CRASH_HANDLER", "حدث عطل غير متوقع في الكود في المسار: ${thread.name}", throwable)
            try {
                saveLogToDownloads(context)
            } catch (e: Exception) {
                Log.e("ErrorLogger", "Failed to auto-save crash to Downloads", e)
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    /**
     * Copies the log file to the public Downloads directory under a dedicated folder "DroorLogs".
     */
    fun saveLogToDownloads(context: Context): String? {
        val logFile = File(context.filesDir, FILE_NAME)
        if (!logFile.exists() || logFile.length() == 0L) {
            return null
        }
        
        val fileName = "droor_app_crash_logs_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.txt"
        
        return try {
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                val resolver = context.contentResolver
                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS + "/DroorLogs")
                }
                
                val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outputStream ->
                        logFile.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                    "تم حفظ الملف بنجاح في مجلد التنزيلات (Downloads/DroorLogs) باسم:\n$fileName"
                } else {
                    null
                }
            } else {
                val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                val destDir = File(downloadsDir, "DroorLogs")
                if (!destDir.exists()) {
                    destDir.mkdirs()
                }
                val destFile = File(destDir, fileName)
                logFile.inputStream().use { inputStream ->
                    destFile.outputStream().use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                "تم حفظ الملف بنجاح في التنزيلات (DroorLogs):\n${destFile.absolutePath}"
            }
        } catch (e: Exception) {
            Log.e("ErrorLogger", "Failed to save log to downloads", e)
            throw e
        }
    }

    /**
     * Clears all saved logs in Downloads/DroorLogs directory.
     */
    fun clearDownloadsLogFolder(context: Context): Int {
        var deletedCount = 0
        try {
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                val resolver = context.contentResolver
                val uri = android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI
                val selection = "${android.provider.MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
                val selectionArgs = arrayOf("%Download/DroorLogs%")
                deletedCount = resolver.delete(uri, selection, selectionArgs)
            } else {
                val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                val droorLogsDir = File(downloadsDir, "DroorLogs")
                if (droorLogsDir.exists() && droorLogsDir.isDirectory) {
                    val files = droorLogsDir.listFiles()
                    if (files != null) {
                        for (f in files) {
                            if (f.delete()) {
                                deletedCount++
                            }
                        }
                    }
                    droorLogsDir.delete()
                }
            }
        } catch (e: Exception) {
            Log.e("ErrorLogger", "Failed to clear Downloads/DroorLogs folder", e)
        }
        return deletedCount
    }
}
