package dev.ridill.oar.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.ridill.oar.core.domain.model.OarPreferences
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.orFalse
import dev.ridill.oar.core.domain.util.orTrue
import dev.ridill.oar.core.domain.util.tryOrNull
import dev.ridill.oar.settings.domain.appLock.AppAutoLockInterval
import dev.ridill.oar.settings.domain.modal.AppTheme
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import okio.IOException

class PreferencesManagerImpl(
    private val dataStore: DataStore<Preferences>
) : PreferencesManager {

    override val preferences: Flow<OarPreferences> = dataStore.data
        .catch { cause ->
            if (cause is IOException) {
                logE(cause) { "Preferences Exception" }
                emit(emptyPreferences())
            } else throw cause
        }
        .mapLatest { preferences ->
            val showOnboarding = preferences[Keys.SHOW_ONBOARDING].orTrue()
            val appTheme = AppTheme.valueOf(
                preferences[Keys.APP_THEME] ?: AppTheme.SYSTEM_DEFAULT.name
            )
            val dynamicColorsEnabled = preferences[Keys.DYNAMIC_COLORS_ENABLED].orFalse()
            val lastBackupDateTime = preferences[Keys.LAST_BACKUP_TIMESTAMP]
                ?.let { str ->
                    tryOrNull {
                        Instant.parse(str).toLocalDateTime(TimeZone.currentSystemDefault())
                    }
                        ?: DateUtil.parseDateTimeOrNull(str)
                }
            val allTransactionsShowExcludedOption =
                preferences[Keys.ALL_TX_SHOW_EXCLUDED_OPTION].orTrue()
            val appLockEnabled = preferences[Keys.APP_LOCK_ENABLED].orFalse()
            val appAutoLockInterval = AppAutoLockInterval
                .fromName(preferences[Keys.APP_AUTO_LOCK_INTERVAL])
            val isAppLocked = preferences[Keys.IS_APP_LOCKED].orFalse()
            val screenSecurityEnabled = preferences[Keys.SCREEN_SECURITY_ENABLED].orFalse()
            val fatalBackupError = tryOrNull {
                preferences[Keys.FATAL_BACKUP_ERROR]?.let { FatalBackupError.valueOf(it) }
            }
            val remoteConfigForceRefreshRequired =
                preferences[Keys.REMOTE_CONFIG_FORCE_REFRESH_REQUIRED].orFalse()

            OarPreferences(
                showOnboarding = showOnboarding,
                appTheme = appTheme,
                dynamicColorsEnabled = dynamicColorsEnabled,
                lastBackupDateTime = lastBackupDateTime,
                allTransactionsShowExcludedOption = allTransactionsShowExcludedOption,
                appLockEnabled = appLockEnabled,
                appAutoLockInterval = appAutoLockInterval,
                isAppLocked = isAppLocked,
                screenSecurityEnabled = screenSecurityEnabled,
                fatalBackupError = fatalBackupError,
                remoteConfigForceRefreshRequired = remoteConfigForceRefreshRequired,
            )
        }

    override suspend fun concludeOnboarding() {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.SHOW_ONBOARDING] = false
            }
        }
    }

    override suspend fun updateAppThem(theme: AppTheme) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.APP_THEME] = theme.name
            }
        }
    }

    override suspend fun updateDynamicColorsEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.DYNAMIC_COLORS_ENABLED] = enabled
            }
        }
    }

    override suspend fun updateLastBackupTimestamp(localDateTime: LocalDateTime) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.LAST_BACKUP_TIMESTAMP] = localDateTime
                    .toInstant(TimeZone.currentSystemDefault())
                    .toString()
            }
        }
    }

    override suspend fun updateAllTransactionsShowExcludedOption(show: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.ALL_TX_SHOW_EXCLUDED_OPTION] = show
            }
        }
    }

    override suspend fun updateAppLockEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.APP_LOCK_ENABLED] = enabled
            }
        }
    }

    override suspend fun updateAppAutoLockInterval(interval: AppAutoLockInterval) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.APP_AUTO_LOCK_INTERVAL] = interval.name
            }
        }
    }

    override suspend fun updateAppLocked(locked: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.IS_APP_LOCKED] = locked
            }
        }
    }

    override suspend fun updateScreenSecurityEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.SCREEN_SECURITY_ENABLED] = enabled
            }
        }
    }

    override suspend fun updateFatalBackupError(error: FatalBackupError?) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.FATAL_BACKUP_ERROR] = error?.name.orEmpty()
            }
        }
    }

    override suspend fun updateRemoteConfigForceRefreshRequired(required: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[Keys.REMOTE_CONFIG_FORCE_REFRESH_REQUIRED] = required
            }
        }
    }

    override suspend fun resetDataPreferences() {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences.remove(Keys.LAST_BACKUP_TIMESTAMP)
                preferences.remove(Keys.FATAL_BACKUP_ERROR)
                preferences.remove(Keys.ALL_TX_SHOW_EXCLUDED_OPTION)
                // Budget and currency live in the cleared database, so onboarding has to run again
                preferences.remove(Keys.SHOW_ONBOARDING)
                // Security toggles all default to off when absent
                preferences.remove(Keys.APP_LOCK_ENABLED)
                preferences.remove(Keys.IS_APP_LOCKED)
                preferences.remove(Keys.SCREEN_SECURITY_ENABLED)
            }
        }
    }

    private object Keys {
        val SHOW_ONBOARDING = booleanPreferencesKey("SHOW_ONBOARDING")
        val APP_THEME = stringPreferencesKey("APP_THEME")
        val DYNAMIC_COLORS_ENABLED = booleanPreferencesKey("DYNAMIC_COLORS_ENABLED")
        val LAST_BACKUP_TIMESTAMP = stringPreferencesKey("LAST_BACKUP_TIMESTAMP")
        val ALL_TX_SHOW_EXCLUDED_OPTION = booleanPreferencesKey("ALL_TX_SHOW_EXCLUDED_OPTION")
        val APP_LOCK_ENABLED = booleanPreferencesKey("APP_LOCK_ENABLED")
        val APP_AUTO_LOCK_INTERVAL = stringPreferencesKey("APP_AUTO_LOCK_INTERVAL")
        val IS_APP_LOCKED = booleanPreferencesKey("IS_APP_LOCKED")
        val SCREEN_SECURITY_ENABLED = booleanPreferencesKey("SCREEN_SECURITY_ENABLED")
        val FATAL_BACKUP_ERROR = stringPreferencesKey("FATAL_BACKUP_ERROR")
        val REMOTE_CONFIG_FORCE_REFRESH_REQUIRED =
            booleanPreferencesKey("REMOTE_CONFIG_FORCE_REFRESH_REQUIRED")
    }
}