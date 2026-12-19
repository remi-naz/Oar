package dev.ridill.oar.core.data.util

import java.util.UUID

internal fun String.toUUID(): UUID = UUID.nameUUIDFromBytes(this.toByteArray())
