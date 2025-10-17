package com.fichadorada.cashbox.config

import com.fichadorada.cashbox.http.serialization.Game

object Routes {
    const val GAMES = "games"
    const val REPORT = "report"
    const val GAME = "game/{id}/{type}"

    fun game(id: Int, type: Game.GameType) = "game/$id/${type.name}"
}