package com.fichadorada.cashbox.feature.tables.models

enum class BoxState {
    READY,
    NOT_READY,
    LOCKED,
    BLOCKED_PAYOUT,
    BLOCKED_STAT,
    IN_GAME;

    companion object {
        fun from(value: String): BoxState =
            when (value) {
                "ready" -> READY
                "in_game" -> IN_GAME
                "blocked_cashier" -> LOCKED
                "not_ready" -> NOT_READY
                "blocked_payout" -> BLOCKED_PAYOUT
                "blocked_stat_pending" -> BLOCKED_STAT
                else -> NOT_READY
            }
    }
}