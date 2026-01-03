import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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