package dev.ridill.oar.core.data.util

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/**
 * The app's Application Support directory, created on first use. Files there persist, are not
 * shown to the user and are included in device backups.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun applicationSupportPath(): String = requireNotNull(
    NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null
    )?.path
) { "No Application Support directory" }
