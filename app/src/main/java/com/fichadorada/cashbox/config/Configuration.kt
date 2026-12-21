package com.fichadorada.cashbox.config

import com.fichadorada.cashbox.http.serialization.GameType
import com.fichadorada.cashbox.models.User

object Configuration {
    const val VERSION_CONTROLLER_URL =
        "http://versioncontroller-alb-2065421421.sa-east-1.elb.amazonaws.com"
    const val QR_URL = "https://miapuesta.pro"
    const val BASE_URL = "https://cbn.ruleta.pro/back/api/v1"

    val availableGameTypes = setOf(
        GameType.ROULETTE13,
        GameType.LOTTO100,
        GameType.LOTTO100V3,
        GameType.RACE6,
        GameType.RACE8,
        GameType.RACE7,
        GameType.LOTOX,
        GameType.ROULETTE,
        GameType.KENO,
        GameType.FIGHT,
        GameType.LUCKY6,
    )

    var user = User("unknown", "")
}