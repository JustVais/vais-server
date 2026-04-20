package com.vais.server.finance.transaction

import com.vais.server.finance.account.Account
import com.vais.server.finance.common.BaseEntity
import com.vais.server.finance.common.Category
import com.vais.server.finance.common.Direction
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "finance_transactions")
class Transaction(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    val account: Account,

    @Column(nullable = false, precision = 19, scale = 2)
    val amount: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val direction: Direction,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val category: Category,

    @Column(name = "scheduled_operation_id")
    val scheduledOperationId: UUID? = null,

    val description: String? = null,

    @Column(nullable = false)
    val date: LocalDate,

    @Column(nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
) : BaseEntity()
