package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.settings.domain.modal.BackupInterval
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsBackupDueTest {

    private val utc = TimeZone.UTC
    private val lastBackup = LocalDateTime(2026, 12, 10, 21, 0)

    @Test
    fun neverBackedUp_isDue() {
        assertTrue(isBackupDue(BackupInterval.DAILY, null, lastBackup, utc))
        assertTrue(isBackupDue(BackupInterval.WEEKLY, null, lastBackup, utc))
    }

    @Test
    fun manual_isNeverDue() {
        assertFalse(isBackupDue(BackupInterval.MANUAL, null, lastBackup, utc))
    }

    @Test
    fun daily_isDueOneDayAfterTheLastBackup() {
        assertFalse(isBackupDue(BackupInterval.DAILY, lastBackup, LocalDateTime(2026, 12, 11, 20, 59), utc))
        assertTrue(isBackupDue(BackupInterval.DAILY, lastBackup, LocalDateTime(2026, 12, 11, 21, 0), utc))
    }

    @Test
    fun weekly_isDueSevenDaysAfterTheLastBackup() {
        assertFalse(isBackupDue(BackupInterval.WEEKLY, lastBackup, LocalDateTime(2026, 12, 17, 9, 0), utc))
        assertTrue(isBackupDue(BackupInterval.WEEKLY, lastBackup, LocalDateTime(2026, 12, 17, 21, 0), utc))
    }

    @Test
    fun aDayIsACalendarDay_acrossADaylightSavingChange() {
        val newYork = TimeZone.of("America/New_York")
        // 8 March 2026 is 23 hours long in New York
        val before = LocalDateTime(2026, 3, 7, 22, 0)
        assertFalse(isBackupDue(BackupInterval.DAILY, before, LocalDateTime(2026, 3, 8, 21, 30), newYork))
        assertTrue(isBackupDue(BackupInterval.DAILY, before, LocalDateTime(2026, 3, 8, 22, 0), newYork))
    }
}
