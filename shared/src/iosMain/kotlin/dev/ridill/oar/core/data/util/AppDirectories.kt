package dev.ridill.oar.core.data.util

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSCachesDirectory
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

/**
 * The app's Caches directory. iOS may empty it when storage runs low, and it is not in device
 * backups, so it only holds files that can be made again.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun cachesPath(): String = requireNotNull(
    NSFileManager.defaultManager.URLForDirectory(
        directory = NSCachesDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null
    )?.path
) { "No Caches directory" }
