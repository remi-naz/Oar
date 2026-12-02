package dev.ridill.oar.settings.domain.repositoty

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.settings.domain.modal.AppTheme
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun refreshCurrentDate()
    fun getCurrentAppTheme(): Flow<AppTheme>
    suspend fun updateAppTheme(theme: AppTheme)
    fun getDynamicColorsEnabled(): Flow<Boolean>
    suspend fun toggleDynamicColors(enabled: Boolean)
}