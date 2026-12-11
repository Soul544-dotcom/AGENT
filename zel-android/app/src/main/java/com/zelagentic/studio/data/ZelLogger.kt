package com.zelagentic.studio.data

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow

data class LogEntry(
    val timestamp: Long,
    val level: String,
    val tag: String,
    val method: String,
    val message: String,
    val exceptionType: String,
    val stackTrace: String
)

object ZelLogger {
    val entries = MutableStateFlow<List<LogEntry>>(emptyList())
    private const val MAX_ENTRIES = 400

    private fun append(entry: LogEntry) {
        synchronized(this) {
            entries.value = (entries.value + entry).takeLast(MAX_ENTRIES)
        }
    }

    fun error(tag: String, method: String, message: String, throwable: Throwable? = null) {
        Log.e(tag, "$method: $message", throwable)
        append(
            LogEntry(
                timestamp = System.currentTimeMillis(),
                level = "ERROR",
                tag = tag,
                method = method,
                message = message,
                exceptionType = throwable?.javaClass?.name ?: "",
                stackTrace = if (throwable != null) Log.getStackTraceString(throwable) else ""
            )
        )
    }

    fun warn(tag: String, method: String, message: String) {
        Log.w(tag, "$method: $message")
        append(LogEntry(System.currentTimeMillis(), "WARN", tag, method, message, "", ""))
    }

    fun info(tag: String, method: String, message: String) {
        Log.i(tag, "$method: $message")
        append(LogEntry(System.currentTimeMillis(), "INFO", tag, method, message, "", ""))
    }

    fun clear() {
        entries.value = emptyList()
    }
}
