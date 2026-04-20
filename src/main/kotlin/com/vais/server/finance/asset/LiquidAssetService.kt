package com.vais.server.finance.asset

import com.vais.server.exception.NotFoundException
import com.vais.server.finance.common.SecurityUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class LiquidAssetService(
    private val repo: LiquidAssetRepository,
    private val security: SecurityUtils,
) {

    fun findAll(): List<LiquidAsset> = repo.findAllByUserId(security.currentUserId())

    fun findById(id: UUID): LiquidAsset =
        repo.findByIdAndUserId(id, security.currentUserId())
            ?: throw NotFoundException("Asset not found: $id")

    @Transactional
    fun create(req: LiquidAssetRequest): LiquidAsset = repo.save(
        LiquidAsset(
            user = security.currentUser(),
            name = req.name,
            type = req.type,
            currentValue = req.currentValue,
            currency = req.currency,
            liquidity = req.liquidity,
            acquiredAt = req.acquiredAt,
            notes = req.notes,
        )
    )

    @Transactional
    fun update(id: UUID, req: LiquidAssetRequest): LiquidAsset = findById(id).apply {
        name = req.name
        type = req.type
        currentValue = req.currentValue
        currency = req.currency
        liquidity = req.liquidity
        acquiredAt = req.acquiredAt
        notes = req.notes
    }

    @Transactional
    fun delete(id: UUID) = repo.delete(findById(id))
}
