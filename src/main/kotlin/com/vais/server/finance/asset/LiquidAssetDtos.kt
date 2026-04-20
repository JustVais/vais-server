package com.vais.server.finance.asset

import com.vais.server.finance.common.Liquidity
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

data class LiquidAssetRequest(
    @field:NotBlank val name: String,
    @field:NotNull val type: AssetType,
    @field:Positive val currentValue: BigDecimal,
    val currency: String = "RUB",
    @field:NotNull val liquidity: Liquidity,
    val acquiredAt: LocalDate? = null,
    val notes: String? = null,
)

data class LiquidAssetResponse(
    val id: UUID,
    val name: String,
    val type: AssetType,
    val currentValue: BigDecimal,
    val currency: String,
    val liquidity: Liquidity,
    val acquiredAt: LocalDate?,
    val notes: String?,
    val createdAt: OffsetDateTime,
)

fun LiquidAsset.toResponse() = LiquidAssetResponse(
    id = id,
    name = name,
    type = type,
    currentValue = currentValue,
    currency = currency,
    liquidity = liquidity,
    acquiredAt = acquiredAt,
    notes = notes,
    createdAt = createdAt,
)
