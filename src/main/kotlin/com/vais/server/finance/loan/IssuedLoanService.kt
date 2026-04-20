package com.vais.server.finance.loan

import com.vais.server.exception.NotFoundException
import com.vais.server.finance.common.SecurityUtils
import com.vais.server.finance.recurrence.RecurrenceEngine
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

@Service
@Transactional(readOnly = true)
class IssuedLoanService(
    private val loanRepo: IssuedLoanRepository,
    private val paymentRepo: IssuedLoanPaymentRepository,
    private val engine: RecurrenceEngine,
    private val security: SecurityUtils,
) {

    fun findAll(): List<IssuedLoan> = loanRepo.findAllByUserId(security.currentUserId())

    fun findById(id: UUID): IssuedLoan =
        loanRepo.findByIdAndUserId(id, security.currentUserId())
            ?: throw NotFoundException("Loan not found: $id")

    @Transactional
    fun create(req: IssuedLoanRequest): IssuedLoan {
        val loan = loanRepo.save(
            IssuedLoan(
                user = security.currentUser(),
                debtorName = req.debtorName,
                principal = req.principal,
                interestRate = req.interestRate,
                currency = req.currency,
                issueDate = req.issueDate,
                dueDate = req.dueDate,
                notes = req.notes,
            )
        )

        if (req.paymentRecurrence != null && req.paymentAmount != null) {
            engine.occurrencesBetween(req.paymentRecurrence, req.issueDate, req.issueDate, req.dueDate)
                .forEach { date ->
                    loan.payments.add(
                        IssuedLoanPayment(loan = loan, amount = req.paymentAmount, dueDate = date)
                    )
                }
        }

        return loan
    }

    @Transactional
    fun update(id: UUID, req: IssuedLoanRequest): IssuedLoan = findById(id).apply {
        debtorName = req.debtorName
        principal = req.principal
        interestRate = req.interestRate
        currency = req.currency
        issueDate = req.issueDate
        dueDate = req.dueDate
        notes = req.notes
    }

    @Transactional
    fun markPaymentPaid(loanId: UUID, paymentId: UUID, req: MarkPaidRequest): IssuedLoanPayment {
        findById(loanId)
        val payment = paymentRepo.findByIdAndLoanUserId(paymentId, security.currentUserId())
            ?: throw NotFoundException("Payment not found: $paymentId")

        payment.paidDate = req.paidDate
        payment.paidAmount = req.paidAmount ?: payment.amount
        payment.status = PaymentStatus.PAID

        val loan = payment.loan
        if (loan.payments.all { it.status == PaymentStatus.PAID }) loan.status = LoanStatus.PAID

        return payment
    }

    @Transactional
    fun refreshOverdue() {
        val today = LocalDate.now()
        loanRepo.findAll()
            .filter { it.status == LoanStatus.ACTIVE }
            .forEach { loan ->
                loan.payments
                    .filter { it.status == PaymentStatus.PENDING && it.dueDate.isBefore(today) }
                    .forEach { it.status = PaymentStatus.OVERDUE }
                if (loan.dueDate.isBefore(today) && loan.status == LoanStatus.ACTIVE)
                    loan.status = LoanStatus.OVERDUE
            }
    }
}
