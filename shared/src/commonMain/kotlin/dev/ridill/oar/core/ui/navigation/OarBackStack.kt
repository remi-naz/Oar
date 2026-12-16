package dev.ridill.oar.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * The back stack of the root `NavDisplay`, saved across configuration changes and process death.
 * Android finds each key's serializer by reflection, as before; other platforms need
 * [oarNavKeySavedStateConfiguration].
 */
@Composable
internal expect fun rememberOarBackStack(startKey: NavKey): NavBackStack<NavKey>

/**
 * Every [NavKey] the app navigates to. Without reflection the back stack can only save keys that
 * are listed here, so a new route must be added here too (`OarNavKeySavedStateTest` checks).
 */
internal val oarNavKeySavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(OnboardingRoute::class)
            subclass(DashboardRoute::class)
            subclass(AddEditTransactionRoute::class)
            subclass(AllTransactionsRoute::class)
            subclass(StatisticsRoute::class)
            subclass(AllFoldersRoute::class)
            subclass(FolderDetailsRoute::class)
            subclass(AddEditFolderSheetRoute::class)
            subclass(FolderSelectionSheetRoute::class)
            subclass(AllTagsRoute::class)
            subclass(AddEditTagSheetRoute::class)
            subclass(TagSelectionSheetRoute::class)
            subclass(AllSchedulesRoute::class)
            subclass(AddEditScheduleRoute::class)
            subclass(AllMoneyPilesRoute::class)
            subclass(MoneyPileDetailsRoute::class)
            subclass(AddEditMoneyPileRoute::class)
            subclass(MoneyPileFundMovementRoute::class)
            subclass(PileSweepOutConfirmationSheetRoute::class)
            subclass(SettingsRoute::class)
            subclass(UpdateBudgetSheetRoute::class)
            subclass(BackupSettingsRoute::class)
            subclass(BackupEncryptionRoute::class)
            subclass(SecuritySettingsRoute::class)
            subclass(HelpRoute::class)
            subclass(BudgetCyclesRoute::class)
            subclass(CurrencySelectionSheetRoute::class)
            subclass(CycleSelectionSheetRoute::class)
        }
    }
}
