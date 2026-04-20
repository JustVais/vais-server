package com.vais.server.finance.asset

import com.vais.server.domain.user.User
import com.vais.server.finance.common.BaseEntity
import com.vais.server.finance.common.Liquidity
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

enum class AssetType { SECURITIES, PRECIOUS_METALS, REAL_ESTATE, VEHICLE, OTHER }

@Entity
@Table(name = "finance_liquid_assets")
class LiquidAsset(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Column(nullable = false)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var type: AssetType,

    @Column(nullable = false, precision = 19, scale = 2)
    var currentValue: BigDecimal,

    @Column(nullable = false, length = 3)
    var currency: String = "RUB",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var liquidity: Liquidity,

    var acquiredAt: LocalDate? = null,

    var notes: String? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
) : BaseEntity()
