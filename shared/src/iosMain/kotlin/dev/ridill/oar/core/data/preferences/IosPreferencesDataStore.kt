package dev.ridill.oar.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import dev.ridill.oar.core.data.util.applicationSupportPath
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import okio.Path
import okio.Path.Companion.toPath

/**
 * A preferences DataStore on iOS, with the same file name and corruption handling as Android's
 * (`<name>.preferences_pb` in a `datastore` folder), kept in Application Support.
 */
internal fun buildIosPreferencesDataStore(
    name: String,
    directory: String = applicationSupportPath()
): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
    produceFile = { preferencesDataStorePath(name, directory) }
)

/** Where [buildIosPreferencesDataStore] keeps the store [name]. */
internal fun preferencesDataStorePath(name: String, directory: String = applicationSupportPath()): Path =
    "$directory/datastore/$name.preferences_pb".toPath()
