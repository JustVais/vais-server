package com.vais.server.finance.planned

import com.vais.server.finance.common.Category
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate
import java.util.UUID

interface PlannedValueRepository : JpaRepository<PlannedValue, UUID> {
    fun findAllByDateBetween(from: LocalDate, to: LocalDate): List<PlannedValue>
    fun findAllByAccountUserIdAndDateBetween(userId: UUID, from: LocalDate, to: LocalDate): List<PlannedValue>
    fun findByAccountIdAndCategoryAndDate(accountId: UUID, category: Category, date: LocalDate): PlannedValue?
}
