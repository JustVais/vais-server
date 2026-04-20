package com.vais.server.finance.transaction

import com.vais.server.finance.common.Category
import com.vais.server.finance.common.Direction
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

data class TransactionRequest(
    @field:NotNull val accountId: UUID,
    @field:Positive val amount: BigDecimal,
    @field:NotNull val direction: Direction,
    @field:NotNull val category: Category,
    val description: String? = null,
    @field:NotNull val date: LocalDate,
)

data class TransactionResponse(
    val id: UUID,
    val accountId: UUID,
    val amount: BigDecimal,
    val direction: Direction,
    val category: Category,
    val scheduledOperationId: UUID?,
    val description: String?,
    val date: LocalDate,
    val createdAt: OffsetDateTime,
)

fun Transaction.toResponse() = TransactionResponse(
    id = id,
    accountId = account.id,
    amount = amount,
    direction = direction,
    category = category,
    scheduledOperationId = scheduledOperationId,
    description = description,
    date = date,
    createdAt = createdAt,
)
