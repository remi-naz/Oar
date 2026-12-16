package dev.ridill.oar.core.ui.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.decodeFromSavedState
import androidx.savedstate.serialization.encodeToSavedState
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.util.PlatformTest
import dev.ridill.oar.util.assertThat
import kotlin.test.Test
import kotlinx.serialization.PolymorphicSerializer

/**
 * Without reflection, the root back stack saves only the keys listed in
 * [oarNavKeySavedStateConfiguration]. Every route the app declares must round-trip through it.
 */
class OarNavKeySavedStateTest : PlatformTest() {

    private val allRoutes: List<NavKey> = listOf(
        OnboardingRoute,
        DashboardRoute,
        AddEditTransactionRoute(transactionId = 4L, linkFolderId = 2L, isDuplicateMode = true),
        AllTransactionsRoute,
        StatisticsRoute,
        AllFoldersRoute,
        FolderDetailsRoute(folderId = 3L),
        AddEditFolderSheetRoute(folderId = 3L),
        FolderSelectionSheetRoute(preselectedId = 3L),
        AllTagsRoute,
        AddEditTagSheetRoute(tagId = 5L, prefilledName = "Food"),
        TagSelectionSheetRoute(preselectedId = 5L),
        AllSchedulesRoute,
        AddEditScheduleRoute(scheduleId = 6L),
        AllMoneyPilesRoute,
        MoneyPileDetailsRoute(pileId = 7L),
        AddEditMoneyPileRoute(pileId = 7L),
        MoneyPileFundMovementRoute(pileId = 7L, movement = FundMovement.OUT),
        PileSweepOutConfirmationSheetRoute(pileId = 7L),
        SettingsRoute,
        UpdateBudgetSheetRoute,
        BackupSettingsRoute,
        BackupEncryptionRoute,
        SecuritySettingsRoute,
        HelpRoute,
        BudgetCyclesRoute,
        CurrencySelectionSheetRoute(preSelectedCurrCode = "EUR"),
        CycleSelectionSheetRoute(preselectedId = 8L),
    )

    @Test
    fun everyRoute_roundTripsThroughTheConfiguration() {
        val serializer = PolymorphicSerializer(NavKey::class)
        allRoutes.forEach { route ->
            val saved = encodeToSavedState(serializer, route, oarNavKeySavedStateConfiguration)
            val restored = decodeFromSavedState(serializer, saved, oarNavKeySavedStateConfiguration)
            assertThat(restored).isEqualTo(route)
        }
    }
}
