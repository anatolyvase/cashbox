package com.fichadorada.cashbox.feature.tables.models

enum class TableStatus(val value: String) {
    ONLINE("online"),
    OFFLINE("offline");

    companion object {
        fun from(value: String): TableStatus =
            when (value) {
                "online" -> TableStatus.ONLINE
                "offline" -> TableStatus.OFFLINE
                else -> TableStatus.OFFLINE
            }
    }
}