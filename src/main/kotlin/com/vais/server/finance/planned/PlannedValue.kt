package com.vais.server.finance.planned

import com.vais.server.finance.account.Account
import com.vais.server.finance.common.BaseEntity
import com.vais.server.finance.common.Category
import com.vais.server.finance.common.Direction
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(
    name = "finance_planned_values",
    uniqueConstraints = [UniqueConstraint(columnNames = ["account_id", "category", "date"])]
)
class PlannedValue(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    val account: Account,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val category: Category,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val direction: Direction,

    @Column(nullable = false)
    val date: LocalDate,

    @Column(nullable = false, precision = 19, scale = 2)
    var amount: BigDecimal,
) : BaseEntity()
