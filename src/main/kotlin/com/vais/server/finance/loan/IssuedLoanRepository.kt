package com.vais.server.finance.loan

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface IssuedLoanRepository : JpaRepository<IssuedLoan, UUID> {
    fun findAllByUserId(userId: UUID): List<IssuedLoan>
    fun findByIdAndUserId(id: UUID, userId: UUID): IssuedLoan?
}

interface IssuedLoanPaymentRepository : JpaRepository<IssuedLoanPayment, UUID> {
    fun findAllByLoanId(loanId: UUID): List<IssuedLoanPayment>
    fun findByIdAndLoanUserId(id: UUID, userId: UUID): IssuedLoanPayment?
}
