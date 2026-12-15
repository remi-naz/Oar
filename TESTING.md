# Testing guide

How Oar is tested on the `323-multiplatform-migration` branch: the libraries, where each kind of
test lives, the commands, and templates copied from real tests in this repo. The rules are in
[DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) section 12 (`DEV-62` to `DEV-68`, `DEV-76`) and
section 13 (`DEV-69` to `DEV-72`). This guide explains how to follow them; where it repeats a rule it
cites the ID, and the rule wins if the two ever differ.

## 1. Libraries

| Library | Where | Used for |
|---|---|---|
| JUnit 4 (`junit` 4.13.2) | `app` unit tests | Test runner, `@Test`, `@Before`, `@Rule`, `TemporaryFolder` |
| Truth (`com.google.truth` 1.4.5) | `app` unit and instrumented tests | `assertThat(...)` |
| Robolectric 4.18.1 | `app` unit tests | Android classes on the JVM (`Context`, Room's Android driver, `SavedState`, Compose Resources lookups) |
| kotlinx-coroutines-test | `app` unit tests, `shared` `commonTest` | `runTest`, `TestDispatcher`, `Dispatchers.setMain` |
| AndroidX Test (`androidx.test.ext:junit`) | `app` unit and instrumented tests | `ApplicationProvider.getApplicationContext()` |
| Room testing (`room-testing`) | `app` unit tests | `MigrationTestHelper` for migration tests |
| WorkManager testing (`work-testing`) | `app` unit tests | `KoinGraphTest` builds every worker through `KoinWorkerFactory` |
| Ktor client mock (`ktor-client-mock`) | `app` unit tests | `MockEngine` for `GDriveApiTest` |
| kotlin-test (`kotlin.test`) | `shared` `commonTest` | Assertions that run on every target |
| SQLite bundled driver (`sqlite-bundled`, `sqlite-bundled-jvm` for host tests) | `shared` `commonTest` | Real in-memory SQLite on Android host and iOS |
| Espresso, Compose `ui-test-junit4` | `app` instrumented tests | Declared; no Compose UI test exists yet |

There is no mocking library, on purpose: tests use fakes (`DEV-64`). Adding one, or any other
test library (for example Turbine for flows, or Roborazzi for screenshot tests), needs the
developer's approval first (`DEV-56`, `AGENT-07`). None of the templates below needs a library
that is not already in the project.

## 2. Where tests live

| Kind of test | Location | Runner |
|---|---|---|
| Unit tests of `app` and `shared` code (logic, ViewModels, repositories, DataStore, DI, saved state, migrations) | `app/src/test/java/dev/ridill/oar/<same package as the code>` | JUnit 4, Robolectric when Android is needed |
| Shared fakes | `app/src/test/java/dev/ridill/oar/fakes/` | |
| Test rules | `app/src/test/java/dev/ridill/oar/util/` (`MainDispatcherRule`, `DefaultTimeZoneRule`) | |
| Database test helpers | `app/src/test/java/dev/ridill/oar/core/data/db/DbTestSupport.kt` | |
| Common tests that must pass on every target | `shared/src/commonTest/kotlin/dev/ridill/oar/...` (today only `KeysetCursorTest`) | `kotlin.test`, Android host JVM and iOS simulator |
| Instrumented tests (Android Keystore, argon2 native library) | `app/src/androidTest/java/dev/ridill/oar/core/data/crypto/` | AndroidJUnitRunner on a device |

Test classes are named `<ClassUnderTest>Test`, or `<ClassUnderTest><Topic>Test` when one class has
several focused files (`SettingsViewModelLogoutTest`, `ScheduleDateCalculatorBoundaryTest`)
(`DEV-62`). Tests of `shared` classes live in `app/src/test` until the test migration phase of
`KMP_MIGRATION_PLAN.md` moves them; see `ARCHITECTURE.md` section 13, item 10.

## 3. Commands

```bash
# Everything DEV-69 needs
./gradlew testInternalDebugUnitTest
./gradlew :shared:allTests
./gradlew :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64
./gradlew assembleInternalDebug
.github/scripts/check_kmp_imports.sh

# One test class, or one test method
./gradlew testInternalDebugUnitTest --tests "dev.ridill.oar.tags.domain.util.EditDistanceTest"
./gradlew testInternalDebugUnitTest --tests "dev.ridill.oar.tags.domain.util.EditDistanceTest.transposition_costsOneEdit"

# Every test in a package
./gradlew testInternalDebugUnitTest --tests "dev.ridill.oar.core.data.db.*"

# Shared common tests on one target
./gradlew :shared:testAndroidHostTest          # Android host JVM
./gradlew :shared:iosSimulatorArm64Test        # iOS simulator (needs Xcode on macOS)

# Instrumented tests (needs a connected device or emulator)
./gradlew connectedInternalDebugAndroidTest

# Re-run tests that Gradle thinks are up to date
./gradlew testInternalDebugUnitTest --rerun-tasks
```

Reports are written to `app/build/reports/tests/testInternalDebugUnitTest/index.html` and
`shared/build/reports/tests/`.

## 4. Templates

Each template is taken from a real test. Copy the real file next to it when you need more.

### 4.1 Pure business logic

From `app/src/test/java/dev/ridill/oar/tags/domain/util/EditDistanceTest.kt`. No runner, no
Android, one behaviour per test, named `subject_condition_result` style.

```kotlin
package dev.ridill.oar.tags.domain.util

import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class EditDistanceTest {

    private lateinit var editDistance: EditDistance

    @Before
    fun setUp() {
        editDistance = EditDistance()
    }

    @Test
    fun transposition_costsOneEdit() {
        assertThat(editDistance.withinDistance("teh", "the", maxDistance = 1)).isEqualTo(1)
    }

    @Test
    fun distanceBeyondMax_returnsNull() {
        assertThat(editDistance.withinDistance("gym", "gas", maxDistance = 1)).isNull()
    }
}
```

Date and cycle logic also needs month-end, leap-day and time-zone cases (`DEV-66`); see
`CycleDateCalculatorTest`, `ScheduleDateCalculatorBoundaryTest` and `DefaultTimeZoneRule`.

### 4.2 ViewModels

From `app/src/test/java/dev/ridill/oar/settings/presentation/settings/SettingsViewModelLogoutTest.kt`.
Build the ViewModel directly with fakes, a real `EventBus` and `SavedStateHandle()`; replace
`Dispatchers.Main` with `MainDispatcherRule`; keep `state` hot by collecting it in
`backgroundScope`; collect `events` into a list.

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelLogoutTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepo = FakeAuthRepository()
    private val dataResetRepo = FakeDataResetRepository()
    private val eventBus = EventBus<SettingsViewModel.SettingsEvent>()

    private fun viewModel() = SettingsViewModel(
        savedStateHandle = SavedStateHandle(),
        settingsRepo = FakeSettingsRepository(),
        authRepo = authRepo,
        backupSettingsRepo = FakeBackupSettingsRepository(),
        dataResetRepo = dataResetRepo,
        eventBus = eventBus
    )

    @Test
    fun confirmClear_clearThrows_reportsErrorAndResetsProgress() = runTest(mainDispatcherRule.testDispatcher) {
        dataResetRepo.failure = IllegalStateException("boom")
        val vm = viewModel()
        backgroundScope.launch { vm.state.collect {} }
        val events = mutableListOf<SettingsViewModel.SettingsEvent>()
        backgroundScope.launch { vm.events.collect { events += it } }

        vm.onLogoutClearDataConfirm()

        assertThat(events.single()).isInstanceOf(SettingsViewModel.SettingsEvent.ShowUiMessage::class.java)
        assertThat(vm.state.value.isClearingLocalData).isFalse()
    }
}
```

A ViewModel that formats amounts or dates, or reads Compose Resources, also needs
`@RunWith(RobolectricTestRunner::class)` and the real `JdkCurrencyInfoProvider`,
`JdkNumberFormatter` and `JdkDateFormatter`; see `AddEditTransactionViewModelTest`. A ViewModel
with a route takes the route as a constructor parameter; pass a route value in the test as
`KoinGraphTest` does.

### 4.3 Fakes

From `app/src/test/java/dev/ridill/oar/fakes/FakeRepositories.kt`. A fake implements the
interface, counts calls, lets the test inject a failure, and can call back so a test can check
the order of side effects.

```kotlin
class FakeDataResetRepository(
    private val onClear: () -> Unit = {}
) : DataResetRepository {

    /** Thrown from [clearAllLocalData] when set */
    var failure: Throwable? = null
    var clearCount = 0
        private set

    override suspend fun clearAllLocalData() {
        clearCount++
        onClear()
        failure?.let { throw it }
    }
}
```

Put a new fake in the matching file under `fakes/` (`FakeRepositories.kt`, `FakePreferences.kt`,
`FakeWorkManagers.kt`, `FakeReminders.kt`, `FakeRemoteConfigService.kt`) (`DEV-64`).

### 4.4 Repositories against the real database

From `app/src/test/java/dev/ridill/oar/settings/data/repository/DataResetRepositoryImplTest.kt`.
Use an in-memory `OarDatabase` on the same driver as the app, with the provided auto-migration
specs, and fakes for everything that is not the database.

```kotlin
@RunWith(RobolectricTestRunner::class)
class DataResetRepositoryImplTest {

    private lateinit var db: OarDatabase
    private lateinit var repo: DataResetRepositoryImpl

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            OarDatabase::class.java
        ).setDriver(AndroidSQLiteDriver())
            .addProvidedAutoMigrationSpecs()
            .allowMainThreadQueries()
            .build()

        repo = DataResetRepositoryImpl(
            database = db,
            databaseCleaner = AndroidDatabaseCleaner(db),
            preferencesManager = FakePreferencesManager(),
            // ... other fakes
        )
    }

    @After
    fun tearDown() {
        db.close()
    }
}
```

Seed rows through the DAOs (`db.schedulesDao().upsert(...)`) and read raw rows with
`db.queryAllBlocking(sql) { ... }` from `DbTestSupport.kt`. `RoomDatabase.query` does not work
with a driver.

### 4.5 Settings storage (DataStore)

From `app/src/test/java/dev/ridill/oar/core/data/preferences/PreferencesManagerResetTest.kt`.
Build a real `DataStore` on a file in a `TemporaryFolder`, wrap it in the real manager, and cancel
its scope after the test.

```kotlin
class PreferencesManagerResetTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val dataStoreScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @After
    fun tearDown() {
        dataStoreScope.cancel()
    }

    private fun manager() = PreferencesManagerImpl(
        DataStore.Builder(
            storage = FileStorage(
                serializer = PreferencesFileSerializer,
                produceFile = { File(tmp.root, "prefs.preferences_pb") }
            ),
            context = dataStoreScope.coroutineContext
        ).build()
    )

    @Test
    fun resetDataPreferences_keepsAppearance() = runTest {
        val manager = manager()
        manager.updateAppThem(AppTheme.DARK)

        manager.resetDataPreferences()

        assertThat(manager.preferences.first().appTheme).isEqualTo(AppTheme.DARK)
    }
}
```

A change to a stored key or value format also needs a test that reads data written the old way
(`DEV-45`, `DEV-46`).

### 4.6 Database migrations

From `app/src/test/java/dev/ridill/oar/core/data/db/FolderArchiveMigrationTest.kt` (an
auto-migration) and `LegacyMigrationsTest.kt` (manual migrations). `driverMigrationTestHelper`
runs on the app's `AndroidSQLiteDriver` and reads the schema JSON from `shared/schemas`.

```kotlin
@RunWith(RobolectricTestRunner::class)
class FolderArchiveMigrationTest {

    @get:Rule
    val helper = driverMigrationTestHelper("folder-archive-migration-test")

    @Test
    fun migrate12To13_existingFoldersAreNotArchived() {
        helper.createDatabase(12).apply {
            execSQL(
                "INSERT INTO folder_table (id, name, created_timestamp, is_excluded) " +
                    "VALUES (1, 'Trip', '2024-01-01T00:00:00Z', 0)"
            )
            close()
        }

        // Auto-migration: no list. A manual one passes it: listOf(MIGRATION_5_6)
        val migrated = helper.runMigrationsAndValidate(13, emptyList())

        val rows = migrated.queryAll(
            "SELECT name, archived_timestamp FROM folder_table WHERE id = 1"
        ) { it.getText(0) to it.isNull(1) }
        assertThat(rows).containsExactly("Trip" to true)
    }
}
```

Insert rows at the old version, migrate, and check the rows survived with the right values, not
only that the schema validates. Every schema change needs one (`DEV-40`, `DEV-41`, `DEV-65`).
`OarDatabaseOpenTest` builds and opens a fresh database through the app's real builder in the
Koin graph, which catches a provided auto-migration spec missing from the builder.

### 4.7 Navigation keys and saved state

From `app/src/test/java/dev/ridill/oar/core/ui/util/SavedStateSerializationTest.kt`. Every type
kept in saved state, including route keys and `UiText`, must survive the encode and decode the
system runs on process death (`ARCH-22`, `DEV-49`).

```kotlin
@RunWith(RobolectricTestRunner::class)
class SavedStateSerializationTest {

    @Test
    fun uiText_roundTrips() {
        val serializer = UiText.serializer()
        assertRoundTrips(serializer, UiText.PluralResource(Res.plurals.days_past, 3, "3"))
    }

    private fun <T> assertRoundTrips(serializer: KSerializer<T>, value: T) {
        val restored = decodeFromSavedState(serializer, encodeToSavedState(serializer, value))
        assertThat(restored).isEqualTo(value)
    }
}
```

`OarDeepLink.resolve` has no test yet. No Compose UI or screenshot test exists; adding one needs
the developer's approval if it needs a new library.

### 4.8 Dependency injection

`app/src/test/java/dev/ridill/oar/di/KoinGraphTest.kt` replaces Hilt's compile-time check. It
starts Koin with `oarModules + platformFakes` under Robolectric and:

- resolves every definition (`everyDefinitionResolves`), passing a route from the `routes` map to
  ViewModels that take one;
- checks the shared modules are in `oarModules`;
- builds every worker through `KoinWorkerFactory`;
- scans the sources so every ViewModel and worker class is registered.

When you add a ViewModel with a route, add it to `routes`:

```kotlin
private val routes: Map<KClass<*>, NavKey> = mapOf(
    FolderDetailsViewModel::class to FolderDetailsRoute(folderId = 1L),
    // YourViewModel::class to YourRoute(id = 1L),
)
```

When you add a binding that needs the real Android platform (Firebase, the Keystore, a native
library), add a fake for it in `platformFakes` (`DEV-64`, `ARCH-36`).

### 4.9 Common tests on every target

From `shared/src/commonTest/kotlin/dev/ridill/oar/core/data/db/KeysetCursorTest.kt`. Only
`kotlin.test`, and the bundled SQLite driver for a real database.

```kotlin
class KeysetCursorTest {

    private lateinit var connection: SQLiteConnection

    @BeforeTest
    fun setUp() {
        connection = BundledSQLiteDriver().open(":memory:")
        connection.execSQL("CREATE TABLE item (id INTEGER PRIMARY KEY, name TEXT NOT NULL, created INTEGER NOT NULL)")
    }

    @AfterTest
    fun tearDown() {
        connection.close()
    }

    @Test
    fun pagingForward_visitsEveryRowOnceInOrder() {
        // ... page through with the seek predicate
        assertEquals(expectedOrder, visited.map { it.id })
    }
}
```

Run it with `./gradlew :shared:allTests`.

### 4.10 Network calls

`app/src/test/java/dev/ridill/oar/settings/data/remote/GDriveApiTest.kt` builds `GDriveApi` on a
Ktor `HttpClient(MockEngine { request -> respond(...) })` and checks the requests it sends. Tests
never make real network calls (`DEV-68`).

## 5. What is not covered by tests today

- No CI runs the tests; they run only when someone runs them (`ARCHITECTURE.md` section 13,
  item 8).
- No Compose UI tests, screenshot tests or tests of `OarDeepLink`.
- Workers, receivers and notifications have no behaviour tests; `KoinGraphTest` only checks they
  can be built.
- Backup and restore (`BackupService`, `BackupRepositoryImpl`) have no end-to-end test; check them
  on a device (`DEV-71`).
- The crypto managers are tested only as instrumented tests on a device.
