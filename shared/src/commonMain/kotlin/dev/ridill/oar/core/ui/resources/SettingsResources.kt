package dev.ridill.oar.core.ui.resources

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.app_theme_dark
import dev.ridill.oar.shared.resources.app_theme_light
import dev.ridill.oar.shared.resources.app_theme_system_default
import dev.ridill.oar.shared.resources.backup_interval_daily
import dev.ridill.oar.shared.resources.backup_interval_manual
import dev.ridill.oar.shared.resources.backup_interval_weekly
import dev.ridill.oar.shared.resources.five_seconds
import dev.ridill.oar.shared.resources.immediately
import dev.ridill.oar.shared.resources.one_minute
import dev.ridill.oar.shared.resources.thirty_seconds
import dev.ridill.oar.settings.domain.appLock.AppAutoLockInterval
import dev.ridill.oar.settings.domain.modal.AppTheme
import dev.ridill.oar.settings.domain.modal.BackupInterval
import org.jetbrains.compose.resources.StringResource

val AppAutoLockInterval.labelRes: StringResource
    get() = when (this) {
        AppAutoLockInterval.IMMEDIATELY -> Res.string.immediately
        AppAutoLockInterval.FIVE_SECONDS -> Res.string.five_seconds
        AppAutoLockInterval.THIRTY_SECONDS -> Res.string.thirty_seconds
        AppAutoLockInterval.ONE_MINUTE -> Res.string.one_minute
    }

val AppTheme.labelRes: StringResource
    get() = when (this) {
        AppTheme.SYSTEM_DEFAULT -> Res.string.app_theme_system_default
        AppTheme.LIGHT -> Res.string.app_theme_light
        AppTheme.DARK -> Res.string.app_theme_dark
    }

val BackupInterval.labelRes: StringResource
    get() = when (this) {
        BackupInterval.DAILY -> Res.string.backup_interval_daily
        BackupInterval.WEEKLY -> Res.string.backup_interval_weekly
        BackupInterval.MANUAL -> Res.string.backup_interval_manual
    }
