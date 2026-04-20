package com.vais.server.finance.scheduled

import com.vais.server.finance.common.Category
import com.vais.server.finance.common.Direction
import com.vais.server.finance.recurrence.RecurrenceRule
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class ScheduledOperationRequest(
    @field:NotNull val accountId: UUID,
    @field:NotBlank val name: String,
    @field:NotNull val category: Category,
    @field:Positive val amount: BigDecimal,
    @field:NotNull val direction: Direction,
    @field:NotNull val recurrence: RecurrenceRule,
    @field:NotNull val startDate: LocalDate,
    val endDate: LocalDate? = null,
)

data class ScheduledOperationResponse(
    val id: UUID,
    val accountId: UUID,
    val name: String,
    val category: Category,
    val amount: BigDecimal,
    val direction: Direction,
    val recurrence: RecurrenceRule,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val nextOccurrence: LocalDate?,
    val occurrencesCount: Int,
    val isActive: Boolean,
)

data class UpcomingOccurrence(
    val operationId: UUID,
    val name: String,
    val accountId: UUID,
    val category: Category,
    val amount: BigDecimal,
    val direction: Direction,
    val date: LocalDate,
)

fun ScheduledOperation.toResponse() = ScheduledOperationResponse(
    id = id,
    accountId = account.id,
    name = name,
    category = category,
    amount = amount,
    direction = direction,
    recurrence = recurrence,
    startDate = startDate,
    endDate = endDate,
    nextOccurrence = nextOccurrence,
    occurrencesCount = occurrencesCount,
    isActive = isActive,
)
