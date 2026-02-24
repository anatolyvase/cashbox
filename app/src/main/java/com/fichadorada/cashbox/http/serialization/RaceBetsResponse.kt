package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.collections.forEach

@Serializable
data class RaceOddsResponse(
    @SerialName("event_date")
    val eventDate: String,

    @SerialName("event_date_ts")
    val eventDateTs: Long,

    @SerialName("main_bets")
    val mainBets: Map<String, MainBet>, // "p1".."p6"

    @SerialName("extra_bets")
    val extraBets: Map<String, String>, // Odd/Even/Lower/Higher -> "2.29"

    @SerialName("exacta_bets")
    val exactaBets: Map<String, Map<String, String>>, // p1 -> (p2 -> "36.89"), "-" тоже строкой

    @SerialName("trifecta_bets_1")
    val trifectaBets1: Map<String, Map<String, String>>,

    @SerialName("trifecta_bets_2")
    val trifectaBets2: Map<String, Map<String, String>>,

    @SerialName("trifecta_bets_3")
    val trifectaBets3: Map<String, Map<String, String>>,

    @SerialName("trifecta_bets_4")
    val trifectaBets4: Map<String, Map<String, String>>,

    @SerialName("trifecta_bets_5")
    val trifectaBets5: Map<String, Map<String, String>>,

    @SerialName("trifecta_bets_6")
    val trifectaBets6: Map<String, Map<String, String>>,

    @SerialName("trifecta_bets_7")
    val trifectaBets7: Map<String, Map<String, String>>? = null,

    @SerialName("trifecta_bets_8")
    val trifectaBets8: Map<String, Map<String, String>>? = null,


    @SerialName("lowest_odds")
    val lowestOdds: Map<String, String> // "2_4_6" -> "48.99"
) {
    fun getTrifectaOdd(
        first: Int,
        second: Int,
        third: Int
    ): Double? {
        val block = when (first) {
            1 -> trifectaBets1
            2 -> trifectaBets2
            3 -> trifectaBets3
            4 -> trifectaBets4
            5 -> trifectaBets5
            6 -> trifectaBets6
            7 -> trifectaBets7
            8 -> trifectaBets8
            else -> null
        } ?: return null

        return block["p$second"]
            ?.get("p$third")
            ?.toDoubleOrNull()
    }

    fun getExactaOdd(
        first: Int,
        second: Int
    ): Double? {
        return exactaBets["p$first"]
            ?.get("p$second")
            ?.toDoubleOrNull()
    }

    fun getWinOdd(
        part: Int
    ): Double? {
        return mainBets["p$part"]
            ?.winOdds
            ?.toDoubleOrNull()
    }

    fun toPlainMap(): Map<String, Double> {
        val result = mutableMapOf<String, Double?>()

        mainBets.forEach { (p, bet) ->
            result["${p}_win"] = bet.winOdds.toDoubleOrNull()
            result["${p}_place"] = bet.placeOdds.toDoubleOrNull()
            result["${p}_show"] = bet.showOdds.toDoubleOrNull()
            result["${p}_no_win"] = bet.noWinOdds.toDoubleOrNull()
            result["${p}_no_place"] = bet.noPlaceOdds.toDoubleOrNull()
            result["${p}_no_show"] = bet.noShowOdds.toDoubleOrNull()
        }

        exactaBets.forEach { (p1, subMap) ->
            subMap.forEach { (p2, odd) ->
                result["exacta_${p1}_${p2}"] = odd.toDoubleOrNull()
            }
        }

        val trifectas = listOf(
            trifectaBets1, trifectaBets2, trifectaBets3, trifectaBets4,
            trifectaBets5, trifectaBets6, trifectaBets7, trifectaBets8
        )
        trifectas.forEachIndexed { index, map ->
            map?.forEach { (p2, subMap) ->
                subMap.forEach { (p3, odd) ->
                    result["trifecta_p${index + 1}_${p2}_${p3}"] = odd.toDoubleOrNull()
                }
            }
        }

        return result.mapValues { it.value ?: 0.0 }
    }
}

fun Map<String, Double>.getTrifectaOdd(
    first: Int,
    second: Int,
    third: Int
): Double? {
    return this["trifecta_p${first}_p${second}_p${third}"]
}

fun Map<String, Double>.getExactaOdd(
    first: Int,
    second: Int
): Double? {
    return this["exacta_p${first}_p$second"]
}

fun Map<String, Double>.getWinOdd(
    part: Int
): Double? {
    return this["p${part}_win"]
}

@Serializable
data class MainBet(
    @SerialName("win_odds")
    val winOdds: String,

    @SerialName("place_odds")
    val placeOdds: String,

    @SerialName("show_odds")
    val showOdds: String,

    @SerialName("no_win_odds")
    val noWinOdds: String,

    @SerialName("no_place_odds")
    val noPlaceOdds: String,

    @SerialName("no_show_odds")
    val noShowOdds: String
)
