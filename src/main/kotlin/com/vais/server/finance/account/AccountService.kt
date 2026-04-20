package com.vais.server.finance.account

import com.vais.server.exception.NotFoundException
import com.vais.server.finance.common.SecurityUtils
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
@Transactional(readOnly = true)
class AccountService(
    private val repo: AccountRepository,
    private val security: SecurityUtils,
) {

    fun findAll(): List<Account> =
        repo.findAllByUserIdAndIsActiveTrue(security.currentUserId())

    fun findById(id: UUID): Account =
        repo.findByIdAndUserId(id, security.currentUserId())
            ?: throw NotFoundException("Account not found: $id")

    fun findByIdInternal(id: UUID): Account =
        repo.findById(id).orElseThrow { NotFoundException("Account not found: $id") }

    @Transactional
    fun create(req: AccountRequest): Account = repo.save(
        Account(
            user = security.currentUser(),
            name = req.name,
            type = req.type,
            currency = req.currency,
            balance = req.balance,
            creditLimit = req.creditLimit,
            interestRate = req.interestRate,
            minPayment = req.minPayment,
        )
    )

    @Transactional
    fun update(id: UUID, req: AccountRequest): Account = findById(id).apply {
        name = req.name
        type = req.type
        currency = req.currency
        balance = req.balance
        creditLimit = req.creditLimit
        interestRate = req.interestRate
        minPayment = req.minPayment
    }

    @Transactional
    fun delete(id: UUID) {
        findById(id).apply { isActive = false }
    }

    @Transactional
    fun adjustBalance(id: UUID, delta: BigDecimal) {
        findByIdInternal(id).apply { balance = balance.add(delta) }
    }
}
