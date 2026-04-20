package com.vais.server.finance.loan

import com.vais.server.finance.common.BaseEntity
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "finance_issued_loan_payments")
class IssuedLoanPayment(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    val loan: IssuedLoan,

    @Column(nullable = false, precision = 19, scale = 2)
    val amount: BigDecimal,

    @Column(nullable = false)
    val dueDate: LocalDate,

    var paidDate: LocalDate? = null,

    @Column(precision = 19, scale = 2)
    var paidAmount: BigDecimal? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: PaymentStatus = PaymentStatus.PENDING,
) : BaseEntity()
