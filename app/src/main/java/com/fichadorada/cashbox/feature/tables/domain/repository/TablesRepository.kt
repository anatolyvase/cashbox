package com.fichadorada.cashbox.feature.tables.domain.repository

import com.fichadorada.cashbox.feature.tables.models.BoxHistory
import com.fichadorada.cashbox.feature.tables.models.Table

interface TablesRepository {
    suspend fun getTables(): List<Table>
    suspend fun lockBox(id: String)
    suspend fun unlockBox(id: String)
    suspend fun getBoxHistory(id: Int, count: Int): BoxHistory
    suspend fun refillBox(id: Int, amount: String)

    suspend fun unlockBoxStat(id: String)
    suspend fun withdrawBox(id: Int, amount: String)
}
