package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameFixedBetTest {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun game(fields: String = "", type: String = "keno") = json.decodeFromString<Game>(
        """{"name":"Keno","id":1,"game_type":"$type","cnt_uncomfirmed":0$fields}"""
    )

    @Test
    fun fixedWhenStateIsTrueAndBetIsSet() {
        assertEquals("2000", game(""","fixed_bet_state":true,"fixed_bet":"2000"""").activeFixedBet)
    }

    @Test
    fun regularInAllOtherCases() {
        assertNull(game(""","fixed_bet_state":true,"fixed_bet":null""").activeFixedBet)
        assertNull(game(""","fixed_bet_state":false,"fixed_bet":null""").activeFixedBet)
        assertNull(game(""","fixed_bet_state":false,"fixed_bet":"2000"""").activeFixedBet)
        assertNull(game().activeFixedBet)
    }

    @Test
    fun ignoredForOtherGames() {
        assertNull(
            game(""","fixed_bet_state":true,"fixed_bet":"2000"""", type = "pick").activeFixedBet
        )
    }
}
