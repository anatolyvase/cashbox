package com.fichadorada.cashbox.feature.tables.models

import com.fichadorada.cashbox.http.serialization.TablesResponseDto

data class Table(
    val id: Int,
    val name: String,
    val status: TableStatus,
    val classType: String,
    val boxes: List<Box>
)

fun TablesResponseDto.toDomain(): List<Table> =
    map { (id, dto) ->
        Table(
            id = id,
            name = dto.tableName,
            status = TableStatus.from(dto.tableStatus),
            classType = dto.tableClass,
            boxes = dto.boxes.map { it.toDomain() }
        )
    }