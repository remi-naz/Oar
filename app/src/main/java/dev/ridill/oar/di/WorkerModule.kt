package dev.ridill.oar.di

import androidx.work.WorkerParameters
import dev.ridill.oar.budgetCycles.domain.cycleManager.CycleCatchUpWorker
import dev.ridill.oar.moneyPiles.domain.pileReminder.RestorePileRemindersWorker
import dev.ridill.oar.schedules.domain.scheduleReminder.RestoreScheduleRemindersWorker
import dev.ridill.oar.settings.domain.appInit.BudgetCycleInitWorker
import dev.ridill.oar.settings.domain.appInit.CurrencyInitWorker
import dev.ridill.oar.settings.domain.backup.workers.GDriveDataBackupWorker
import dev.ridill.oar.settings.domain.backup.workers.GDriveDataDownloadWorker
import dev.ridill.oar.settings.domain.backup.workers.GDriveDataRestoreWorker
import dev.ridill.oar.settings.domain.backup.workers.RestoreBackupJobsWorker
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.worker
import org.koin.dsl.module

/**
 * Workers are created by [org.koin.androidx.workmanager.factory.KoinWorkerFactory], which looks
 * them up by class name and passes the [WorkerParameters] as a parameter.
 */
internal val workerModule = module {
    worker { (params: WorkerParameters) ->
        BudgetCycleInitWorker(
            appContext = androidContext(),
            workerParams = params,
            repo = get(),
            notificationHelper = get(OarQualifier.BudgetCycleNotifications),
            numberFormatter = get()
        )
    }
    worker { (params: WorkerParameters) ->
        CurrencyInitWorker(
            appContext = androidContext(),
            params = params,
            notificationHelper = get(OarQualifier.AppInitNotifications),
            currencyRepo = get()
        )
    }
    worker { (params: WorkerParameters) ->
        CycleCatchUpWorker(
            appContext = androidContext(),
            workerParams = params,
            repo = get(),
            notificationHelper = get(OarQualifier.BudgetCycleNotifications),
            numberFormatter = get()
        )
    }
    worker { (params: WorkerParameters) ->
        GDriveDataBackupWorker(
            appContext = androidContext(),
            params = params,
            repo = get(),
            notificationHelper = get(OarQualifier.BackupNotifications),
            workManager = get(),
            json = get()
        )
    }
    worker { (params: WorkerParameters) ->
        GDriveDataDownloadWorker(
            appContext = androidContext(),
            params = params,
            repo = get(),
            notificationHelper = get(OarQualifier.BackupNotifications)
        )
    }
    worker { (params: WorkerParameters) ->
        GDriveDataRestoreWorker(
            appContext = androidContext(),
            params = params,
            repo = get(),
            notificationHelper = get(OarQualifier.BackupNotifications)
        )
    }
    worker { (params: WorkerParameters) ->
        RestoreBackupJobsWorker(
            appContext = androidContext(),
            params = params,
            repo = get(),
            notificationHelper = get(OarQualifier.BackupNotifications)
        )
    }
    worker { (params: WorkerParameters) ->
        RestorePileRemindersWorker(
            appContext = androidContext(),
            params = params,
            repo = get(),
            notificationHelper = get(OarQualifier.BackupNotifications)
        )
    }
    worker { (params: WorkerParameters) ->
        RestoreScheduleRemindersWorker(
            appContext = androidContext(),
            params = params,
            repo = get(),
            notificationHelper = get(OarQualifier.BackupNotifications)
        )
    }
}
