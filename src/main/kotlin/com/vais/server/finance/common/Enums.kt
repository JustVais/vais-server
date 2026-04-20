package com.vais.server.finance.common

enum class Direction { IN, OUT }

enum class Category {
    SALARY, DIVIDEND, INTEREST,
    LOAN_PAYMENT, CARD_PAYMENT,
    LOAN_ISSUED, LOAN_RECEIVED,
    TRANSFER, OTHER
}

enum class AccountType { CASH, DEBIT, CREDIT_CARD, CREDIT_LOAN }

enum class Liquidity { HIGH, MEDIUM, LOW }
