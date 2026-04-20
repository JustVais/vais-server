package com.vais.server.finance.loan

import com.vais.server.finance.recurrence.RecurrenceRule
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

data class IssuedLoanRequest(
    @field:NotBlank val debtorName: String,
    @field:NotNull val principal: BigDecimal,
    @field:PositiveOrZero val interestRate: BigDecimal = BigDecimal.ZERO,
    val currency: String = "RUB",
    @field:NotNull val issueDate: LocalDate,
    @field:NotNull val dueDate: LocalDate,
    val notes: String? = null,
    val paymentRecurrence: RecurrenceRule? = null,
    val paymentAmount: BigDecimal? = null,
)

data class MarkPaidRequest(
    @field:NotNull val paidDate: LocalDate,
    val paidAmount: BigDecimal? = null,
)

data class IssuedLoanPaymentResponse(
    val id: UUID,
    val amount: BigDecimal,
    val dueDate: LocalDate,
    val paidDate: LocalDate?,
    val paidAmount: BigDecimal?,
    val status: PaymentStatus,
)

data class IssuedLoanResponse(
    val id: UUID,
    val debtorName: String,
    val principal: BigDecimal,
    val interestRate: BigDecimal,
    val currency: String,
    val issueDate: LocalDate,
    val dueDate: LocalDate,
    val status: LoanStatus,
    val notes: String?,
    val createdAt: OffsetDateTime,
    val payments: List<IssuedLoanPaymentResponse>,
)

fun IssuedLoanPayment.toResponse() = IssuedLoanPaymentResponse(
    id = id,
    amount = amount,
    dueDate = dueDate,
    paidDate = paidDate,
    paidAmount = paidAmount,
    status = status,
)

fun IssuedLoan.toResponse() = IssuedLoanResponse(
    id = id,
    debtorName = debtorName,
    principal = principal,
    interestRate = interestRate,
    currency = currency,
    issueDate = issueDate,
    dueDate = dueDate,
    status = status,
    notes = notes,
    createdAt = createdAt,
    payments = payments.sortedBy { it.dueDate }.map { it.toResponse() },
)
