package com.vais.server.finance.asset

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface LiquidAssetRepository : JpaRepository<LiquidAsset, UUID> {
    fun findAllByUserId(userId: UUID): List<LiquidAsset>
    fun findByIdAndUserId(id: UUID, userId: UUID): LiquidAsset?
}
