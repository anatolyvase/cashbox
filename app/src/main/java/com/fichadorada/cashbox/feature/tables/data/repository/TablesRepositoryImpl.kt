package com.fichadorada.cashbox.feature.tables.data.repository

import com.fichadorada.cashbox.feature.tables.data.TablesApi
import com.fichadorada.cashbox.feature.tables.domain.repository.TablesRepository
import com.fichadorada.cashbox.feature.tables.models.BoxHistory
import com.fichadorada.cashbox.feature.tables.models.Table
import com.fichadorada.cashbox.feature.tables.models.toDomain

class TablesRepositoryImpl(
    private val api: TablesApi
) : TablesRepository {
    override suspend fun getTables(): List<Table> {
        return api.fetchTables().toDomain()
    }

    override suspend fun lockBox(id: String) {
        api.lockBox(id)
    }

    override suspend fun unlockBox(id: String) {
        api.unlockBox(id)
    }

    override suspend fun getBoxHistory(id: Int, count: Int): BoxHistory {
        return api.fetchBoxHistory(id, count).toDomain()
    }

    override suspend fun refillBox(id: Int, amount: String) {
        api.refillBox(id, amount)
    }

    override suspend fun withdrawBox(id: Int, amount: String) {
        api.withdrawBox(id, amount)
    }

    override suspend fun unlockBoxStat(id: String) {
        api.unlockBoxStat(id)
    }
}
