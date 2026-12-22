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


enum class GameType {
    ROULETTE,
    ROULETTE13,
    RACE6,
    RACE8,
    RACE7,
    KENO,
    PICK,
    LOTTO100,
    LOTOX,
    RACE82,
    LOTTO100V3,
    FIGHT,
    LUCKY6,
    UNKNOWN
}

object GameTypeSerializer : KSerializer<GameType> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("GameType", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): GameType {
        val raw = decoder.decodeString()
        return GameType.entries.find { it.name.equals(raw, ignoreCase = true) }
            ?: GameType.UNKNOWN
    }

    override fun serialize(encoder: Encoder, value: GameType) {
        encoder.encodeString(value.name)
    }
}

@Serializable
data class Game(
    val name: String,
    val id: Int,

    @SerialName("game_type")
    @Serializable(with = GameTypeSerializer::class)
    val gameType: GameType = GameType.UNKNOWN,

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
    val exactaEnabled: Boolean? = null,

    @SerialName("trifecta_enabled")
    @Serializable(with = TBooleanAsNullableSerializer::class)
    val trifectaEnabled: Boolean? = null,

    @SerialName("fixed_bet_state")
    val fixedBetState: Boolean? = null,
    @SerialName("fixed_bet")
    val fixedBet: String? = null,
) {

    /** Fixed stake for Keno games, or null when the cashier picks the amount. */
    val activeFixedBet: String?
        get() = fixedBet?.takeIf {
            gameType == GameType.KENO && fixedBetState == true && it.toDoubleOrNull() != null
        }

    @kotlinx.serialization.Transient
    val intervalMinutes: Int = run {
        val regex = Regex("""(?i)(\d{1,2})\s*(?:min|m)\b""")
        regex.find(name)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 3
    }

    @kotlinx.serialization.Transient
    val displayName: String = run {
        val regex = Regex("""(?i)(\d{1,2})\s*(?:min|m)\b""")
        name.substringBefore('.')
            .replace(regex, "")
            .replace(Regex("""\s{2,}"""), " ")
            .replace(Regex("""\s*[-–—]\s*$"""), "")
            .trim()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }

    fun getIcon(): Int = when (this.gameType) {
        GameType.ROULETTE -> when {
            name.contains("ruletapro", ignoreCase = true) -> R.drawable.game_roulette_pro
            name.contains("beisbol", ignoreCase = true) -> R.drawable.game_beisbolito
            !betAliasCode.isNullOrEmpty() &&
                    betAliasCode.contains(
                        "animalitos",
                        ignoreCase = true
                    ) -> R.drawable.game_animalitos

            else -> R.drawable.game_roulette
        }

        GameType.ROULETTE13 ->
            if (name.contains("minimalitos", ignoreCase = true)) R.drawable.game_minimalitos
            else R.drawable.game_roulette_pro

        GameType.RACE6, GameType.RACE8, GameType.RACE7, GameType.RACE82 -> raceIcon(name)

        GameType.KENO,
        GameType.PICK,
        GameType.LOTTO100,
        GameType.LOTOX,
        GameType.LOTTO100V3 -> R.drawable.game_keno

        GameType.FIGHT -> R.drawable.game_cockfight
        GameType.LUCKY6 -> R.drawable.game_lucky6


        GameType.UNKNOWN -> R.drawable.game_common
    }

    private fun raceIcon(name: String): Int {
        return when {
            name.contains("dog", ignoreCase = true) -> R.drawable.game_dogs
            name.contains("foxx", ignoreCase = true) -> R.drawable.game_dogs
            name.contains("moto", ignoreCase = true) -> R.drawable.game_moto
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