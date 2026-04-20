package com.vais.server.finance.loan

import com.vais.server.domain.user.User
import com.vais.server.finance.common.BaseEntity
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

enum class LoanStatus { ACTIVE, PAID, OVERDUE }
enum class PaymentStatus { PENDING, PAID, OVERDUE }

@Entity
@Table(name = "finance_issued_loans")
class IssuedLoan(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Column(nullable = false)
    var debtorName: String,

    @Column(nullable = false, precision = 19, scale = 2)
    var principal: BigDecimal,

    @Column(nullable = false, precision = 5, scale = 2)
    var interestRate: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false, length = 3)
    var currency: String = "RUB",

    @Column(nullable = false)
    var issueDate: LocalDate,

    @Column(nullable = false)
    var dueDate: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: LoanStatus = LoanStatus.ACTIVE,

    var notes: String? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @OneToMany(mappedBy = "loan", cascade = [CascadeType.ALL], orphanRemoval = true)
    val payments: MutableList<IssuedLoanPayment> = mutableListOf(),
) : BaseEntity()
