package com.vais.server.finance.scheduled

import com.vais.server.finance.account.Account
import com.vais.server.finance.common.BaseEntity
import com.vais.server.finance.common.Category
import com.vais.server.finance.common.Direction
import com.vais.server.finance.recurrence.RecurrenceRule
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "finance_scheduled_operations")
class ScheduledOperation(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    val account: Account,

    @Column(nullable = false)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var category: Category,

    @Column(nullable = false, precision = 19, scale = 2)
    var amount: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var direction: Direction,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    var recurrence: RecurrenceRule,

    @Column(nullable = false)
    var startDate: LocalDate,

    var endDate: LocalDate? = null,

    var nextOccurrence: LocalDate? = null,

    @Column(nullable = false)
    var occurrencesCount: Int = 0,

    @Column(nullable = false)
    var isActive: Boolean = true,
) : BaseEntity()
