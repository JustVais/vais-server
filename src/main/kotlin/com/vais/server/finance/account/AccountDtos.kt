package com.vais.server.finance.account

import com.vais.server.finance.common.AccountType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID

data class AccountRequest(
    @field:NotBlank val name: String,
    @field:NotNull val type: AccountType,
    @field:Size(min = 3, max = 3) val currency: String = "RUB",
    val balance: BigDecimal = BigDecimal.ZERO,
    val creditLimit: BigDecimal? = null,
    val interestRate: BigDecimal? = null,
    val minPayment: BigDecimal? = null,
)

@Schema(description = "Account response")
data class AccountResponse(
    val id: UUID,
    val name: String,
    val type: AccountType,
    val currency: String,
    val balance: BigDecimal,
    val creditLimit: BigDecimal?,
    val interestRate: BigDecimal?,
    val minPayment: BigDecimal?,
    val isActive: Boolean,
    val createdAt: OffsetDateTime,
)

fun Account.toResponse() = AccountResponse(
    id = id,
    name = name,
    type = type,
    currency = currency,
    balance = balance,
    creditLimit = creditLimit,
    interestRate = interestRate,
    minPayment = minPayment,
    isActive = isActive,
    createdAt = createdAt,
)
