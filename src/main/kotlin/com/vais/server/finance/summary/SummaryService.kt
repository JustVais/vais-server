package com.vais.server.finance.summary

import com.vais.server.finance.account.AccountRepository
import com.vais.server.finance.asset.LiquidAssetRepository
import com.vais.server.finance.common.AccountType
import com.vais.server.finance.common.Direction
import com.vais.server.finance.common.Liquidity
import com.vais.server.finance.common.SecurityUtils
import com.vais.server.finance.loan.IssuedLoanRepository
import com.vais.server.finance.loan.LoanStatus
import com.vais.server.finance.recurrence.RecurrenceEngine
import com.vais.server.finance.scheduled.ScheduledOperationRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class SummaryService(
    private val accountRepo: AccountRepository,
    private val loanRepo: IssuedLoanRepository,
    private val assetRepo: LiquidAssetRepository,
    private val scheduledRepo: ScheduledOperationRepository,
    private val engine: RecurrenceEngine,
    private val security: SecurityUtils,
) {

    fun getSummary(): FinanceSummary {
        val userId = security.currentUserId()
        val accounts = accountRepo.findAllByUserIdAndIsActiveTrue(userId)

        val cashTotal = accounts
            .filter { it.type in listOf(AccountType.CASH, AccountType.DEBIT) }
            .fold(BigDecimal.ZERO) { acc, a -> acc + a.balance }

        val creditCardDebt = accounts
            .filter { it.type == AccountType.CREDIT_CARD }
            .fold(BigDecimal.ZERO) { acc, a -> acc + a.balance }

        val loanDebt = accounts
            .filter { it.type == AccountType.CREDIT_LOAN }
            .fold(BigDecimal.ZERO) { acc, a -> acc + a.balance }

        val activeLoans = loanRepo.findAllByUserId(userId).filter { it.status == LoanStatus.ACTIVE }
        val issuedTotal = activeLoans.fold(BigDecimal.ZERO) { acc, l -> acc + l.principal }
        val issuedOverdue = activeLoans
            .filter { it.status == LoanStatus.OVERDUE }
            .fold(BigDecimal.ZERO) { acc, l -> acc + l.principal }

        val assets = assetRepo.findAllByUserId(userId)
        val assetsTotal = assets.fold(BigDecimal.ZERO) { acc, a -> acc + a.currentValue }
        val byLiquidity = LiquidAssetsByLiquidity(
            high   = assets.filter { it.liquidity == Liquidity.HIGH   }.fold(BigDecimal.ZERO) { acc, a -> acc + a.currentValue },
            medium = assets.filter { it.liquidity == Liquidity.MEDIUM }.fold(BigDecimal.ZERO) { acc, a -> acc + a.currentValue },
            low    = assets.filter { it.liquidity == Liquidity.LOW    }.fold(BigDecimal.ZERO) { acc, a -> acc + a.currentValue },
        )

        val forecast = buildForecast(30)

        val netWorth = cashTotal + creditCardDebt + loanDebt + issuedTotal + assetsTotal

        return FinanceSummary(
            netWorth = netWorth,
            cash = CashSummary(total = cashTotal),
            debt = DebtSummary(total = creditCardDebt + loanDebt, creditCards = creditCardDebt, loans = loanDebt),
            issuedLoans = IssuedLoansSummary(total = issuedTotal, overdue = issuedOverdue),
            liquidAssets = LiquidAssetsSummary(total = assetsTotal, byLiquidity = byLiquidity),
            upcoming30Days = forecast,
        )
    }

    private fun buildForecast(days: Int): CashflowForecast {
        val today = LocalDate.now()
        val horizon = today.plusDays(days.toLong())

        val occurrences = scheduledRepo.findAllByAccountUserIdAndIsActiveTrue(security.currentUserId()).flatMap { op ->
            engine.occurrencesBetween(op.recurrence, op.startDate, today, horizon)
                .filter { op.endDate == null || !it.isAfter(op.endDate!!) }
                .map { op.direction to op.amount }
        }

        val income   = occurrences.filter { it.first == Direction.IN  }.fold(BigDecimal.ZERO) { acc, p -> acc + p.second }
        val expenses = occurrences.filter { it.first == Direction.OUT }.fold(BigDecimal.ZERO) { acc, p -> acc + p.second }

        return CashflowForecast(income = income, expenses = expenses.negate(), net = income - expenses)
    }
}
