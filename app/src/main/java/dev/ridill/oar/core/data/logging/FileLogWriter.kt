package dev.ridill.oar.core.data.logging

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity
import dev.ridill.oar.core.domain.logging.LogRedactor
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/**
 * [LogWriter] that persists INFO and above to rotating log files via [LogFileManager].
 * DEBUG and VERBOSE stay logcat-only so detailed debugging output never reaches disk.
 */
internal class FileLogWriter(
    private val logFileManager: LogFileManager,
    private val logRedactor: LogRedactor
) : LogWriter() {

    // Eg. 2026-06-30 10:30:15.123
    private val timestampFormat = LocalDateTime.Format {
        year()
        char('-')
        monthNumber()
        char('-')
        day()
        char(' ')
        hour()
        char(':')
        minute()
        char(':')
        second()
        char('.')
        secondFraction(fixedLength = 3)
    }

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
            append(
                Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                    .format(timestampFormat)
            )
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
