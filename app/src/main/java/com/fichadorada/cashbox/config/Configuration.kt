package com.fichadorada.cashbox.config

import com.fichadorada.cashbox.http.serialization.Game
import com.fichadorada.cashbox.models.User

object Configuration {
    const val VERSION_CONTROLLER_URL =
        "http://versioncontroller-alb-2065421421.sa-east-1.elb.amazonaws.com"
    const val QR_URL = "https://miapuesta.pro"
    const val BASE_URL = "https://cb.ruleta.pro/midl/api"

    val availableGameTypes = setOf(Game.GameType.ROULETTE13, Game.GameType.LOTTO100, Game.GameType.LOTTO100V3)
    val extraAvailableLabels = listOf("animalitos")

    var user = User("unknown", "")
}