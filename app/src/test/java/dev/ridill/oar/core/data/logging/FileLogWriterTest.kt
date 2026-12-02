package dev.ridill.oar.core.data.logging

import androidx.test.core.app.ApplicationProvider
import co.touchlab.kermit.Logger
import co.touchlab.kermit.loggerConfigInit
import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.logging.LogRedactor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FileLogWriterTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private lateinit var logFileManager: LogFileManager
    private lateinit var logger: Logger

    @Before
    fun setUp() {
        logFileManager = LogFileManager(context, scope)
        logger = Logger(
            config = loggerConfigInit(FileLogWriter(logFileManager, LogRedactor())),
            tag = "Test"
        )
    }

    @After
    fun tearDown() {
        context.noBackupFilesDir.deleteRecursively()
    }

    private fun persistedLog(): String {
        logFileManager.flushBlocking()
        return context.noBackupFilesDir.walkTopDown()
            .filter { it.isFile }
            .joinToString("\n") { it.readText() }
    }

    @Test
    fun infoAndAbove_arePersistedWithSeverityAndTag() {
        logger.i(tag = "Tag") { "hello" }
        logger.e(tag = "Tag") { "boom" }

        val log = persistedLog()
        assertThat(log).contains(" I/Tag: hello")
        assertThat(log).contains(" E/Tag: boom")
    }

    @Test
    fun debugAndVerbose_areNotPersisted() {
        logger.d { "debug-only" }
        logger.v { "verbose-only" }

        assertThat(persistedLog()).doesNotContain("-only")
    }

    @Test
    fun messageIsRedacted() {
        logger.w { "token Bearer ya29.a0AfH6SMB-xyz" }

        val log = persistedLog()
        assertThat(log).contains("Bearer [REDACTED]")
        assertThat(log).doesNotContain("ya29")
    }

    @Test
    fun throwableStackTrace_isAppendedAndRedacted() {
        logger.e(throwable = IllegalStateException("user a.b@example.com failed")) { "failure" }

        val log = persistedLog()
        assertThat(log).contains("failure\njava.lang.IllegalStateException")
        assertThat(log).contains("[EMAIL]")
        assertThat(log).doesNotContain("a.b@example.com")
    }

    @Test
    fun throwableWithEmptyMessage_logsStackTraceOnly() {
        logger.e(throwable = IllegalStateException("oops")) { "" }

        assertThat(persistedLog()).contains(" E/Tag".replace("Tag", "Test") + ": java.lang.IllegalStateException: oops")
    }
}
