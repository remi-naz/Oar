package dev.ridill.oar.di

import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.moneyPiles.data.notification.PileReminderNotificationHelper
import dev.ridill.oar.moneyPiles.data.pileReminder.AlarmManagerPileReminder
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.pileReminder.PileReminder
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val moneyPileModule = module {
    factory<PileReminder> { AlarmManagerPileReminder(androidContext(), get()) }
    factory<NotificationHelper<MoneyPileDetails>>(OarQualifier.PileReminderNotifications) {
        PileReminderNotificationHelper(androidContext(), get())
    }
}
