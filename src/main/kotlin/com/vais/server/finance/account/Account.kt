package com.vais.server.finance.account

import com.vais.server.domain.user.User
import com.vais.server.finance.common.AccountType
import com.vais.server.finance.common.BaseEntity
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(name = "finance_accounts")
class Account(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Column(nullable = false)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var type: AccountType,

    @Column(nullable = false, length = 3)
    var currency: String = "RUB",

    @Column(nullable = false, precision = 19, scale = 2)
    var balance: BigDecimal = BigDecimal.ZERO,

    @Column(precision = 19, scale = 2)
    var creditLimit: BigDecimal? = null,

    @Column(precision = 5, scale = 2)
    var interestRate: BigDecimal? = null,

    @Column(precision = 19, scale = 2)
    var minPayment: BigDecimal? = null,

    @Column(nullable = false)
    var isActive: Boolean = true,

    @Column(nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
) : BaseEntity()
