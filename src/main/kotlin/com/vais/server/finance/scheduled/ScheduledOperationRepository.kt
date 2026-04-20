package com.vais.server.finance.scheduled

import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate
import java.util.UUID

interface ScheduledOperationRepository : JpaRepository<ScheduledOperation, UUID> {
    fun findAllByIsActiveTrue(): List<ScheduledOperation>
    fun findAllByAccountUserIdAndIsActiveTrue(userId: UUID): List<ScheduledOperation>
    fun findByIdAndAccountUserId(id: UUID, userId: UUID): ScheduledOperation?
    fun findAllByIsActiveTrueAndNextOccurrenceLessThanEqual(date: LocalDate): List<ScheduledOperation>
}
