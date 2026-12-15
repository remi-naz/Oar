package dev.ridill.oar.core.data.util

import java.nio.ByteBuffer
import java.util.UUID

internal fun Int.toByteArray(): ByteArray = ByteBuffer.allocate(Int.SIZE_BYTES).putInt(this).array()
internal fun ByteArray.toInt(): Int = ByteBuffer.wrap(this).int

internal fun String.toUUID(): UUID = UUID.nameUUIDFromBytes(this.toByteArray())
