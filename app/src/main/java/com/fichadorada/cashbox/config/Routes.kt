package com.fichadorada.cashbox.config

import android.net.Uri
import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.http.serialization.GameType

object Routes {
    const val GAMES = "games"
    const val REPORT = "report"
    const val GAME = "game/{id}/{name}/{type}/{kind}?fixedBet={fixedBet}"
    const val LAST_EVENTS = "last_events/{gameId}/{gameName}"
    const val RECEIPTS = "receipts/{gameName}"
    const val SETTINGS = "settings"
    const val TABLES = "tables"

    fun game(
        id: Int,
        type: GameType,
        name: String,
        kind: String? = null,
        fixedBet: String? = null
    ) = "game/$id/${name}/${type.name}/$kind" +
            (fixedBet?.let { "?fixedBet=${Uri.encode(it)}" } ?: "")

    fun events(gameId: String, gameName: String) = "last_events/$gameId/$gameName"

    fun receiptByGame(gameName: String) = "receipts/$gameName"
}
