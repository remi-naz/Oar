package dev.ridill.oar.core.data.logging

import dev.ridill.oar.core.data.util.NotSupportedOnIosException
import dev.ridill.oar.core.domain.logging.LogExporter

/**
 * [LogExporter] for iOS until logs are written to a file there. The help screen shows its "export
 * failed" message.
 */
internal class UnsupportedLogExporter : LogExporter {
    override suspend fun exportLogs(): String = throw NotSupportedOnIosException("Log export")
}
