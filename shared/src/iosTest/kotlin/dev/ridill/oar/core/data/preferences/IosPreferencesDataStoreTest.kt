package dev.ridill.oar.core.data.preferences

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IosPreferencesDataStoreTest {

    private val directory = NSTemporaryDirectory() + NSUUID().UUIDString

    @AfterTest
    fun tearDown() {
        FileSystem.SYSTEM.deleteRecursively(directory.toPath())
    }

    @Test
    fun filesKeepTheAndroidNames() {
        assertEquals(
            "$directory/datastore/preferences.preferences_pb",
            preferencesDataStorePath(PreferencesManager.NAME, directory).toString()
        )
        assertTrue(
            preferencesDataStorePath("anim_preferences", directory).toString()
                .endsWith("/datastore/anim_preferences.preferences_pb")
        )
    }

    @Test
    fun valuesPersistInTheFile() = runTest {
        val key = stringPreferencesKey("APP_THEME")
        val store = buildIosPreferencesDataStore(PreferencesManager.NAME, directory)
        store.edit { it[key] = "DARK" }

        assertEquals("DARK", store.data.first()[key])
        val bytes = FileSystem.SYSTEM.read(preferencesDataStorePath(PreferencesManager.NAME, directory)) {
            readByteArray()
        }
        assertTrue(bytes.decodeToString().contains("DARK"))
    }

    @Test
    fun corruptFile_isReplacedWithEmptyPreferences() = runTest {
        val path = preferencesDataStorePath("corrupt", directory)
        FileSystem.SYSTEM.createDirectories(path.parent!!)
        FileSystem.SYSTEM.write(path) { writeUtf8("not a preferences file") }

        val preferences = buildIosPreferencesDataStore("corrupt", directory).data.first()

        assertTrue(preferences.asMap().isEmpty())
    }
}
