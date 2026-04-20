package com.vais.server.finance.account

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface AccountRepository : JpaRepository<Account, UUID> {
    fun findAllByUserIdAndIsActiveTrue(userId: UUID): List<Account>
    fun findByIdAndUserId(id: UUID, userId: UUID): Account?
}
