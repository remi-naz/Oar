package dev.ridill.oar.core.ui.resources

import androidx.annotation.StringRes
import dev.ridill.oar.R
import dev.ridill.oar.settings.domain.appLock.AppAutoLockInterval
import dev.ridill.oar.settings.domain.modal.AppTheme
import dev.ridill.oar.settings.domain.modal.BackupInterval

@get:StringRes
val AppAutoLockInterval.labelRes: Int
    get() = when (this) {
        AppAutoLockInterval.IMMEDIATELY -> R.string.immediately
        AppAutoLockInterval.FIVE_SECONDS -> R.string.five_seconds
        AppAutoLockInterval.THIRTY_SECONDS -> R.string.thirty_seconds
        AppAutoLockInterval.ONE_MINUTE -> R.string.one_minute
    }

@get:StringRes
val AppTheme.labelRes: Int
    get() = when (this) {
        AppTheme.SYSTEM_DEFAULT -> R.string.app_theme_system_default
        AppTheme.LIGHT -> R.string.app_theme_light
        AppTheme.DARK -> R.string.app_theme_dark
    }

@get:StringRes
val BackupInterval.labelRes: Int
    get() = when (this) {
        BackupInterval.DAILY -> R.string.backup_interval_daily
        BackupInterval.WEEKLY -> R.string.backup_interval_weekly
        BackupInterval.MANUAL -> R.string.backup_interval_manual
    }
