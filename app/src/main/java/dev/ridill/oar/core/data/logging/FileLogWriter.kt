package dev.ridill.oar.core.data.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity
import dev.ridill.oar.core.domain.logging.LogRedactor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * [LogWriter] that persists INFO and above to rotating log files via [LogFileManager].
 * DEBUG and VERBOSE stay logcat-only so detailed debugging output never reaches disk.
 */
class FileLogWriter(
    private val logFileManager: LogFileManager,
    private val logRedactor: LogRedactor
) : LogWriter() {

    private val timestampFormatter = DateTimeFormatter
        .ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
        .withZone(ZoneId.systemDefault())

    override fun isLoggable(tag: String, severity: Severity): Boolean =
        severity >= Severity.Info

    override fun log(severity: Severity, message: String, tag: String, throwable: Throwable?) {
        // The stack trace is appended to the message before redaction so it gets redacted too
        val fullMessage = when {
            throwable == null -> message
            message.isEmpty() -> throwable.stackTraceToString()
            else -> message + "\n" + throwable.stackTraceToString()
        }
        val line = buildString {
            append(timestampFormatter.format(Instant.now()))
            append(' ')
            append(severityLabel(severity))
            append('/')
            append(tag.ifEmpty { "Oar" })
            append(": ")
            append(logRedactor.redact(fullMessage))
        }
        logFileManager.append(line)
    }

    private fun severityLabel(severity: Severity): Char = when (severity) {
        Severity.Verbose -> 'V'
        Severity.Debug -> 'D'
        Severity.Info -> 'I'
        Severity.Warn -> 'W'
        Severity.Error -> 'E'
        Severity.Assert -> 'A'
    }
}
