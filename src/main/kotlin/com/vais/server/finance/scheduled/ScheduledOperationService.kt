package com.vais.server.finance.scheduled

import com.vais.server.exception.NotFoundException
import com.vais.server.finance.account.AccountService
import com.vais.server.finance.common.SecurityUtils
import com.vais.server.finance.recurrence.RecurrenceEngine
import com.vais.server.finance.transaction.TransactionService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

@Service
@Transactional(readOnly = true)
class ScheduledOperationService(
    private val repo: ScheduledOperationRepository,
    private val accountService: AccountService,
    private val transactionService: TransactionService,
    private val engine: RecurrenceEngine,
    private val security: SecurityUtils,
) {

    fun findAll(): List<ScheduledOperation> = repo.findAllByAccountUserIdAndIsActiveTrue(security.currentUserId())

    fun findById(id: UUID): ScheduledOperation =
        repo.findByIdAndAccountUserId(id, security.currentUserId())
            ?: throw NotFoundException("Scheduled operation not found: $id")

    fun upcoming(days: Int): List<UpcomingOccurrence> {
        val today = LocalDate.now()
        val horizon = today.plusDays(days.toLong())
        return repo.findAllByAccountUserIdAndIsActiveTrue(security.currentUserId()).flatMap { op ->
            engine.occurrencesBetween(op.recurrence, op.startDate, today, horizon)
                .filter { op.endDate == null || !it.isAfter(op.endDate) }
                .map { date ->
                    UpcomingOccurrence(
                        operationId = op.id,
                        name = op.name,
                        accountId = op.account.id,
                        category = op.category,
                        amount = op.amount,
                        direction = op.direction,
                        date = date,
                    )
                }
        }.sortedBy { it.date }
    }

    @Transactional
    fun create(req: ScheduledOperationRequest): ScheduledOperation {
        val account = accountService.findById(req.accountId)
        val op = ScheduledOperation(
            account = account,
            name = req.name,
            category = req.category,
            amount = req.amount,
            direction = req.direction,
            recurrence = req.recurrence,
            startDate = req.startDate,
            endDate = req.endDate,
            nextOccurrence = req.startDate,
        )
        return repo.save(op)
    }

    @Transactional
    fun update(id: UUID, req: ScheduledOperationRequest): ScheduledOperation = findById(id).apply {
        name = req.name
        category = req.category
        amount = req.amount
        direction = req.direction
        recurrence = req.recurrence
        startDate = req.startDate
        endDate = req.endDate
        nextOccurrence = engine.nextOccurrence(req.recurrence, LocalDate.now()) ?: req.startDate
    }

    @Transactional
    fun delete(id: UUID) {
        findById(id).apply { isActive = false }
    }

    @Transactional
    fun execute(id: UUID): UUID {
        val op = findById(id)
        val date = op.nextOccurrence ?: LocalDate.now()

        val tx = transactionService.createFromScheduled(
            accountId = op.account.id,
            amount = op.amount,
            direction = op.direction,
            category = op.category,
            date = date,
            scheduledOperationId = op.id,
        )

        op.occurrencesCount++
        val next = engine.nextOccurrence(op.recurrence, date)
        val maxReached = op.recurrence.maxOccurrences?.let { op.occurrencesCount >= it } ?: false
        val afterEnd = next == null || (op.endDate != null && next.isAfter(op.endDate!!))

        if (maxReached || afterEnd) {
            op.isActive = false
            op.nextOccurrence = null
        } else {
            op.nextOccurrence = next
        }

        return tx.id
    }
}
