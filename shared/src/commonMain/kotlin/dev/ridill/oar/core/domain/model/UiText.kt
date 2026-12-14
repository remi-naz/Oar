package dev.ridill.oar.core.domain.model

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.allPluralStringResources
import dev.ridill.oar.shared.resources.allStringResources
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource

/**
 * Text to show the user, as a Compose string resource or a ready string. Resolved in the UI layer
 * by `asString()` and `getString()` in core/ui/util/UiTextResolver.kt.
 *
 * Serializable so ViewModels can keep it in saved state. Resources are saved by their key (the
 * name in strings.xml) and looked up again in [Res] when read back.
 */
@Serializable
sealed class UiText {
    abstract val isErrorText: Boolean

    @Serializable
    data class StringResource(
        @Serializable(with = StringResourceKeySerializer::class)
        val resource: org.jetbrains.compose.resources.StringResource,
        override val isErrorText: Boolean = false,
        val args: List<String> = emptyList()
    ) : UiText()

    @Serializable
    data class DynamicString(
        val message: String,
        override val isErrorText: Boolean = false
    ) : UiText()

    @Serializable
    data class PluralResource(
        @Serializable(with = PluralStringResourceKeySerializer::class)
        val resource: PluralStringResource,
        val count: Int,
        val args: List<String>
    ) : UiText() {
        constructor(resource: PluralStringResource, count: Int, vararg args: String) :
            this(resource, count, args.toList())

        override val isErrorText: Boolean get() = false
    }

    companion object {
        fun empty(): UiText = DynamicString("")
    }
}

internal object StringResourceKeySerializer : KSerializer<StringResource> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("dev.ridill.oar.StringResource", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: StringResource) =
        encoder.encodeString(value.key)

    override fun deserialize(decoder: Decoder): StringResource {
        val key = decoder.decodeString()
        return Res.allStringResources[key]
            ?: throw SerializationException("Unknown string resource '$key'")
    }
}

internal object PluralStringResourceKeySerializer : KSerializer<PluralStringResource> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("dev.ridill.oar.PluralStringResource", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: PluralStringResource) =
        encoder.encodeString(value.key)

    override fun deserialize(decoder: Decoder): PluralStringResource {
        val key = decoder.decodeString()
        return Res.allPluralStringResources[key]
            ?: throw SerializationException("Unknown plural string resource '$key'")
    }
}
