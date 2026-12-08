package dev.ridill.oar.di

import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.QualifierValue

/**
 * Koin qualifiers for bindings that share a type.
 *
 * Koin keys definitions by class, so generic types erase to the same key:
 * `NotificationHelper<String>` and `NotificationHelper<Unit>` would collide without a qualifier.
 */
enum class OarQualifier : Qualifier {
    ApplicationScope,
    DefaultDispatcher,
    AppPreferences,
    AnimPreferences,
    BackupEncryptionPreferences,
    Argon2CryptoManager,
    GoogleApis,
    BackupNotifications,
    AppInitNotifications,
    BudgetCycleNotifications,
    PileReminderNotifications,
    ScheduleReminderNotifications;

    override val value: QualifierValue get() = "OarQualifier.$name"
}
