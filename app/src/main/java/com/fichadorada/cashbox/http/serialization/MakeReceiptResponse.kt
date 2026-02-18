package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.Serializable

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull

object BooleanOrIntAsBooleanSerializer : KSerializer<Boolean> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("BooleanOrIntAsBoolean", PrimitiveKind.BOOLEAN)

    override fun deserialize(decoder: Decoder): Boolean {
        val jsonDecoder = decoder as? JsonDecoder
            ?: return decoder.decodeBoolean()

        val el: JsonElement = jsonDecoder.decodeJsonElement()
        val prim = el as? JsonPrimitive ?: return false

        // 1) true/false
        prim.booleanOrNull?.let { return it }

        // 2) 0/1/2...
        prim.intOrNull?.let { return it != 0 }

        // 3) "0"/"1"/"true"/"false"
        return when (prim.content.trim().lowercase()) {
            "true", "t", "yes", "y", "ok", "success" -> true
            "false", "f", "no", "n", "fail", "failed" -> false
            else -> prim.content.toIntOrNull()?.let { it != 0 } ?: false
        }
    }

    override fun serialize(encoder: Encoder, value: Boolean) {
        encoder.encodeBoolean(value)
    }
}

@Serializable
data class MakeReceiptResponse(
    @Serializable(with = BooleanOrIntAsBooleanSerializer::class)
    val result: Boolean,
    val message: String? = null,
    val receipt: String? = null,
    val html: String? = null,
)
