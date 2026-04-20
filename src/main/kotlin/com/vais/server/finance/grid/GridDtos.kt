package com.vais.server.finance.grid

import com.vais.server.finance.common.Category
import com.vais.server.finance.common.Direction
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

enum class Granularity { MONTH, DAY }

data class GridCell(
    val plan: BigDecimal,
    val actual: BigDecimal,
)

data class GridCategoryRow(
    val type: String = "CATEGORY",
    val category: Category,
    val direction: Direction,
    val cells: Map<String, GridCell>,
)

data class GridAccountRow(
    val type: String = "ACCOUNT",
    val accountId: UUID,
    val name: String,
    val currency: String,
    val cells: Map<String, GridCell>,
    val children: List<GridCategoryRow>,
)

data class GridColumn(
    val key: String,
    val type: Granularity,
    val year: Int,
    val month: Int,
    val day: Int? = null,
    val label: String,
)

data class GridResponse(
    val columns: List<GridColumn>,
    val rows: List<GridAccountRow>,
)

data class GridCellWriteRequest(
    @field:NotNull val accountId: UUID,
    @field:NotNull val category: Category,
    @field:NotNull val direction: Direction,
    @field:NotNull val date: LocalDate,
    val plan: BigDecimal? = null,
    val actual: BigDecimal? = null,
)
