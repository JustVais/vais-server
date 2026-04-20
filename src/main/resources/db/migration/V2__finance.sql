CREATE TABLE finance_accounts (
    id              UUID         PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    type            VARCHAR(20)  NOT NULL,
    currency        VARCHAR(3)   NOT NULL DEFAULT 'RUB',
    balance         DECIMAL(19,2) NOT NULL DEFAULT 0,
    credit_limit    DECIMAL(19,2),
    interest_rate   DECIMAL(5,2),
    min_payment     DECIMAL(19,2),
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE finance_transactions (
    id                      UUID          PRIMARY KEY,
    account_id              UUID          NOT NULL REFERENCES finance_accounts(id),
    amount                  DECIMAL(19,2) NOT NULL,
    direction               VARCHAR(3)    NOT NULL,
    category                VARCHAR(20)   NOT NULL,
    scheduled_operation_id  UUID,
    description             TEXT,
    date                    DATE          NOT NULL,
    created_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_fin_tx_account_date ON finance_transactions (account_id, date);
CREATE INDEX idx_fin_tx_date         ON finance_transactions (date);

CREATE TABLE finance_scheduled_operations (
    id               UUID          PRIMARY KEY,
    account_id       UUID          NOT NULL REFERENCES finance_accounts(id),
    name             VARCHAR(255)  NOT NULL,
    category         VARCHAR(20)   NOT NULL,
    amount           DECIMAL(19,2) NOT NULL,
    direction        VARCHAR(3)    NOT NULL,
    recurrence       JSONB         NOT NULL,
    next_occurrence  DATE,
    occurrences_count INT          NOT NULL DEFAULT 0,
    start_date       DATE          NOT NULL,
    end_date         DATE,
    is_active        BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_fin_sched_next ON finance_scheduled_operations (next_occurrence) WHERE is_active = TRUE;

CREATE TABLE finance_planned_values (
    id          UUID          PRIMARY KEY,
    account_id  UUID          NOT NULL REFERENCES finance_accounts(id),
    category    VARCHAR(20)   NOT NULL,
    direction   VARCHAR(3)    NOT NULL,
    date        DATE          NOT NULL,
    amount      DECIMAL(19,2) NOT NULL,
    UNIQUE (account_id, category, date)
);

CREATE INDEX idx_fin_plan_account_date ON finance_planned_values (account_id, date);

CREATE TABLE finance_issued_loans (
    id            UUID          PRIMARY KEY,
    debtor_name   VARCHAR(255)  NOT NULL,
    principal     DECIMAL(19,2) NOT NULL,
    interest_rate DECIMAL(5,2)  NOT NULL DEFAULT 0,
    currency      VARCHAR(3)    NOT NULL DEFAULT 'RUB',
    issue_date    DATE          NOT NULL,
    due_date      DATE          NOT NULL,
    status        VARCHAR(10)   NOT NULL DEFAULT 'ACTIVE',
    notes         TEXT,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE finance_issued_loan_payments (
    id          UUID          PRIMARY KEY,
    loan_id     UUID          NOT NULL REFERENCES finance_issued_loans(id) ON DELETE CASCADE,
    amount      DECIMAL(19,2) NOT NULL,
    due_date    DATE          NOT NULL,
    paid_date   DATE,
    paid_amount DECIMAL(19,2),
    status      VARCHAR(10)   NOT NULL DEFAULT 'PENDING'
);

CREATE INDEX idx_fin_loan_payments_loan ON finance_issued_loan_payments (loan_id);

CREATE TABLE finance_liquid_assets (
    id            UUID          PRIMARY KEY,
    name          VARCHAR(255)  NOT NULL,
    type          VARCHAR(20)   NOT NULL,
    current_value DECIMAL(19,2) NOT NULL,
    currency      VARCHAR(3)    NOT NULL DEFAULT 'RUB',
    liquidity     VARCHAR(10)   NOT NULL,
    acquired_at   DATE,
    notes         TEXT,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);
