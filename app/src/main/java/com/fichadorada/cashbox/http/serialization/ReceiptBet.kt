package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder


object SafeDoubleNullableSerializer : KSerializer<Double?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleDouble", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Double?) {
        encoder.encodeString(value?.toString() ?: "")
    }

    override fun deserialize(decoder: Decoder): Double? {
        val raw = decoder.decodeString().trim()
        if (raw.isEmpty()) return null

        val cleaned = raw
            .replace(" ", "")
            .replace(",", "")
            .replace("−", "-")

        return cleaned.toDoubleOrNull()
    }
}

object SafeDoubleSerializer : KSerializer<Double> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleDouble", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Double) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): Double {
        val raw = decoder.decodeString().trim()
        if (raw.isEmpty()) return 0.0

        val cleaned = raw
            .replace(" ", "")
            .replace(",", "")
            .replace("−", "-")

        return cleaned.toDouble()
    }
}

@Serializable
data class ReceiptBet(
    @SerialName("bet_event")
    val betEvent: String,
    val receipt: String,
    @Serializable(with = SafeDoubleSerializer::class)
    @SerialName("bet_sum")
    val betSum: Double,
    @SerialName("bet_value")
    val betValue: String,
    @SerialName("bet_name")
    val betName: String,
    var status: String,
    @Serializable(with = SafeDoubleNullableSerializer::class)
    var payout: Double?,
    @SerialName("payout_num")
    @Serializable(with = SafeDoubleNullableSerializer::class)
    val payoutNum: Double?,
    @SerialName("public_id")
    val publicId: String,
    @SerialName("fid_group")
    val fidGroup: String?,
    @SerialName("bet_alias")
    val betAlias: String?,
    @SerialName("bet_need_translate")
    val needTranslate: String,
    @SerialName("event_date")
    val eventDate: Long,
    @SerialName("game_id")
    val gameId: String,
    @SerialName("game_name")
    val gameName: String,
    @SerialName("animation_duration")
    val animationDuration: Int,
    @SerialName("bet_id")
    val betId: String,
    @SerialName("bonus_multiplier")
    val bonusMultiplier: Double,
    @SerialName("event_result")
    val eventResult: String?,
    @SerialName("total_payout")
    @Serializable(with = SafeDoubleNullableSerializer::class)
    val totalPayout: Double?,
    @SerialName("receipt_rejects_left")
    val receiptRejectsLeft: String,
    @SerialName("bet_value_postfix")
    val postfix: String? = null,
    val ord: Int,
)
