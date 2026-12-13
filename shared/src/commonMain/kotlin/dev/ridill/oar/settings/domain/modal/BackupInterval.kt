package dev.ridill.oar.settings.domain.modal

enum class BackupInterval(val daysInterval: Long) {
    DAILY(1L),
    WEEKLY(7L),
    MANUAL(-1L)
}