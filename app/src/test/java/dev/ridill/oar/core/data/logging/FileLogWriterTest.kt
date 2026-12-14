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

    // LogFileManager writes on a background coroutine, so a line can still be in flight after a
    // flush (the writer may hold an earlier line while a flush writes a later one); poll until
    // every expected text has landed instead of reading once.
    private fun persistedLog(vararg until: String): String {
        val deadline = System.currentTimeMillis() + 3_000
        var log: String
        do {
            logFileManager.flushBlocking()
            log = context.noBackupFilesDir.walkTopDown()
                .filter { it.isFile }
                .joinToString("\n") { it.readText() }
            if (until.all { log.contains(it) }) break
            Thread.sleep(10)
        } while (System.currentTimeMillis() < deadline)
        return log
    }

    @Test
    fun infoAndAbove_arePersistedWithSeverityAndTag() {
        logger.i(tag = "Tag") { "hello" }
        logger.e(tag = "Tag") { "boom" }

        val log = persistedLog(" I/Tag: hello", " E/Tag: boom")
        assertThat(log).contains(" I/Tag: hello")
        assertThat(log).contains(" E/Tag: boom")
    }

    @Test
    fun debugAndVerbose_areNotPersisted() {
        logger.d { "debug-only" }
        logger.v { "verbose-only" }
        logger.i { "sentinel" }

        // The sentinel is written after the filtered lines, so once it lands they would have too
        assertThat(persistedLog("sentinel")).doesNotContain("-only")
    }

    @Test
    fun messageIsRedacted() {
        logger.w { "token Bearer ya29.a0AfH6SMB-xyz" }

        val log = persistedLog("token")
        assertThat(log).contains("Bearer [REDACTED]")
        assertThat(log).doesNotContain("ya29")
    }

    @Test
    fun throwableStackTrace_isAppendedAndRedacted() {
        logger.e(throwable = IllegalStateException("user a.b@example.com failed")) { "failure" }

        val log = persistedLog("[EMAIL]")
        assertThat(log).contains("failure\njava.lang.IllegalStateException")
        assertThat(log).contains("[EMAIL]")
        assertThat(log).doesNotContain("a.b@example.com")
    }

    @Test
    fun throwableWithEmptyMessage_logsStackTraceOnly() {
        logger.e(throwable = IllegalStateException("oops")) { "" }

        val expected = " E/Test: java.lang.IllegalStateException: oops"
        assertThat(persistedLog(expected)).contains(expected)
    }
}
