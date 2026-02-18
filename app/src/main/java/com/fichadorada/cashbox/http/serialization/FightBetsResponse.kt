package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FightBetsResponse(
    val winner1: String,
    val winner2: String,
    val draw: String,

    @SerialName("time_over")
    val timeOver: String,
    @SerialName("time_under")
    val timeUnder: String,

    @SerialName("win_sector_1")
    val winSector1: String,
    @SerialName("win_sector_2")
    val winSector2: String,
    @SerialName("win_sector_3")
    val winSector3: String,
    @SerialName("win_sector_4")
    val winSector4: String,

    @SerialName("winner1_time_over")
    val winner1TimeOver: String,
    @SerialName("winner1_time_under")
    val winner1TimeUnder: String,
    @SerialName("winner2_time_over")
    val winner2TimeOver: String,
    @SerialName("winner2_time_under")
    val winner2TimeUnder: String,

    @SerialName("winner1_sector1")
    val winner1Sector1: String,
    @SerialName("winner1_sector2")
    val winner1Sector2: String,
    @SerialName("winner1_sector3")
    val winner1Sector3: String,
    @SerialName("winner1_sector4")
    val winner1Sector4: String,

    @SerialName("winner2_sector1")
    val winner2Sector1: String,
    @SerialName("winner2_sector2")
    val winner2Sector2: String,
    @SerialName("winner2_sector3")
    val winner2Sector3: String,
    @SerialName("winner2_sector4")
    val winner2Sector4: String,

    @SerialName("p1_name")
    val p1Name: String,
    @SerialName("p2_name")
    val p2Name: String,
) {
    fun toMultiMap(): Map<String, Double> = mapOf(
        "winner1" to winner1.toDouble(),
        "winner2" to winner2.toDouble(),
        "draw" to draw.toDouble(),

        "time_over" to timeOver.toDouble(),
        "time_under" to timeUnder.toDouble(),

        "win_sector_1" to winSector1.toDouble(),
        "win_sector_2" to winSector2.toDouble(),
        "win_sector_3" to winSector3.toDouble(),
        "win_sector_4" to winSector4.toDouble(),

        "winner1_time_over" to winner1TimeOver.toDouble(),
        "winner1_time_under" to winner1TimeUnder.toDouble(),
        "winner2_time_over" to winner2TimeOver.toDouble(),
        "winner2_time_under" to winner2TimeUnder.toDouble(),

        "winner1_sector1" to winner1Sector1.toDouble(),
        "winner1_sector2" to winner1Sector2.toDouble(),
        "winner1_sector3" to winner1Sector3.toDouble(),
        "winner1_sector4" to winner1Sector4.toDouble(),

        "winner2_sector1" to winner2Sector1.toDouble(),
        "winner2_sector2" to winner2Sector2.toDouble(),
        "winner2_sector3" to winner2Sector3.toDouble(),
        "winner2_sector4" to winner2Sector4.toDouble(),
    )

    fun toPlayersList(): List<String> {
        return listOf(p1Name, p2Name)
    }
}