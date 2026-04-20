package com.vais.server.finance.transaction

import com.vais.server.exception.NotFoundException
import com.vais.server.finance.account.AccountService
import com.vais.server.finance.common.Category
import com.vais.server.finance.common.Direction
import com.vais.server.finance.common.SecurityUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Service
@Transactional(readOnly = true)
class TransactionService(
    private val repo: TransactionRepository,
    private val accountService: AccountService,
    private val security: SecurityUtils,
) {

    fun filter(accountId: UUID?, category: Category?, from: LocalDate, to: LocalDate): List<Transaction> =
        repo.filter(security.currentUserId(), accountId, category, from, to)

    fun findById(id: UUID): Transaction =
        repo.findByIdAndAccountUserId(id, security.currentUserId())
            ?: throw NotFoundException("Transaction not found: $id")

    @Transactional
    fun create(req: TransactionRequest): Transaction {
        val account = accountService.findById(req.accountId)
        val tx = repo.save(
            Transaction(
                account = account,
                amount = req.amount,
                direction = req.direction,
                category = req.category,
                description = req.description,
                date = req.date,
            )
        )
        applyToBalance(account.id, req.direction, req.amount)
        return tx
    }

    @Transactional
    fun createFromScheduled(
        accountId: UUID,
        amount: BigDecimal,
        direction: Direction,
        category: Category,
        date: LocalDate,
        scheduledOperationId: UUID,
    ): Transaction {
        val account = accountService.findById(accountId)
        val tx = repo.save(
            Transaction(
                account = account,
                amount = amount,
                direction = direction,
                category = category,
                date = date,
                scheduledOperationId = scheduledOperationId,
            )
        )
        applyToBalance(accountId, direction, amount)
        return tx
    }

    @Transactional
    fun delete(id: UUID) {
        val tx = findById(id)
        val reverseDirection = if (tx.direction == Direction.IN) Direction.OUT else Direction.IN
        applyToBalance(tx.account.id, reverseDirection, tx.amount)
        repo.delete(tx)
    }

    private fun applyToBalance(accountId: UUID, direction: Direction, amount: BigDecimal) {
        val delta = if (direction == Direction.IN) amount else amount.negate()
        accountService.adjustBalance(accountId, delta)
    }
}
