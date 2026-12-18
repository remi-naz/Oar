package dev.ridill.oar.di

import dev.ridill.oar.account.data.service.IosGoogleSignIn
import dev.ridill.oar.core.data.firebase.IosFirebase
import dev.ridill.oar.settings.data.appInit.IosForegroundWork
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatform

/**
 * Starts Koin with every iOS module. The iOS host app calls it once, before any shared screen, as
 * `OarApplication` does on Android, with its Firebase and Google Sign-In, each null when it is not
 * configured. Sign-in needs both. Public for Swift.
 */
fun initOarKoin(firebase: IosFirebase?, googleSignIn: IosGoogleSignIn?) {
    startKoin { modules(oarIosModules(firebase, googleSignIn)) }
}

/**
 * Does on iOS what Android's boot receiver, alarms and daily worker do in the background: completes
 * an overdue cycle, records pile reminders that came due, and sets every reminder again. The iOS
 * host app calls it each time the app comes to the foreground. Does nothing before onboarding is
 * done. Public for Swift.
 */
fun onOarAppForeground() {
    val koin = KoinPlatform.getKoin()
    koin.get<CoroutineScope>(OarQualifier.ApplicationScope).launch {
        koin.get<IosForegroundWork>().run()
    }
}
