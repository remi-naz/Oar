package dev.ridill.oar.di

import dev.ridill.oar.application.OarViewModel
import dev.ridill.oar.budgetCycles.presentation.budgetUpdate.UpdateBudgetViewModel
import dev.ridill.oar.budgetCycles.presentation.currencyUpdate.CurrencySelectionViewModel
import dev.ridill.oar.budgetCycles.presentation.cycleHistory.BudgetCyclesViewModel
import dev.ridill.oar.budgetCycles.presentation.cycleSelection.CycleSelectionViewModel
import dev.ridill.oar.dashboard.presentation.DashboardViewModel
import dev.ridill.oar.folders.presentation.addEditFolder.AddEditFolderViewModel
import dev.ridill.oar.folders.presentation.allFolders.AllFoldersViewModel
import dev.ridill.oar.folders.presentation.folderDetails.FolderDetailsViewModel
import dev.ridill.oar.folders.presentation.folderSelection.FolderSelectionViewModel
import dev.ridill.oar.moneyPiles.presentation.addEditPile.AddEditPileViewModel
import dev.ridill.oar.moneyPiles.presentation.allPiles.AllPilesViewModel
import dev.ridill.oar.moneyPiles.presentation.movePileFund.MovePileFundViewModel
import dev.ridill.oar.moneyPiles.presentation.pileDetails.PileDetailViewModel
import dev.ridill.oar.moneyPiles.presentation.sweepout.PileSweepOutViewModel
import dev.ridill.oar.onboarding.presentation.OnboardingViewModel
import dev.ridill.oar.schedules.presentation.addEditSchedule.AddEditScheduleViewModel
import dev.ridill.oar.schedules.presentation.allSchedules.AllSchedulesViewModel
import dev.ridill.oar.settings.presentation.backupEncryption.BackupEncryptionViewModel
import dev.ridill.oar.settings.presentation.backupSettings.BackupSettingsViewModel
import dev.ridill.oar.settings.presentation.help.HelpViewModel
import dev.ridill.oar.settings.presentation.securitySettings.SecuritySettingsViewModel
import dev.ridill.oar.settings.presentation.settings.SettingsViewModel
import dev.ridill.oar.statistics.presentation.StatisticsViewModel
import dev.ridill.oar.tags.presentation.addEditTag.AddEditTagViewModel
import dev.ridill.oar.tags.presentation.allTags.AllTagsViewModel
import dev.ridill.oar.tags.presentation.tagSelection.TagSelectionViewModel
import dev.ridill.oar.transactions.presentation.addEditTransaction.AddEditTransactionViewModel
import dev.ridill.oar.transactions.presentation.allTransactions.AllTransactionsViewModel
import dev.ridill.oar.transactions.presentation.amountTransformation.AmountTransformationViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** The feature ViewModels, which live in commonMain. Scopes are unchanged from app. */
val sharedViewModelModule = module {
    viewModel {
        OarViewModel(
            preferencesManager = get(),
            receiverService = get(),
            appLockScheduler = get(),
            applicationScope = get(OarQualifier.ApplicationScope),
            appInitWorkManager = get(),
            remoteConfigService = get(),
            cycleRepo = get(),
            eventBus = get(),
            currencyInfo = get()
        )
    }
    viewModelOf(::UpdateBudgetViewModel)
    viewModelOf(::CurrencySelectionViewModel)
    viewModelOf(::BudgetCyclesViewModel)
    viewModelOf(::CycleSelectionViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::AddEditFolderViewModel)
    viewModelOf(::AllFoldersViewModel)
    viewModelOf(::FolderDetailsViewModel)
    viewModelOf(::FolderSelectionViewModel)
    viewModelOf(::AddEditPileViewModel)
    viewModelOf(::AllPilesViewModel)
    viewModelOf(::MovePileFundViewModel)
    viewModelOf(::PileDetailViewModel)
    viewModelOf(::PileSweepOutViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AddEditScheduleViewModel)
    viewModelOf(::AllSchedulesViewModel)
    viewModelOf(::BackupEncryptionViewModel)
    viewModelOf(::BackupSettingsViewModel)
    viewModelOf(::HelpViewModel)
    viewModelOf(::SecuritySettingsViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::StatisticsViewModel)
    viewModelOf(::AddEditTagViewModel)
    viewModelOf(::AllTagsViewModel)
    viewModelOf(::TagSelectionViewModel)
    viewModelOf(::AddEditTransactionViewModel)
    viewModelOf(::AllTransactionsViewModel)
    viewModelOf(::AmountTransformationViewModel)
}
