package com.vais.server.finance.summary

import java.math.BigDecimal

data class CashSummary(
    val total: BigDecimal,
)

data class DebtSummary(
    val total: BigDecimal,
    val creditCards: BigDecimal,
    val loans: BigDecimal,
)

data class IssuedLoansSummary(
    val total: BigDecimal,
    val overdue: BigDecimal,
)

data class LiquidAssetsByLiquidity(
    val high: BigDecimal,
    val medium: BigDecimal,
    val low: BigDecimal,
)

data class LiquidAssetsSummary(
    val total: BigDecimal,
    val byLiquidity: LiquidAssetsByLiquidity,
)

data class CashflowForecast(
    val income: BigDecimal,
    val expenses: BigDecimal,
    val net: BigDecimal,
)

data class FinanceSummary(
    val netWorth: BigDecimal,
    val cash: CashSummary,
    val debt: DebtSummary,
    val issuedLoans: IssuedLoansSummary,
    val liquidAssets: LiquidAssetsSummary,
    val upcoming30Days: CashflowForecast,
)
