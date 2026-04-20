package com.vais.server.finance.grid

import com.vais.server.finance.account.AccountRepository
import com.vais.server.finance.common.Category
import com.vais.server.finance.common.Direction
import com.vais.server.finance.common.SecurityUtils
import com.vais.server.finance.planned.PlannedValue
import com.vais.server.finance.planned.PlannedValueRepository
import com.vais.server.finance.recurrence.RecurrenceEngine
import com.vais.server.finance.scheduled.ScheduledOperationRepository
import com.vais.server.finance.transaction.Transaction
import com.vais.server.finance.transaction.TransactionRepository
import com.vais.server.finance.transaction.TransactionService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@Service
@Transactional(readOnly = true)
class GridService(
    private val accountRepo: AccountRepository,
    private val transactionRepo: TransactionRepository,
    private val scheduledRepo: ScheduledOperationRepository,
    private val plannedRepo: PlannedValueRepository,
    private val transactionService: TransactionService,
    private val engine: RecurrenceEngine,
    private val security: SecurityUtils,
) {

    fun buildGrid(from: LocalDate, to: LocalDate, granularity: Granularity, accountIds: List<UUID>?): GridResponse {
        val userId = security.currentUserId()
        val accounts = if (accountIds.isNullOrEmpty()) accountRepo.findAllByUserIdAndIsActiveTrue(userId)
                       else accountRepo.findAllById(accountIds).filter { it.isActive && it.user.id == userId }

        val transactions = transactionRepo.findAllByAccountUserIdAndDateBetween(userId, from, to)
        val plannedValues = plannedRepo.findAllByAccountUserIdAndDateBetween(userId, from, to)
        val scheduledOps = scheduledRepo.findAllByAccountUserIdAndIsActiveTrue(userId)

        val columns = buildColumns(from, to, granularity)
        val columnKeys = columns.map { it.key }.toSet()

        val rows = accounts.map { account ->
            val accTx = transactions.filter { it.account.id == account.id }
            val accPlanned = plannedValues.filter { it.account.id == account.id }
            val accScheduled = scheduledOps.filter { it.account.id == account.id }

            val scheduledByDay = accScheduled.flatMap { op ->
                engine.occurrencesBetween(op.recurrence, op.startDate, from, to)
                    .filter { op.endDate == null || !it.isAfter(op.endDate!!) }
                    .map { Triple(it, op.category, op) }
            }

            val categories = (
                accTx.map { it.category to it.direction } +
                accPlanned.map { it.category to it.direction } +
                scheduledByDay.map { it.second to it.third.direction }
            ).toSet()

            val categoryRows = categories.map { (category, direction) ->
                val cells = columns.associate { col ->
                    val (colFrom, colTo) = col.dateRange()

                    val actualSum = accTx
                        .filter { it.category == category && it.date in colFrom..colTo }
                        .fold(BigDecimal.ZERO) { acc, tx ->
                            if (tx.direction == Direction.IN) acc + tx.amount else acc - tx.amount
                        }

                    val planSum = computePlan(
                        category, direction, colFrom, colTo,
                        accPlanned, scheduledByDay.filter { it.second == category && it.third.direction == direction }
                    )

                    col.key to GridCell(plan = planSum, actual = actualSum)
                }
                GridCategoryRow(category = category, direction = direction, cells = cells)
            }

            val accountCells = columns.associate { col ->
                val (colFrom, colTo) = col.dateRange()
                val actual = categoryRows.fold(BigDecimal.ZERO) { acc, r -> acc + (r.cells[col.key]?.actual ?: BigDecimal.ZERO) }
                val plan   = categoryRows.fold(BigDecimal.ZERO) { acc, r -> acc + (r.cells[col.key]?.plan ?: BigDecimal.ZERO) }
                col.key to GridCell(plan = plan, actual = actual)
            }

            GridAccountRow(
                accountId = account.id,
                name = account.name,
                currency = account.currency,
                cells = accountCells,
                children = categoryRows,
            )
        }

        return GridResponse(columns = columns, rows = rows)
    }

    @Transactional
    fun writeCell(req: GridCellWriteRequest) {
        req.plan?.let { amount ->
            val existing = plannedRepo.findByAccountIdAndCategoryAndDate(req.accountId, req.category, req.date)
            if (existing != null) {
                existing.amount = amount
            } else {
                val account = accountRepo.findById(req.accountId).orElseThrow()
                plannedRepo.save(
                    PlannedValue(
                        account = account,
                        category = req.category,
                        direction = req.direction,
                        date = req.date,
                        amount = amount,
                    )
                )
            }
        }

        req.actual?.let { amount ->
            transactionService.create(
                com.vais.server.finance.transaction.TransactionRequest(
                    accountId = req.accountId,
                    amount = amount.abs(),
                    direction = req.direction,
                    category = req.category,
                    date = req.date,
                )
            )
        }
    }

    private fun computePlan(
        category: Category,
        direction: Direction,
        from: LocalDate,
        to: LocalDate,
        planned: List<PlannedValue>,
        scheduled: List<Triple<LocalDate, Category, com.vais.server.finance.scheduled.ScheduledOperation>>,
    ): BigDecimal {
        val plannedDays = planned
            .filter { it.category == category && it.date in from..to }
            .associate { it.date to it.amount }

        val scheduledDays = scheduled
            .filter { it.first in from..to }
            .associate { it.first to it.third.amount }

        val allDays = (plannedDays.keys + scheduledDays.keys).toSet()

        return allDays.fold(BigDecimal.ZERO) { acc, date ->
            val value = plannedDays[date] ?: scheduledDays[date] ?: BigDecimal.ZERO
            if (direction == Direction.IN) acc + value else acc - value
        }
    }

    private fun buildColumns(from: LocalDate, to: LocalDate, granularity: Granularity): List<GridColumn> {
        val cols = mutableListOf<GridColumn>()
        var current = from
        val monthFmt = DateTimeFormatter.ofPattern("MMM yyyy")

        when (granularity) {
            Granularity.MONTH -> {
                var month = from.withDayOfMonth(1)
                while (!month.isAfter(to.withDayOfMonth(1))) {
                    cols.add(GridColumn(
                        key = "${month.year}-${month.monthValue.toString().padStart(2, '0')}",
                        type = Granularity.MONTH,
                        year = month.year,
                        month = month.monthValue,
                        label = month.format(monthFmt),
                    ))
                    month = month.plusMonths(1)
                }
            }
            Granularity.DAY -> {
                while (!current.isAfter(to)) {
                    cols.add(GridColumn(
                        key = current.toString(),
                        type = Granularity.DAY,
                        year = current.year,
                        month = current.monthValue,
                        day = current.dayOfMonth,
                        label = current.toString(),
                    ))
                    current = current.plusDays(1)
                }
            }
        }
        return cols
    }

    private fun GridColumn.dateRange(): Pair<LocalDate, LocalDate> = when (type) {
        Granularity.MONTH -> {
            val first = LocalDate.of(year, month, 1)
            first to first.withDayOfMonth(first.lengthOfMonth())
        }
        Granularity.DAY -> {
            val d = LocalDate.of(year, month, day!!)
            d to d
        }
    }
}
