package com.fichadorada.cashbox.feature.tables.models

enum class BoxState {
    READY,
    NOT_READY,
    LOCKED,
    IN_GAME;

    companion object {
        fun from(value: String): BoxState =
            when (value) {
                "ready" -> READY
                "in_game" -> IN_GAME
                "blocked", "blocked_cashier" -> LOCKED
                "not_ready" -> NOT_READY
                else -> NOT_READY
            }
    }
}