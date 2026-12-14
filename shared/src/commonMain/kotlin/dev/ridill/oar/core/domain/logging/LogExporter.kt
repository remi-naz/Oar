package dev.ridill.oar.core.domain.logging

/** Packs the on-device log files for sharing. */
interface LogExporter {
    /** Returns a shareable location for the exported logs, as a string. */
    suspend fun exportLogs(): String
}
