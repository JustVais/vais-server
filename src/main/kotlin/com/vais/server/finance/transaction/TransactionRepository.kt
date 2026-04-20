package com.vais.server.finance.transaction

import com.vais.server.finance.common.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.LocalDate
import java.util.UUID

interface TransactionRepository : JpaRepository<Transaction, UUID> {

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.account.user.id = :userId
          AND (:accountId IS NULL OR t.account.id = :accountId)
          AND (:category IS NULL OR t.category = :category)
          AND t.date >= :from
          AND t.date <= :to
        ORDER BY t.date DESC
    """)
    fun filter(
        userId: UUID,
        accountId: UUID?,
        category: Category?,
        from: LocalDate,
        to: LocalDate,
    ): List<Transaction>

    fun findAllByDateBetween(from: LocalDate, to: LocalDate): List<Transaction>
    fun findAllByAccountUserIdAndDateBetween(userId: UUID, from: LocalDate, to: LocalDate): List<Transaction>
    fun findByIdAndAccountUserId(id: UUID, userId: UUID): Transaction?

    fun findAllByAccountIdAndDateBetween(accountId: UUID, from: LocalDate, to: LocalDate): List<Transaction>
}
