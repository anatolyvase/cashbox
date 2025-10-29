package com.fichadorada.cashbox.http.serialization

import com.fichadorada.cashbox.R
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable
data class Game(
    val name: String,
    val id: Int,
    @SerialName("game_type")
    val gameType: GameType,
    @SerialName("game_kind")
    val gameKind: String? = null,
    @SerialName("bet_alias_code")
    val betAliasCode: String? = null,
    @SerialName("extra_bet_type")
    val extraBetType: String? = null,
    @SerialName("cnt_uncomfirmed")
    val cntUnconfirmed: Int,

    @SerialName("main_enabled")
    @Serializable(with = TBooleanAsNullableSerializer::class)
    val mainEnabled: Boolean? = null,

    @SerialName("extra_enabled")
    @Serializable(with = TBooleanAsNullableSerializer::class)
    val extraEnabled: Boolean? = null,

    @SerialName("exacta_enabled")
    @Serializable(with = TBooleanAsNullableSerializer::class)
    val exactaEnabled: Boolean?,

    @SerialName("trifecta_enabled")
    @Serializable(with = TBooleanAsNullableSerializer::class)
    val trifectaEnabled: Boolean? = null,
) {
    @kotlinx.serialization.Transient
    val intervalMinutes: Int = run {
        val regex = Regex("""(?i)(\d{1,2})\s*(?:min|m)\b""")
        regex.find(name)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 3
    }

    @kotlinx.serialization.Transient
    val displayName: String = run {
        val regex = Regex("""(?i)(\d{1,2})\s*(?:min|m)\b""")
        name.replace(regex, "")
            .replace(Regex("""\s{2,}"""), " ")
            .replace(Regex("""\s*[-–—]\s*$"""), "")
            .trim()
    }

    @Serializable
    enum class GameType {
        @SerialName("Roulette")
        ROULETTE,

        @SerialName("Roulette13")
        ROULETTE13,

        @SerialName("Race6")
        RACE6,

        @SerialName("Race8")
        RACE8,

        @SerialName("Keno")
        KENO,

        @SerialName("Pick")
        PICK,

        @SerialName("Lotto100")
        LOTTO100,

        @SerialName("Race82")
        RACE82,

        @SerialName("Lotto100v3")
        LOTTO100V3,

        UNKNOWN
    }

    fun getIcon(): Int = when (this.gameType) {
        GameType.ROULETTE -> when {
            name.contains("spin2win", ignoreCase = true) -> R.drawable.spin2win
            name.contains("beisbol", ignoreCase = true) -> R.drawable.beisbolito_none
            !betAliasCode.isNullOrEmpty() && betAliasCode.contains("animalitos", ignoreCase = true) -> R.drawable.animalitos_none
            else -> R.drawable.roulette3
        }

        GameType.ROULETTE13 ->
            if (name.contains("minimalitos", ignoreCase = true)) R.drawable.minimalitos_black
            else R.drawable.roulette3

        GameType.RACE6, GameType.RACE8 -> raceIcon(name)

        GameType.KENO, GameType.PICK, GameType.LOTTO100, GameType.LOTTO100V3 -> R.drawable.keno_black

        else -> R.drawable.game_common
    }

    private fun raceIcon(name: String): Int {
        return when {
            name.contains("dog", ignoreCase = true) -> R.drawable.game_dogs
            name.contains("moto", ignoreCase = true) -> R.drawable.moto
            name.contains("horse", ignoreCase = true) -> R.drawable.game_horses
            else -> R.drawable.game_common
        }
    }
}

object TBooleanAsNullableSerializer : KSerializer<Boolean?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("TBooleanAsNullable", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): Boolean? {
        val value = decoder.decodeString()
        return if (value == "t") true else null
    }

    @OptIn(ExperimentalSerializationApi::class)
    override fun serialize(encoder: Encoder, value: Boolean?) {
        if (value == true) encoder.encodeString("t")
        else encoder.encodeNull()
    }
}
